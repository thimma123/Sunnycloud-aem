package com.training.core.services.impl;

import com.training.core.configurations.ApiConfig;
import com.training.core.services.ApiConfigService;
import com.training.core.services.ProductService;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

@Component(service = ProductService.class)
public class ProductServiceImpl implements ProductService {

    private static final Logger LOG = LoggerFactory.getLogger(ProductServiceImpl.class);
    private static final String DEFAULT_BASE_URL = "https://dummyjson.com";

    @Reference
    private ApiConfigService apiConfigService;

    @Override
    public String fetchProductData(String productIdOverride) {
        if (apiConfigService == null || apiConfigService.getConfig() == null) {
            return "{\"enabled\":false,\"error\":\"ApiConfigService is not available\"}";
        }

        ApiConfig config = apiConfigService.getConfig();
        if (!config.apiEnabled()) {
            LOG.info("Product API is disabled (apiEnabled=false). Skipping external call.");
            return "{\"enabled\":false,\"message\":\"Product API is disabled in OSGi configuration\"}";
        }

        String resolvedUrl = buildTargetUrl(config.apiUrl(), productIdOverride);
        int timeoutMs = config.connectionTimeout();

        try {
            HttpClient client = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofMillis(timeoutMs))
                    .build();

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(resolvedUrl))
                    .timeout(Duration.ofMillis(timeoutMs))
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            LOG.info("Fetched product data from {} (timeout={}ms, status={})",
                    resolvedUrl, timeoutMs, response.statusCode());
            return response.body();
        } catch (IOException | InterruptedException e) {
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            LOG.error("Error calling product API at {} with timeout {}ms", resolvedUrl, timeoutMs, e);
            return "{\"enabled\":true,\"error\":\"" + escapeJson(e.getMessage()) + "\"}";
        }
    }

    private String buildTargetUrl(String configuredUrl, String productIdOverride) {
        String baseOrFull = (configuredUrl == null || configuredUrl.isBlank())
                ? DEFAULT_BASE_URL + "/products/1"
                : configuredUrl.trim();

        String url = baseOrFull.startsWith("http://") || baseOrFull.startsWith("https://")
                ? baseOrFull
                : DEFAULT_BASE_URL + (baseOrFull.startsWith("/") ? baseOrFull : "/" + baseOrFull);

        if (productIdOverride != null && !productIdOverride.isBlank()) {
            String cleanId = productIdOverride.trim().replaceAll("^/+", "");
            int lastSlash = url.lastIndexOf('/');
            if (lastSlash > "https://".length()) {
                url = url.substring(0, lastSlash + 1) + cleanId;
            }
        }
        return url;
    }

    private String escapeJson(String text) {
        return text == null ? "" : text.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}