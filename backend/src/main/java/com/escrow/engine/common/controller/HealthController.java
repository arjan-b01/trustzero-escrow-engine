package com.escrow.engine.common.controller;

import com.escrow.engine.common.dto.HealthResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.lang.management.ManagementFactory;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Public health endpoints for uptime monitoring.
 *
 * <ul>
 *   <li>{@code GET /api/health} — liveness. In-memory only, always 200 while the
 *       JVM is up. Use this for simple uptime monitors (UptimeRobot, Better
 *       Stack, Render health checks, etc.).</li>
 *   <li>{@code GET /api/health/db} — readiness. Runs a {@code SELECT 1} against
 *       PostgreSQL; returns 200 when reachable and 503 with the error message
 *       when not. Use this for deeper stack checks.</li>
 * </ul>
 *
 * <p>Both are whitelisted in {@link com.escrow.engine.security.SecurityConfig}
 * so no JWT is required.
 */
@RestController
@RequestMapping("/api/health")
@RequiredArgsConstructor
public class HealthController {

    private final JdbcTemplate jdbcTemplate;

    @Value("${spring.application.name:trustzero-escrow-engine}")
    private String applicationName;

    @GetMapping
    public ResponseEntity<HealthResponse> liveness() {
        long startMs = ManagementFactory.getRuntimeMXBean().getStartTime();
        long uptimeSeconds = (System.currentTimeMillis() - startMs) / 1000;

        return ResponseEntity.ok(new HealthResponse(
                "UP",
                applicationName,
                Instant.now().toString(),
                uptimeSeconds
        ));
    }

    @GetMapping("/db")
    public ResponseEntity<Map<String, Object>> databaseReadiness() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("database", "PostgreSQL");
        body.put("timestamp", Instant.now().toString());

        try {
            Integer probe = jdbcTemplate.queryForObject("SELECT 1", Integer.class);
            body.put("status", "UP");
            body.put("probe", probe);
            return ResponseEntity.ok(body);
        } catch (Exception e) {
            body.put("status", "DOWN");
            body.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(body);
        }
    }
}
