package io.github.himanshux19.unitconverter.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.himanshux19.unitconverter.exception.ApiException;
import io.github.himanshux19.unitconverter.model.api.CurrencyApiResponse;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class CurrencyApiService {

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final String apiKey;
    private final String apiBaseUrl;

    private enum ApiProvider {
        EXCHANGE_RATE_API,
        FRANKFURTER,
        OPEN_EXCHANGE_RATES
    }

    private final Map<String, CacheEntry> exchangeRateCache;
    private final Duration cacheDuration;
    private final ApiProvider provider = ApiProvider.EXCHANGE_RATE_API;
    private static final String API_KEY_ENV_VARIABLE = "EXCHANGE_RATE_API_KEY";

    private record CacheEntry(Map<String, BigDecimal> rates, Instant fetchTime) {
    }

    public CurrencyApiService() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
        this.objectMapper = new ObjectMapper();
        String keyFromEnv = loadApiKeyFromEnv();
        this.apiKey = (keyFromEnv != null) ? keyFromEnv : loadApiKeyFromProperties();
        this.apiBaseUrl = configureApiBaseUrl();
        this.exchangeRateCache = new ConcurrentHashMap<>();
        this.cacheDuration = Duration.ofHours(1);
        validateConfiguration();
        System.out.println("Cache initialized with duration: " + this.cacheDuration);

    }

    private String configureApiBaseUrl() {
        switch (provider) {
            case EXCHANGE_RATE_API:
                return "https://v6.exchangerate-api.com/v6/";
            case FRANKFURTER:
                return "https://api.frankfurter.app/";
            case OPEN_EXCHANGE_RATES:
                return "https://openexchangerates.org/api/";
            default:
                throw new IllegalStateException("API Provider not supported: " + provider);
        }
    }

    private void validateConfiguration() {
        System.out.println("CurrencyApiService initialized for provider: " + provider + ". Base URL: " + apiBaseUrl);
        if (requiresApiKey()) {
            if (this.apiKey == null || this.apiKey.isBlank()) {
                String errorMessage = String.format(
                        "FATAL ERROR: API Key for provider %s was not found or is empty. " +
                                "Please set the environment variable '%s'. Currency conversion will fail.",
                        provider, API_KEY_ENV_VARIABLE);
                System.err.println("***************************************************************************");
                System.err.println(errorMessage);
                System.err.println("***************************************************************************");
            } else {
                System.out.println("API Key for " + provider + " loaded successfully from environment variable '"
                        + API_KEY_ENV_VARIABLE + "'.");
            }
        } else {
            System.out.println("Provider " + provider + " does not require an API Key.");
        }
    }

    private boolean requiresApiKey() {
        return provider != ApiProvider.FRANKFURTER;
    }

    private String loadApiKeyFromProperties() {
        Properties props = new Properties();
        String filename = "config.properties";
        try (InputStream input = getClass().getClassLoader().getResourceAsStream(filename)) {
            if (input == null) {
                System.out.println("Properties file '" + filename + "' not found in classpath.");
                return null;
            }
            props.load(input);
            String key = props.getProperty("api.key");
            if (key == null || key.trim().isEmpty()) {
                System.out.println("Property 'api.key' not found/empty in " + filename);
                return null;
            }
            return key.trim();
        } catch (IOException ex) {
            System.err.println("Error reading properties file '" + filename + "': " + ex.getMessage());
            return null;
        }
    }

    private String loadApiKeyFromEnv() {
        try {
            String key = System.getenv(API_KEY_ENV_VARIABLE);
            if (key == null || key.trim().isEmpty()) {
                System.err.println(
                        "Warning: Environment variable '" + API_KEY_ENV_VARIABLE + "' is not set or is empty.");
                return null;
            }
            return key.trim();
        } catch (SecurityException e) {
            System.err.println("Security Error: Access denied for environment variable '" + API_KEY_ENV_VARIABLE + "'. "
                    + e.getMessage());
            return null;
        }
    }

    public Map<String, BigDecimal> fetchExchangeRates(String baseCurrency) throws ApiException {
        if (baseCurrency == null || baseCurrency.isBlank() || baseCurrency.length() != 3) {
            throw new IllegalArgumentException("Invalid base currency code provided: " + baseCurrency);
        }
        String normalizedBaseCurrency = baseCurrency.toUpperCase();
        Instant now = Instant.now();
        CacheEntry cachedEntry = exchangeRateCache.get(normalizedBaseCurrency);
        if (cachedEntry != null) {
            Duration dataAge = Duration.between(cachedEntry.fetchTime(), now);
            if (dataAge.compareTo(cacheDuration) < 0) {
                System.out.println("Cache HIT for base currency: " + normalizedBaseCurrency);
                return cachedEntry.rates();
            } else {
                System.out
                        .println("Cache STALE for base currency: " + normalizedBaseCurrency + ". Data age: " + dataAge);
            }
        } else {
            System.out.println("Cache MISS for base currency: " + normalizedBaseCurrency);
        }
        if (requiresApiKey() && (apiKey == null || apiKey.isBlank())) {
            throw new ApiException(
                    "API Key is missing or not configured for provider: " + provider + ". Cannot fetch rates.");
        }
        String requestUrl = buildRequestUrl(normalizedBaseCurrency);
        URI requestUri;
        try {
            requestUri = new URI(requestUrl);
        } catch (URISyntaxException e) {
            throw new ApiException("Internal error: Invalid API URL.", e);
        }
        System.out.println("Sending API request to: " + requestUri.getHost() + requestUri.getPath());
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(requestUri).timeout(Duration.ofSeconds(15)).header("Accept", "application/json").GET().build();
            System.out.println("Sending request...");
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            System.out.println("Response received.");
            int statusCode = response.statusCode();
            String responseBody = response.body();
            System.out.println("Response Status Code: " + statusCode);
            if (statusCode == 200) {
                System.out.println("Raw Response Body (JSON): " + responseBody);
                Map<String, BigDecimal> freshRates = parseAndExtractRates(responseBody);
                if (freshRates != null && !freshRates.isEmpty()) {
                    CacheEntry newEntry = new CacheEntry(freshRates, now);
                    exchangeRateCache.put(normalizedBaseCurrency, newEntry);
                    System.out.println("Cached new rates for base currency: " + normalizedBaseCurrency + " at " + now);
                }
                return freshRates;
            } else {
                System.err.printf("API Request Failed! Status: %d, Body: %s%n", statusCode, responseBody);
                String errorMessage = String.format("API Error (%d).", statusCode);
                if (statusCode == 401 || statusCode == 403)
                    errorMessage = "API Error: Invalid or unauthorized API Key.";
                throw new ApiException(errorMessage + " Check logs for response body.");
            }
        } catch (IOException | InterruptedException e) {
            System.err.println("Network or Interruption error fetching exchange rates:" + e.getMessage());
            if (e instanceof InterruptedException)
                Thread.currentThread().interrupt();
            throw new ApiException("Network/Interruption error contacting currency API: " + e.getMessage(), e);
        } catch (ApiException e) {
            System.err.println("API Exception during fetch/parse: " + e.getMessage());
            throw e;
        } catch (Exception e) {
            System.err.println("Unexpected error during API fetch/cache handling: " + e.getMessage());
            throw new ApiException("An unexpected error occurred during currency data retrieval: " + e.getMessage(), e);
        }
    }

    private String buildRequestUrl(String baseCurrency) throws ApiException {
        String encodedBaseCurrency = URLEncoder.encode(baseCurrency, StandardCharsets.UTF_8);
        switch (provider) {
            case EXCHANGE_RATE_API:
                if (!requiresApiKey() || apiKey == null || apiKey.isBlank())
                    throw new ApiException("API Key required for ExchangeRate-API");
                return String.format("%s%s/latest/%s", apiBaseUrl, apiKey, encodedBaseCurrency);
            case FRANKFURTER:
                return String.format("%slatest?from=%s", apiBaseUrl, encodedBaseCurrency);
            case OPEN_EXCHANGE_RATES:
                if (!requiresApiKey() || apiKey == null || apiKey.isBlank())
                    throw new ApiException("API Key required for Open Exchange Rates");
                return String.format("%slatest.json?app_id=%s&base=%s", apiBaseUrl, apiKey, encodedBaseCurrency);
            default:
                throw new IllegalStateException("Unsupported provider");
        }
    }

    private Map<String, BigDecimal> parseRatesFromJson(String jsonBody) throws ApiException {
        try {
            TypeReference<Map<String, Object>> typeRef = new TypeReference<>() {
            };
            Map<String, Object> responseMap = objectMapper.readValue(jsonBody, typeRef);
            String ratesKey = "rates";
            if (provider == ApiProvider.EXCHANGE_RATE_API)
                ratesKey = "conversion_rates";
            Object ratesObject = responseMap.get(ratesKey);
            if (!(ratesObject instanceof Map)) {
                throw new ApiException("API response JSON does not contain a valid '" + ratesKey + "' map.");
            }
            @SuppressWarnings("unchecked")
            Map<String, Object> rawRatesMap = (Map<String, Object>) ratesObject;
            return rawRatesMap.entrySet().stream()
                    .collect(Collectors.toMap(
                            Map.Entry::getKey,
                            entry -> convertRateToBigDecimal(entry.getValue(), entry.getKey()) // Rate (BigDecimal)
                    ));
        } catch (IOException e) {
            System.err.println("Error parsing JSON response: " + e.getMessage());
            throw new ApiException("Failed to parse currency API response JSON.", e);
        }
    }

    private BigDecimal convertRateToBigDecimal(Object rateValue, String currencyCode) throws ApiException {
        if (rateValue instanceof Number) {
            return new BigDecimal(rateValue.toString());
        } else if (rateValue instanceof String) {
            try {
                return new BigDecimal((String) rateValue);
            } catch (NumberFormatException e) {
                throw new ApiException(
                        "Invalid number format for rate of currency '" + currencyCode + "': " + rateValue);
            }
        } else {
            throw new ApiException("Unexpected data type for rate of currency '" + currencyCode + "': "
                    + (rateValue == null ? "null" : rateValue.getClass().getName()));
        }
    }

    private Map<String, BigDecimal> parseAndExtractRates(String jsonBody) throws ApiException {
        try {
            CurrencyApiResponse apiResponse = objectMapper.readValue(jsonBody, CurrencyApiResponse.class);
            if (apiResponse == null) {
                throw new ApiException("Failed to parse API response: result is null.");
            }
            if (provider == ApiProvider.EXCHANGE_RATE_API && !"success".equalsIgnoreCase(apiResponse.getResult())) {
                String errorType = "unknown";
                throw new ApiException(
                        "API reported an error in the response body. Result: " + apiResponse.getResult());
            }
            Map<String, BigDecimal> ratesMap = apiResponse.getConversionRates();
            if (ratesMap == null) {
                throw new ApiException(
                        "API response parsed successfully, but the rates map ('conversion_rates' or 'rates') is missing or null.");
            }
            System.out.println("Successfully parsed API response into POJO. Extracted " + ratesMap.size() + " rates.");
            return ratesMap;
        } catch (JsonProcessingException e) {
            System.err.println("Error parsing JSON response: " + e.getMessage());
            throw new ApiException("Failed to parse currency API response JSON.", e);
        } catch (ApiException e) {
            throw e;
        } catch (Exception e) {
            System.err.println("Unexpected error processing API response POJO: " + e.getMessage());
            throw new ApiException("Unexpected error processing API response.", e);
        }
    }
}