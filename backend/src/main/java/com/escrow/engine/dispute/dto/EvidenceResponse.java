package com.escrow.engine.dispute.dto;

import com.escrow.engine.dispute.entity.Evidence;

import java.time.LocalDateTime;

/**
 * Flat, serialization-safe view of an {@link Evidence} record.
 *
 * <p>Why this exists: the {@code Evidence} JPA entity holds a back-reference to
 * {@code EscrowTransaction} (which in turn reaches {@code User} → {@code Wallet}
 * → {@code User} …). In Spring Boot 4 the HTTP ObjectMapper is Jackson 3
 * ({@code tools.jackson}), which does not honour the Jackson 2
 * {@code com.fasterxml.jackson.annotation.JsonIgnore} that used to sit on that
 * field — so returning the entity directly triggered an infinite recursion and a
 * 500 on both {@code GET /api/evidence/escrow/{id}} and the upload endpoint.
 *
 * <p>Returning a DTO instead breaks the cycle structurally, with no dependency
 * on any Jackson annotation artifact that may or may not be on the classpath.
 */
public record EvidenceResponse(
        Long id,
        String party,
        String fileType,
        String fileName,
        String fileUrl,
        String vlmAnalysis,
        String analysisStatus,
        String description,
        LocalDateTime uploadedAt
) {
    public static EvidenceResponse from(Evidence e) {
        if (e == null) return null;
        return new EvidenceResponse(
                e.getId(),
                e.getParty(),
                e.getFileType(),
                e.getFileName(),
                e.getFileUrl(),
                e.getVlmAnalysis(),
                e.getAnalysisStatus(),
                e.getDescription(),
                e.getUploadedAt()
        );
    }
}
