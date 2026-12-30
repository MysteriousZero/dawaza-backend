package in.mysteriouszero.dawaza_backend.storefront.internal;

import in.mysteriouszero.dawaza_backend.pharmacy.api.PharmacyPublicIdentity;
import in.mysteriouszero.dawaza_backend.pharmacy.api.PharmacyQueryService;
import in.mysteriouszero.dawaza_backend.pharmacy.api.PharmacyStatus;
import in.mysteriouszero.dawaza_backend.storefront.api.StorefrontBrandingDto;
import in.mysteriouszero.dawaza_backend.storefront.api.StorefrontIdentityResponse;
import in.mysteriouszero.dawaza_backend.storefront.api.StorefrontRegulatoryDto;
import in.mysteriouszero.dawaza_backend.storefront.api.StorefrontThemePreset;
import in.mysteriouszero.dawaza_backend.storefront.api.UpdateStorefrontRequest;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StorefrontService {

    private final PharmacyQueryService pharmacyQueryService;
    private final StorefrontConfigRepository storefrontConfigRepository;

    public StorefrontService(
        PharmacyQueryService pharmacyQueryService,
        StorefrontConfigRepository storefrontConfigRepository
    ) {
        this.pharmacyQueryService = pharmacyQueryService;
        this.storefrontConfigRepository = storefrontConfigRepository;
    }

    @Transactional(readOnly = true)
    public StorefrontIdentityResponse getPublicIdentityBySlug(String slug) {
        PharmacyPublicIdentity pharmacy = pharmacyQueryService.findPublicBySlug(slug)
            .orElseThrow(() -> new StorefrontNotFoundException(slug));

        if (pharmacy.status() != PharmacyStatus.ACTIVE) {
            throw new StorefrontUnavailableException(pharmacy.slug());
        }

        StorefrontConfigEntity config = storefrontConfigRepository.findById(pharmacy.id()).orElse(null);
        return toResponse(pharmacy, config);
    }

    @Transactional
    public StorefrontIdentityResponse updateOwnStorefront(
        UUID pharmacyId,
        String ownerSubject,
        UpdateStorefrontRequest request
    ) {
        if (!pharmacyQueryService.isOwnedBy(pharmacyId, ownerSubject)) {
            throw new AccessDeniedException("You are not authorized to manage this pharmacy storefront.");
        }

        PharmacyPublicIdentity pharmacy = pharmacyQueryService.findPublicById(pharmacyId)
            .orElseThrow(() -> new StorefrontNotFoundException(pharmacyId.toString()));

        String normalizedHex = request.accentHex() == null || request.accentHex().isBlank()
            ? null
            : request.accentHex().trim().toLowerCase(Locale.ROOT);

        StorefrontConfigEntity entity = storefrontConfigRepository.findById(pharmacyId)
            .map(existing -> {
                existing.update(request.logoUrl(), request.preset(), normalizedHex, request.navLinks());
                return existing;
            })
            .orElseGet(() -> new StorefrontConfigEntity(
                pharmacyId,
                request.logoUrl(),
                request.preset(),
                normalizedHex,
                request.navLinks()
            ));

        StorefrontConfigEntity saved = storefrontConfigRepository.save(entity);
        return toResponse(pharmacy, saved);
    }

    private StorefrontIdentityResponse toResponse(
        PharmacyPublicIdentity pharmacy,
        StorefrontConfigEntity config
    ) {
        StorefrontBrandingDto branding = config == null
            ? new StorefrontBrandingDto(StorefrontThemePreset.TEAL, null, List.of())
            : new StorefrontBrandingDto(
                config.getThemePreset(),
                config.getAccentHex(),
                config.getNavLinks()
            );

        StorefrontRegulatoryDto regulatory = new StorefrontRegulatoryDto(
            pharmacy.licenseNumber(),
            pharmacy.licensingAuthority(),
            pharmacy.supervisingPharmacist(),
            pharmacy.address(),
            pharmacy.operatingHours()
        );

        return new StorefrontIdentityResponse(
            pharmacy.id(),
            pharmacy.slug(),
            pharmacy.displayName(),
            pharmacy.tagline(),
            config == null ? null : config.getLogoUrl(),
            pharmacy.status(),
            pharmacy.isVerified(),
            branding,
            regulatory
        );
    }
}
