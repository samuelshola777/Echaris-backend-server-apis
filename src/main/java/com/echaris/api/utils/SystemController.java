package com.echaris.api.utils;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/v1/system")
public class SystemController {

    @GetMapping("/public/health")
    public ResponseEntity<Map<String, Object>> health() {
        log.info("💓 Health endpoint HIT ✅ at {}", LocalDateTime.now());
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(Map.of(
                        "success", true,
                        "message", "Echaris API is running 🚀",
                        "timestamp", LocalDateTime.now()
                ));
    }
}