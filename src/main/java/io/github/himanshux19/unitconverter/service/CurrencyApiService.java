package io.github.himanshux19.unitconverter.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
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
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;

public class CurrencyApiService {

    private volatile HttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final String apiKey;
    private final String apiBaseUrl;

    public enum ApiProvider {
        EXCHANGE_RATE_API,
        FRANKFURTER,
        OPEN_EXCHANGE_RATES
    }

    private final Map<String, CacheEntry> exchangeRateCache;
    private final Duration cacheDuration;
    private final ApiProvider provider;
    private static final String API_KEY_ENV_VARIABLE = "EXCHANGE_RATE_API_KEY";
    private static final String OPEN_EXCHANGE_RATES_APP_ID_KEY = "OPEN_EXCHANGE_RATES_APP_ID";
    private static final String PROVIDER_CONFIG_KEY = "CURRENCY_API_PROVIDER";
    private static final String CONFIG_PROPERTIES_FILENAME = "config.properties";

    private record CacheEntry(Map<String, BigDecimal> rates, Instant fetchTime) {
    }

    public CurrencyApiService() {
        this(resolveConfiguredProvider(), null, null);
    }

    public CurrencyApiService(HttpClient httpClient, String apiKey) {
        this(ApiProvider.EXCHANGE_RATE_API, httpClient, apiKey);
    }

    public CurrencyApiService(ApiProvider provider, HttpClient httpClient, String apiKey) {
        this.provider = provider != null ? provider : ApiProvider.OPEN_EXCHANGE_RATES;
        this.httpClient = httpClient;
        this.objectMapper = new ObjectMapper();
        if (apiKey != null && !apiKey.isBlank()) {
            this.apiKey = apiKey.trim();
        } else {
            this.apiKey = loadConfiguredApiKey();
        }
        this.apiBaseUrl = configureApiBaseUrl();
        this.exchangeRateCache = new ConcurrentHashMap<>();
        this.cacheDuration = Duration.ofHours(1);
        validateConfiguration();
    }

    ApiProvider getProvider() {
        return provider;
    }

    private HttpClient getHttpClient() {
        HttpClient client = this.httpClient;
        if (client == null) {
            synchronized (this) {
                client = this.httpClient;
                if (client == null) {
                    client = HttpClient.newBuilder()
                            .connectTimeout(Duration.ofSeconds(10))
                            .build();
                    this.httpClient = client;
                }
            }
        }
        return client;
    }

    private String configureApiBaseUrl() {
        return switch (provider) {
            case EXCHANGE_RATE_API -> "https://v6.exchangerate-api.com/v6/";
            case FRANKFURTER -> "https://api.frankfurter.app/";
            case OPEN_EXCHANGE_RATES -> "https://openexchangerates.org/api/";
        };
    }

    private void validateConfiguration() {
        if (requiresApiKey() && (this.apiKey == null || this.apiKey.isBlank())) {
            System.err.printf(
                    "Warning: API Key for provider %s was not found. Set env var '%s' or 'config.properties'. Currency conversion will fail.%n",
                    provider, primaryApiKeyName());
        }
    }

    private boolean requiresApiKey() {
        return provider != ApiProvider.FRANKFURTER;
    }

    private String primaryApiKeyName() {
        return provider == ApiProvider.OPEN_EXCHANGE_RATES
                ? OPEN_EXCHANGE_RATES_APP_ID_KEY
                : API_KEY_ENV_VARIABLE;
    }

    private static ApiProvider resolveConfiguredProvider() {
        Properties props = loadPropertiesFile();
        String configured = firstNonBlank(
                readEnvVar(PROVIDER_CONFIG_KEY),
                props != null ? props.getProperty(PROVIDER_CONFIG_KEY) : null,
                props != null ? props.getProperty("api.provider") : null);
        if (configured == null) {
            return ApiProvider.OPEN_EXCHANGE_RATES;
        }
        String normalized = configured.trim().toUpperCase().replace('-', '_');
        try {
            return ApiProvider.valueOf(normalized);
        } catch (IllegalArgumentException e) {
            System.err.printf(
                    "Warning: Unknown currency API provider '%s'. Falling back to %s.%n",
                    configured, ApiProvider.OPEN_EXCHANGE_RATES);
            return ApiProvider.OPEN_EXCHANGE_RATES;
        }
    }

    private String loadConfiguredApiKey() {
        Properties props = loadPropertiesFile();
        if (provider == ApiProvider.OPEN_EXCHANGE_RATES) {
            String appId = firstNonBlank(
                    readEnvVar(OPEN_EXCHANGE_RATES_APP_ID_KEY),
                    readEnvVar(API_KEY_ENV_VARIABLE),
                    props != null ? props.getProperty(OPEN_EXCHANGE_RATES_APP_ID_KEY) : null,
                    props != null ? props.getProperty(API_KEY_ENV_VARIABLE) : null,
                    props != null ? props.getProperty("api.key") : null);
            return appId;
        }
        return firstNonBlank(
                readEnvVar(API_KEY_ENV_VARIABLE),
                props != null ? props.getProperty(API_KEY_ENV_VARIABLE) : null,
                props != null ? props.getProperty("api.key") : null);
    }

    private static Properties loadPropertiesFile() {
        Properties props = new Properties();
        try (InputStream input = CurrencyApiService.class.getClassLoader()
                .getResourceAsStream(CONFIG_PROPERTIES_FILENAME)) {
            if (input != null) {
                props.load(input);
                return props;
            }
        } catch (IOException ex) {
            System.err.println(
                    "Error reading classpath properties file '" + CONFIG_PROPERTIES_FILENAME + "': " + ex.getMessage());
        }

        Path localConfig = Paths.get(CONFIG_PROPERTIES_FILENAME);
        if (Files.isRegularFile(localConfig)) {
            try (InputStream input = Files.newInputStream(localConfig)) {
                props.load(input);
                return props;
            } catch (IOException ex) {
                System.err.println(
                        "Error reading properties file '" + CONFIG_PROPERTIES_FILENAME + "': " + ex.getMessage());
            }
        }
        return null;
    }

