package in.mysteriouszero.dawaza_backend.storefront.internal;

import in.mysteriouszero.dawaza_backend.storefront.api.StorefrontNavLink;
import in.mysteriouszero.dawaza_backend.storefront.api.StorefrontThemePreset;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "storefront_configs")
public class StorefrontConfigEntity {

    @Id
    @Column(name = "pharmacy_id")
    private UUID pharmacyId;

    @Column(name = "logo_url", length = 512)
    private String logoUrl;

    @Enumerated(EnumType.STRING)
    @Column(name = "theme_preset", nullable = false, length = 32)
    private StorefrontThemePreset themePreset;

    @Column(name = "accent_hex", length = 7)
    private String accentHex;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "nav_links", nullable = false, columnDefinition = "jsonb")
    private List<StorefrontNavLink> navLinks;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected StorefrontConfigEntity() {
    }

    public StorefrontConfigEntity(
        UUID pharmacyId,
        String logoUrl,
        StorefrontThemePreset themePreset,
        String accentHex,
        List<StorefrontNavLink> navLinks
    ) {
        this.pharmacyId = pharmacyId;
        this.logoUrl = logoUrl;
        this.themePreset = themePreset == null ? StorefrontThemePreset.TEAL : themePreset;
        this.accentHex = accentHex;
        this.navLinks = navLinks == null ? List.of() : List.copyOf(navLinks);
        this.updatedAt = Instant.now();
    }

    public void update(
        String logoUrl,
        StorefrontThemePreset themePreset,
        String accentHex,
        List<StorefrontNavLink> navLinks
    ) {
        this.logoUrl = logoUrl;
        this.themePreset = themePreset;
        this.accentHex = accentHex;
        this.navLinks = navLinks == null ? List.of() : List.copyOf(navLinks);
        this.updatedAt = Instant.now();
    }

    public String getLogoUrl() {
        return logoUrl;
    }

    public StorefrontThemePreset getThemePreset() {
        return themePreset;
    }

    public String getAccentHex() {
        return accentHex;
    }

    public List<StorefrontNavLink> getNavLinks() {
        return navLinks == null ? List.of() : List.copyOf(navLinks);
    }
}
