package com.echaris.api.utils;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

@Slf4j
@Service
public class KeepRenderAwakeService {

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    private final HttpRequest healthRequest;

    public KeepRenderAwakeService(@Value("${ECHARIS_KEEP_ALIVE_URL:https://echaris-backend-server-apis.onrender.com/api/v1/system/public/health}") String healthUrl) {
        if (healthUrl.isBlank()) {
            healthRequest = null;
            return;
        }

        URI uri = URI.create(healthUrl.strip());
        if (uri.getHost() == null
                || uri.getUserInfo() != null
                || uri.getFragment() != null
                || !("https".equalsIgnoreCase(uri.getScheme()) || "http".equalsIgnoreCase(uri.getScheme()))) {
            throw new IllegalArgumentException("ECHARIS_KEEP_ALIVE_URL must be an HTTP or HTTPS URL");
        }

        healthRequest = HttpRequest.newBuilder(uri)
                .timeout(Duration.ofSeconds(10))
                .GET()
                .build();
    }

    @Scheduled(initialDelay = 5_000, fixedRate = 13 * 60 * 1_000)
    public void pingRenderHealthEndpoint() {
        if (healthRequest == null) {
            log.info("⏭️  Keep-alive ping skipped — no health URL configured");
            return;
        }

        long start = System.currentTimeMillis();

        try {
            HttpResponse<Void> response = httpClient.send(healthRequest, HttpResponse.BodyHandlers.discarding());
            long elapsed = System.currentTimeMillis() - start;

            if (response.statusCode() == 200) {
                log.info("✅ Keep-alive ping SUCCEEDED ✔️  → HTTP {} in {} ms ⚡ [{}]",
                        response.statusCode(), elapsed, healthRequest.uri());
            } else {
                log.warn("⚠️  Keep-alive ping returned non-OK status ❌ → HTTP {} in {} ms [{}]",
                        response.statusCode(), elapsed, healthRequest.uri());
            }
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            log.warn("🛑 Keep-alive ping INTERRUPTED ⏸️  [{}]", healthRequest.uri());
        } catch (IOException exception) {
            long elapsed = System.currentTimeMillis() - start;
            log.error("💥 Keep-alive ping FAILED ❌ → {} after {} ms [{}]",
                    exception.getClass().getSimpleName(), elapsed, healthRequest.uri());
        }
    }
}