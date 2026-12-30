package in.mysteriouszero.dawaza_backend.pharmacy.internal;

import in.mysteriouszero.dawaza_backend.pharmacy.api.PharmacyPublicIdentity;
import in.mysteriouszero.dawaza_backend.pharmacy.api.PharmacyStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "pharmacies")
public class PharmacyEntity {

    @Id
    private UUID id;

    @Column(nullable = false, unique = true, length = 80)
    private String slug;

    @Column(name = "display_name", nullable = false, length = 120)
    private String displayName;

    @Column(nullable = false, length = 200)
    private String tagline;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private PharmacyStatus status;

    @Column(name = "is_verified", nullable = false)
    private boolean isVerified;

    @Column(name = "license_number", nullable = false, length = 80)
    private String licenseNumber;

    @Column(name = "licensing_authority", nullable = false, length = 120)
    private String licensingAuthority;

    @Column(name = "supervising_pharmacist", nullable = false, length = 120)
    private String supervisingPharmacist;

    @Column(nullable = false, length = 255)
    private String address;

    @Column(name = "operating_hours", nullable = false, length = 120)
    private String operatingHours;

    @Column(name = "owner_subject", nullable = false, length = 128)
    private String ownerSubject;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected PharmacyEntity() {
    }

    public PharmacyEntity(
        UUID id,
        String slug,
        String displayName,
        String tagline,
        PharmacyStatus status,
        boolean isVerified,
        String licenseNumber,
        String licensingAuthority,
        String supervisingPharmacist,
        String address,
        String operatingHours,
        String ownerSubject
    ) {
        this.id = id;
        this.slug = slug;
        this.displayName = displayName;
        this.tagline = tagline;
        this.status = status;
        this.isVerified = isVerified;
        this.licenseNumber = licenseNumber;
        this.licensingAuthority = licensingAuthority;
        this.supervisingPharmacist = supervisingPharmacist;
        this.address = address;
        this.operatingHours = operatingHours;
        this.ownerSubject = ownerSubject;
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    public UUID getId() {
        return id;
    }

    public String getOwnerSubject() {
        return ownerSubject;
    }

    public PharmacyPublicIdentity toPublicIdentity() {
        return new PharmacyPublicIdentity(
            id,
            slug,
            displayName,
            tagline,
            status,
            isVerified,
            licenseNumber,
            licensingAuthority,
            supervisingPharmacist,
            address,
            operatingHours
        );
    }
}
