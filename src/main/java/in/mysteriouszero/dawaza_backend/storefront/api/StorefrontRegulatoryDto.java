package in.mysteriouszero.dawaza_backend.storefront.api;

/**
 * Mandatory public regulatory metadata for a licensed pharmacy.
 */
public record StorefrontRegulatoryDto(
    String licenseNumber,
    String licensingAuthority,
    String supervisingPharmacist,
    String address,
    String operatingHours
) {
}
