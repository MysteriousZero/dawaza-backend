package in.mysteriouszero.dawaza_backend.storefront.api;

import in.mysteriouszero.dawaza_backend.pharmacy.api.PharmacyStatus;
import java.util.UUID;

/**
 * Public storefront identity response returned by {@code GET /api/v1/storefronts/{slug}/identity}.
 */
public record StorefrontIdentityResponse(
    UUID pharmacyId,
    String slug,
    String displayName,
    String tagline,
    String logoUrl,
    PharmacyStatus status,
    boolean isVerified,
    StorefrontBrandingDto branding,
    StorefrontRegulatoryDto regulatory
) {
}
