package in.mysteriouszero.dawaza_backend.storefront;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import in.mysteriouszero.dawaza_backend.pharmacy.api.PharmacyStatus;
import in.mysteriouszero.dawaza_backend.platform.api.GlobalExceptionHandler;
import in.mysteriouszero.dawaza_backend.platform.security.SecurityConfig;
import in.mysteriouszero.dawaza_backend.storefront.api.StorefrontBrandingDto;
import in.mysteriouszero.dawaza_backend.storefront.api.StorefrontIdentityResponse;
import in.mysteriouszero.dawaza_backend.storefront.api.StorefrontNavLink;
import in.mysteriouszero.dawaza_backend.storefront.api.StorefrontRegulatoryDto;
import in.mysteriouszero.dawaza_backend.storefront.api.StorefrontThemePreset;
import in.mysteriouszero.dawaza_backend.storefront.internal.StorefrontExceptionHandler;
import in.mysteriouszero.dawaza_backend.storefront.internal.StorefrontNotFoundException;
import in.mysteriouszero.dawaza_backend.storefront.internal.StorefrontPortalController;
import in.mysteriouszero.dawaza_backend.storefront.internal.StorefrontPublicController;
import in.mysteriouszero.dawaza_backend.storefront.internal.StorefrontService;
import in.mysteriouszero.dawaza_backend.storefront.internal.StorefrontUnavailableException;
import java.util.List;
import java.util.UUID;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest({StorefrontPublicController.class, StorefrontPortalController.class})
@Import({SecurityConfig.class, GlobalExceptionHandler.class, StorefrontExceptionHandler.class})
@ActiveProfiles("test")
class StorefrontControllerTest {

    private static final UUID PHARMACY_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private StorefrontService storefrontService;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Test
    void publicIdentityReturnsStorefrontWithCacheHeaders() throws Exception {
        StorefrontIdentityResponse response = sampleResponse();
        when(storefrontService.getPublicIdentityBySlug("sharma-medical")).thenReturn(response);

        mockMvc.perform(get("/api/v1/storefronts/sharma-medical/identity"))
            .andExpect(status().isOk())
            .andExpect(header().string("Cache-Control", Matchers.containsString("max-age=60")))
            .andExpect(jsonPath("$.slug").value("sharma-medical"))
            .andExpect(jsonPath("$.displayName").value("Sharma Medical & Wellness"))
            .andExpect(jsonPath("$.branding.preset").value("teal"))
            .andExpect(jsonPath("$.regulatory.licenseNumber").value("MH-MZ4-2024-00841"))
            .andExpect(jsonPath("$.ownerSubject").doesNotExist());
    }

    @Test
    void unknownSlugReturns404ProblemDetail() throws Exception {
        when(storefrontService.getPublicIdentityBySlug("missing"))
            .thenThrow(new StorefrontNotFoundException("missing"));

        mockMvc.perform(get("/api/v1/storefronts/missing/identity"))
            .andExpect(status().isNotFound())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.type").value("urn:dawaza:problem:storefront-not-found"));
    }

    @Test
    void inactivePharmacyReturns503ProblemDetail() throws Exception {
        when(storefrontService.getPublicIdentityBySlug("paused-pharmacy"))
            .thenThrow(new StorefrontUnavailableException("paused-pharmacy"));

        mockMvc.perform(get("/api/v1/storefronts/paused-pharmacy/identity"))
            .andExpect(status().isServiceUnavailable())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.type").value("urn:dawaza:problem:storefront-unavailable"));
    }

    @Test
    void portalUpdateRejectsCustomerRole() throws Exception {
        mockMvc.perform(put("/api/v1/portal/storefront")
                .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_CUSTOMER")))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"preset\":\"teal\",\"accentHex\":\"#0f766e\",\"navLinks\":[]}"))
            .andExpect(status().isForbidden());
    }

    @Test
    void portalUpdateValidatesBrandingPayload() throws Exception {
        mockMvc.perform(put("/api/v1/portal/storefront")
                .with(jwt()
                    .jwt(j -> j.subject("owner-1").claim("pharmacy_id", PHARMACY_ID.toString()))
                    .authorities(new SimpleGrantedAuthority("ROLE_PHARMACY_OWNER")))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"logoUrl\":\"javascript:alert(1)\",\"preset\":\"teal\",\"accentHex\":\"invalid\",\"navLinks\":[]}"))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.errors.logoUrl").isNotEmpty())
            .andExpect(jsonPath("$.errors.accentHex").isNotEmpty());
    }

    @Test
    void portalUpdateRejectsNonOwnerWith403() throws Exception {
        when(storefrontService.updateOwnStorefront(eq(PHARMACY_ID), eq("other-owner"), any()))
            .thenThrow(new AccessDeniedException("Not owner"));

        mockMvc.perform(put("/api/v1/portal/storefront")
                .with(jwt()
                    .jwt(j -> j.subject("other-owner").claim("pharmacy_id", PHARMACY_ID.toString()))
                    .authorities(new SimpleGrantedAuthority("ROLE_PHARMACY_OWNER")))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"preset\":\"emerald\",\"accentHex\":\"#047857\",\"navLinks\":[]}"))
            .andExpect(status().isForbidden());
    }

    @Test
    void portalUpdateSucceedsForAuthorizedOwner() throws Exception {
        when(storefrontService.updateOwnStorefront(eq(PHARMACY_ID), eq("owner-1"), any()))
            .thenReturn(sampleResponse());

        mockMvc.perform(put("/api/v1/portal/storefront")
                .with(jwt()
                    .jwt(j -> j.subject("owner-1").claim("pharmacy_id", PHARMACY_ID.toString()))
                    .authorities(new SimpleGrantedAuthority("ROLE_PHARMACY_OWNER")))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"logoUrl\":\"https://cdn.dawaza.in/logo.png\",\"preset\":\"teal\",\"accentHex\":\"#0f766e\",\"navLinks\":[{\"label\":\"Categories\",\"href\":\"#categories\"}]}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.slug").value("sharma-medical"));
    }

    private static StorefrontIdentityResponse sampleResponse() {
        return new StorefrontIdentityResponse(
            PHARMACY_ID,
            "sharma-medical",
            "Sharma Medical & Wellness",
            "Trusted neighbourhood pharmacy",
            "https://cdn.dawaza.in/logo.png",
            PharmacyStatus.ACTIVE,
            true,
            new StorefrontBrandingDto(
                StorefrontThemePreset.TEAL,
                "#0f766e",
                List.of(new StorefrontNavLink("Categories", "#categories"))
            ),
            new StorefrontRegulatoryDto(
                "MH-MZ4-2024-00841",
                "Maharashtra FDA",
                "Dr. Rajesh Sharma",
                "14 MG Road, Mumbai",
                "08:00 - 23:00 IST"
            )
        );
    }
}
