package in.mysteriouszero.dawaza_backend.storefront.api;

import java.util.List;

/**
 * Public branding configuration for a pharmacy storefront.
 */
public record StorefrontBrandingDto(
    StorefrontThemePreset preset,
    String accentHex,
    List<StorefrontNavLink> navLinks
) {
}
