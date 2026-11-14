package com.escrow.engine.common.dto;

/**
 * Liveness payload returned by {@code GET /api/health}.
 *
 * <p>Intentionally DB-free: this endpoint exists so uptime monitors get a fast,
 * stable 200 as long as the JVM is running — independent of whether the
 * database is reachable. Use {@code GET /api/health/db} for a readiness check
 * that actually probes Postgres.
 */
public record HealthResponse(
        String status,
        String application,
        String timestamp,
        long uptimeSeconds
) {}
