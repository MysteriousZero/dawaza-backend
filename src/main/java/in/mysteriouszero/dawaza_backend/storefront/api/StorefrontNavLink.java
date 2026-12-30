package in.mysteriouszero.dawaza_backend.storefront.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Validated storefront navigation link (restricted to in-page anchors or storefront subpaths).
 */
public record StorefrontNavLink(
    @NotBlank(message = "Navigation link label is required")
    @Size(max = 30, message = "Navigation link label must be at most 30 characters")
    String label,

    @NotBlank(message = "Navigation link href is required")
    @Pattern(
        regexp = "^(#[a-zA-Z0-9_-]+|/pharmacy/[a-z0-9-]+(?:/[a-zA-Z0-9/_-]*)?)$",
        message = "Navigation link href must be a section anchor (#...) or a /pharmacy/{slug} path"
    )
    String href
) {
}
