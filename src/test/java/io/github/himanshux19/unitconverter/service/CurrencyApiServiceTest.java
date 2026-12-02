package io.github.himanshux19.unitconverter.service;

import io.github.himanshux19.unitconverter.exception.ApiException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLParameters;
import javax.net.ssl.SSLSession;
import java.math.BigDecimal;
import java.net.Authenticator;
import java.net.CookieHandler;
import java.net.ProxySelector;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpHeaders;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("CurrencyApiService Tests")
class CurrencyApiServiceTest {

    private static class StubHttpResponse implements HttpResponse<String> {
        private final int statusCode;
        private final String body;

        StubHttpResponse(int statusCode, String body) {
            this.statusCode = statusCode;
            this.body = body;
        }

        @Override
        public int statusCode() {
            return statusCode;
        }

        @Override
        public HttpRequest request() {
            return null;
        }

        @Override
        public Optional<HttpResponse<String>> previousResponse() {
            return Optional.empty();
        }

        @Override
        public HttpHeaders headers() {
            return HttpHeaders.of(Map.of(), (a, b) -> true);
        }

        @Override
        public String body() {
            return body;
        }

        @Override
        public Optional<SSLSession> sslSession() {
            return Optional.empty();
        }

        @Override
        public URI uri() {
            return URI.create("https://example.com");
        }

        @Override
        public HttpClient.Version version() {
            return HttpClient.Version.HTTP_1_1;
        }
    }

    private static class StubHttpClient extends HttpClient {
        private final int statusCode;
        private final String body;
        final AtomicInteger callCount = new AtomicInteger();

        StubHttpClient(int statusCode, String body) {
            this.statusCode = statusCode;
            this.body = body;
        }

        @Override
        public Optional<CookieHandler> cookieHandler() {
            return Optional.empty();
        }

        @Override
        public Optional<Duration> connectTimeout() {
            return Optional.empty();
        }

        @Override
        public Redirect followRedirects() {
            return Redirect.NEVER;
        }

        @Override
        public Optional<ProxySelector> proxy() {
            return Optional.empty();
        }

        @Override
        public SSLContext sslContext() {
            return null;
        }

        @Override
        public SSLParameters sslParameters() {
            return null;
        }

        @Override
        public Optional<Authenticator> authenticator() {
            return Optional.empty();
        }

        @Override
        public Version version() {
            return Version.HTTP_1_1;
        }

        @Override
        public Optional<Executor> executor() {
            return Optional.empty();
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T> HttpResponse<T> send(HttpRequest request, HttpResponse.BodyHandler<T> responseBodyHandler) {
            callCount.incrementAndGet();
            return (HttpResponse<T>) new StubHttpResponse(statusCode, body);
        }

        @Override
        public <T> CompletableFuture<HttpResponse<T>> sendAsync(HttpRequest request,
                HttpResponse.BodyHandler<T> responseBodyHandler) {
            return CompletableFuture.completedFuture(send(request, responseBodyHandler));
        }

        @Override
        public <T> CompletableFuture<HttpResponse<T>> sendAsync(HttpRequest request,
                HttpResponse.BodyHandler<T> responseBodyHandler,
                HttpResponse.PushPromiseHandler<T> pushPromiseHandler) {
            return sendAsync(request, responseBodyHandler);
        }
    }

    @Test
    @DisplayName("Valid JSON response is parsed and cached across repeated requests")
    void testFetchAndCacheRates() {
        String json = """
                {
                  "result": "success",
                  "base_code": "USD",
                  "conversion_rates": {
                    "USD": 1,
                    "EUR": 0.92,
                    "INR": 84.50
                  }
                }
                """;
        StubHttpClient stubClient = new StubHttpClient(200, json);
        CurrencyApiService service = new CurrencyApiService(stubClient, "dummy-key");

        Map<String, BigDecimal> first = service.fetchExchangeRates("USD");
        Map<String, BigDecimal> second = service.fetchExchangeRates("usd");

        assertEquals(1, stubClient.callCount.get(), "Second call should hit in-memory cache");
        assertEquals(0, new BigDecimal("0.92").compareTo(first.get("EUR")));
        assertEquals(0, new BigDecimal("84.50").compareTo(second.get("INR")));
    }

    @Test
    @DisplayName("API error JSON response surfaces error-type in ApiException")
    void testApiErrorPayload() {
        String errorJson = """
                {
                  "result": "error",
                  "error-type": "invalid-key"
                }
                """;
        StubHttpClient stubClient = new StubHttpClient(200, errorJson);
        CurrencyApiService service = new CurrencyApiService(stubClient, "bad-key");

        ApiException ex = assertThrows(ApiException.class, () -> service.fetchExchangeRates("USD"));
        assertTrue(ex.getMessage().contains("invalid-key"));
    }

    @Test
    @DisplayName("HTTP 401 response throws ApiException")
    void testHttpUnauthorized() {
        StubHttpClient stubClient = new StubHttpClient(401, "{}");
        CurrencyApiService service = new CurrencyApiService(stubClient, "bad-key");

        ApiException ex = assertThrows(ApiException.class, () -> service.fetchExchangeRates("USD"));
        assertTrue(ex.getMessage().contains("Invalid or unauthorized"));
    }
}
