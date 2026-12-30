package in.mysteriouszero.dawaza_backend.storefront;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import in.mysteriouszero.dawaza_backend.TestcontainersConfiguration;
import in.mysteriouszero.dawaza_backend.pharmacy.api.PharmacyStatus;
import in.mysteriouszero.dawaza_backend.pharmacy.internal.PharmacyEntity;
import in.mysteriouszero.dawaza_backend.pharmacy.internal.PharmacyRepository;
import in.mysteriouszero.dawaza_backend.storefront.api.StorefrontIdentityResponse;
import in.mysteriouszero.dawaza_backend.storefront.api.StorefrontNavLink;
import in.mysteriouszero.dawaza_backend.storefront.api.StorefrontThemePreset;
import in.mysteriouszero.dawaza_backend.storefront.api.UpdateStorefrontRequest;
import in.mysteriouszero.dawaza_backend.storefront.internal.StorefrontService;
import in.mysteriouszero.dawaza_backend.storefront.internal.StorefrontUnavailableException;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.context.ActiveProfiles;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@ActiveProfiles("test")
class StorefrontIntegrationTests {

    @Autowired
    private PharmacyRepository pharmacyRepository;

    @Autowired
    private StorefrontService storefrontService;

    @Test
    void persistsBrandingAndEnforcesTenantIsolation() {
        UUID activeId = UUID.randomUUID();
        pharmacyRepository.save(new PharmacyEntity(
            activeId,
            "sharma-medical-" + activeId.toString().substring(0, 6),
            "Sharma Medical",
            "Neighbourhood pharmacy",
            PharmacyStatus.ACTIVE,
            true,
            "MH-MZ4-001",
            "Maharashtra FDA",
            "Dr. Sharma",
            "14 MG Road, Mumbai",
            "08:00 - 22:00",
            "owner-sub-1"
        ));

        StorefrontIdentityResponse updated = storefrontService.updateOwnStorefront(
            activeId,
            "owner-sub-1",
            new UpdateStorefrontRequest(
                "https://cdn.dawaza.in/sharma.png",
                StorefrontThemePreset.INDIGO,
                "#4338CA",
                List.of(new StorefrontNavLink("Categories", "#categories"))
            )
        );

        assertThat(updated.branding().preset()).isEqualTo(StorefrontThemePreset.INDIGO);
        assertThat(updated.branding().accentHex()).isEqualTo("#4338ca");
        assertThat(updated.branding().navLinks()).hasSize(1);

        assertThatThrownBy(() -> storefrontService.updateOwnStorefront(
            activeId,
            "attacker-sub",
            new UpdateStorefrontRequest(null, StorefrontThemePreset.TEAL, null, List.of())
        )).isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void rejectsInactivePharmacyStorefrontRetrieval() {
        UUID inactiveId = UUID.randomUUID();
        String slug = "inactive-" + inactiveId.toString().substring(0, 6);
        pharmacyRepository.save(new PharmacyEntity(
            inactiveId,
            slug,
            "Inactive Pharmacy",
            "Temporarily closed",
            PharmacyStatus.INACTIVE,
            false,
            "MH-MZ4-002",
            "Maharashtra FDA",
            "Dr. Rao",
            "20 Link Road, Pune",
            "Closed",
            "owner-sub-2"
        ));

        assertThatThrownBy(() -> storefrontService.getPublicIdentityBySlug(slug))
            .isInstanceOf(StorefrontUnavailableException.class);
    }
}