    private static String readEnvVar(String name) {
        try {
            String value = System.getenv(name);
            return (value == null || value.trim().isEmpty()) ? null : value.trim();
        } catch (SecurityException e) {
            System.err.println("Security Error: Access denied for environment variable '" + name + "'. "
                    + e.getMessage());
            return null;
        }
    }

    private static String firstNonBlank(String... candidates) {
        for (String candidate : candidates) {
            if (candidate != null && !candidate.isBlank()) {
                return candidate.trim();
            }
        }
        return null;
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
                return cachedEntry.rates();
            }
        }
        if (requiresApiKey() && (apiKey == null || apiKey.isBlank())) {
            throw new ApiException(
                    "API Key is missing or not configured for provider: " + provider
                            + ". Set '" + primaryApiKeyName() + "' in environment or config.properties.");
        }
        String requestUrl = buildRequestUrl(normalizedBaseCurrency);
        URI requestUri;
        try {
            requestUri = new URI(requestUrl);
        } catch (URISyntaxException e) {
            throw new ApiException("Internal error: Invalid API URL.", e);
        }
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(requestUri)
                    .timeout(Duration.ofSeconds(15))
                    .header("Accept", "application/json")
                    .GET()
                    .build();
            HttpResponse<String> response = getHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
            int statusCode = response.statusCode();
            String responseBody = response.body();
            if (statusCode == 200) {
                Map<String, BigDecimal> freshRates = parseAndExtractRates(responseBody);
                if (freshRates != null && !freshRates.isEmpty()) {
                    exchangeRateCache.put(normalizedBaseCurrency, new CacheEntry(freshRates, now));
                }
                return freshRates;
            } else {
                String errorDetail = extractErrorDetail(responseBody);
                String errorMessage = (statusCode == 401 || statusCode == 403)
                        ? "API Error: Invalid or unauthorized API Key"
                        : String.format("API Error (%d)", statusCode);
                if (errorDetail != null) {
                    errorMessage += " (" + errorDetail + ")";
                }
                throw new ApiException(errorMessage + ".");
            }
        } catch (IOException | InterruptedException e) {
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            throw new ApiException("Network/Interruption error contacting currency API: " + e.getMessage(), e);
        } catch (ApiException e) {
            throw e;
        } catch (Exception e) {
            throw new ApiException("An unexpected error occurred during currency data retrieval: " + e.getMessage(), e);
        }
    }

    private String buildRequestUrl(String baseCurrency) throws ApiException {
        String encodedBaseCurrency = URLEncoder.encode(baseCurrency, StandardCharsets.UTF_8);
        return switch (provider) {
            case EXCHANGE_RATE_API -> {
                if (apiKey == null || apiKey.isBlank()) {
                    throw new ApiException("API Key required for ExchangeRate-API");
                }
                yield String.format("%s%s/latest/%s", apiBaseUrl, apiKey, encodedBaseCurrency);
            }
            case FRANKFURTER -> String.format("%slatest?from=%s", apiBaseUrl, encodedBaseCurrency);
            case OPEN_EXCHANGE_RATES -> {
                if (apiKey == null || apiKey.isBlank()) {
                    throw new ApiException("API Key required for Open Exchange Rates");
                }
                yield String.format("%slatest.json?app_id=%s&base=%s", apiBaseUrl, apiKey, encodedBaseCurrency);
            }
        };
    }

    private String extractErrorDetail(String responseBody) {
        if (responseBody == null || responseBody.isBlank()) {
            return null;
        }
        try {
            JsonNode root = objectMapper.readTree(responseBody);
            String errorType = root.path("error-type").asText(null);
            if (errorType != null && !errorType.isBlank()) {
                return errorType.trim();
            }
            String message = root.path("message").asText(null);
            String description = root.path("description").asText(null);
            if (message != null && !message.isBlank()) {
                return (description != null && !description.isBlank())
                        ? message.trim() + ": " + description.trim()
                        : message.trim();
            }
            if (description != null && !description.isBlank()) {
                return description.trim();
            }
        } catch (JsonProcessingException ignored) {
            // Non-JSON error bodies simply omit structured detail.
        }
        return null;
    }

    private Map<String, BigDecimal> parseAndExtractRates(String jsonBody) throws ApiException {
        try {
            CurrencyApiResponse apiResponse = objectMapper.readValue(jsonBody, CurrencyApiResponse.class);
            if (apiResponse == null) {
                throw new ApiException("Failed to parse API response: result is null.");
            }
            if (provider == ApiProvider.EXCHANGE_RATE_API && !"success".equalsIgnoreCase(apiResponse.getResult())) {
                String detail = apiResponse.getErrorType() != null
                        ? " (" + apiResponse.getErrorType() + ")"
                        : "";
                throw new ApiException(
                        "API reported an error in the response body. Result: " + apiResponse.getResult() + detail);
            }
            Map<String, BigDecimal> ratesMap = apiResponse.getConversionRates();
            if (ratesMap == null) {
                throw new ApiException(
                        "API response parsed successfully, but the rates map ('conversion_rates' or 'rates') is missing or null.");
            }
            return ratesMap;
        } catch (JsonProcessingException e) {
            throw new ApiException("Failed to parse currency API response JSON.", e);
        } catch (ApiException e) {
            throw e;
        } catch (Exception e) {
            throw new ApiException("Unexpected error processing API response.", e);
        }
    }
}
