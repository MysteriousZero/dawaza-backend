package in.mysteriouszero.dawaza_backend.storefront.internal;

import in.mysteriouszero.dawaza_backend.storefront.api.StorefrontIdentityResponse;
import in.mysteriouszero.dawaza_backend.storefront.api.UpdateStorefrontRequest;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Authenticated pharmacy owner portal endpoint for managing storefront customization.
 */
@RestController
@RequestMapping("/api/v1/portal/storefront")
public class StorefrontPortalController {

    private final StorefrontService storefrontService;

    public StorefrontPortalController(StorefrontService storefrontService) {
        this.storefrontService = storefrontService;
    }

    @PutMapping
    @PreAuthorize("hasRole('PHARMACY_OWNER')")
    public StorefrontIdentityResponse updateOwnStorefront(
        @AuthenticationPrincipal Jwt jwt,
        @Valid @RequestBody UpdateStorefrontRequest request
    ) {
        if (jwt == null || jwt.getSubject() == null || jwt.getSubject().isBlank()) {
            throw new AccessDeniedException("Authenticated subject is required.");
        }

        String rawPharmacyId = jwt.getClaimAsString("pharmacy_id");
        if (rawPharmacyId == null || rawPharmacyId.isBlank()) {
            throw new AccessDeniedException("No pharmacy assignment found for this account.");
        }

        UUID pharmacyId;
        try {
            pharmacyId = UUID.fromString(rawPharmacyId);
        } catch (IllegalArgumentException ex) {
            throw new AccessDeniedException("Invalid pharmacy assignment claim.");
        }

        return storefrontService.updateOwnStorefront(pharmacyId, jwt.getSubject(), request);
    }
}
