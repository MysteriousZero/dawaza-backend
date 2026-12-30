package in.mysteriouszero.dawaza_backend.pharmacy.internal;

import in.mysteriouszero.dawaza_backend.pharmacy.api.PharmacyPublicIdentity;
import in.mysteriouszero.dawaza_backend.pharmacy.api.PharmacyQueryService;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
class PharmacyServiceImpl implements PharmacyQueryService {

    private final PharmacyRepository pharmacyRepository;

    PharmacyServiceImpl(PharmacyRepository pharmacyRepository) {
        this.pharmacyRepository = pharmacyRepository;
    }

    @Override
    public Optional<PharmacyPublicIdentity> findPublicBySlug(String slug) {
        if (slug == null || slug.isBlank()) {
            return Optional.empty();
        }
        return pharmacyRepository.findBySlugIgnoreCase(slug.trim())
            .map(PharmacyEntity::toPublicIdentity);
    }

    @Override
    public Optional<PharmacyPublicIdentity> findPublicById(UUID pharmacyId) {
        return pharmacyRepository.findById(pharmacyId)
            .map(PharmacyEntity::toPublicIdentity);
    }

    @Override
    public boolean isOwnedBy(UUID pharmacyId, String ownerSubject) {
        if (pharmacyId == null || ownerSubject == null || ownerSubject.isBlank()) {
            return false;
        }
        return pharmacyRepository.findById(pharmacyId)
            .map(entity -> entity.getOwnerSubject().equals(ownerSubject))
            .orElse(false);
    }
}
