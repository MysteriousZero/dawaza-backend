package in.mysteriouszero.dawaza_backend.storefront.internal;

import in.mysteriouszero.dawaza_backend.storefront.api.StorefrontIdentityResponse;
import java.time.Duration;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Public storefront identity endpoint consumed by the SvelteKit frontend and Android client.
 */
@RestController
@RequestMapping("/api/v1/storefronts")
public class StorefrontPublicController {

    private static final CacheControl PUBLIC_CACHE = CacheControl.maxAge(Duration.ofSeconds(60))
        .cachePublic()
        .staleWhileRevalidate(Duration.ofMinutes(5));

    private final StorefrontService storefrontService;

    public StorefrontPublicController(StorefrontService storefrontService) {
        this.storefrontService = storefrontService;
    }

    @GetMapping("/{slug}/identity")
    public ResponseEntity<StorefrontIdentityResponse> getStorefrontIdentity(@PathVariable String slug) {
        StorefrontIdentityResponse response = storefrontService.getPublicIdentityBySlug(slug);
        return ResponseEntity.ok()
            .cacheControl(PUBLIC_CACHE)
            .body(response);
    }
}
