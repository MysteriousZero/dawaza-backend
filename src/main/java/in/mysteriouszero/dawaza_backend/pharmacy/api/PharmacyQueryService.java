package in.mysteriouszero.dawaza_backend.pharmacy.api;

import java.util.Optional;
import java.util.UUID;

/**
 * Public query contract exposed by the {@code pharmacy} module.
 */
public interface PharmacyQueryService {

    Optional<PharmacyPublicIdentity> findPublicBySlug(String slug);

    Optional<PharmacyPublicIdentity> findPublicById(UUID pharmacyId);

    boolean isOwnedBy(UUID pharmacyId, String ownerSubject);
}
