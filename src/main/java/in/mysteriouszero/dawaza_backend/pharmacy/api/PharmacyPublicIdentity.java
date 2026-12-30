package in.mysteriouszero.dawaza_backend.pharmacy.api;

import java.util.UUID;

/**
 * Public-safe pharmacy identity and regulatory metadata.
 * Never includes private owner or account details.
 */
public record PharmacyPublicIdentity(
    UUID id,
    String slug,
    String displayName,
    String tagline,
    PharmacyStatus status,
    boolean isVerified,
    String licenseNumber,
    String licensingAuthority,
    String supervisingPharmacist,
    String address,
    String operatingHours
) {
}
