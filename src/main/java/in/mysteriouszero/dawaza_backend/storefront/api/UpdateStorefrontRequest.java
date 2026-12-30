package in.mysteriouszero.dawaza_backend.storefront.api;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;

/**
 * Request payload for updating a pharmacy's optional storefront branding configuration.
 * Pharmacy ownership is always derived from the authenticated principal, never from the body.
 */
public record UpdateStorefrontRequest(
    @Size(max = 512, message = "Logo URL must be at most 512 characters")
    @Pattern(
        regexp = "^https?://.+$",
        message = "Logo URL must use http or https"
    )
    String logoUrl,

    @NotNull(message = "Theme preset is required")
    StorefrontThemePreset preset,

    @Pattern(
        regexp = "^#[0-9a-fA-F]{6}$",
        message = "Accent color must be a 6-digit hex value (e.g. #0f766e)"
    )
    String accentHex,

    @Size(max = 4, message = "At most 4 storefront navigation links are allowed")
    List<@Valid StorefrontNavLink> navLinks
) {
}
