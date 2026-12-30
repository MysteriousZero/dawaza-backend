package in.mysteriouszero.dawaza_backend.platform.api;

import java.time.Instant;

/**
 * Minimal health status response payload.
 */
public record HealthResponse(
    String status,
    String service,
    Instant timestamp
) {
}
