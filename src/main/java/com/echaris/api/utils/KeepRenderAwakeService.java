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

    public KeepRenderAwakeService(@Value("${ECHARIS_KEEP_ALIVE_URL:}") String healthUrl) {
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

    @Scheduled(initialDelay = 5_000, fixedRate = 15 * 60 * 1_000)
    public void pingRenderHealthEndpoint() {
        if (healthRequest == null) {
            return;
        }

        try {
            HttpResponse<Void> response = httpClient.send(healthRequest, HttpResponse.BodyHandlers.discarding());

            if (response.statusCode() == 200) {
                log.debug("Echaris keep-alive ping succeeded");
            } else {
                log.warn("Echaris keep-alive ping returned HTTP {}", response.statusCode());
            }
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
        } catch (IOException exception) {
            log.warn("Echaris keep-alive ping failed: {}", exception.getClass().getSimpleName());
        }
    }
}
