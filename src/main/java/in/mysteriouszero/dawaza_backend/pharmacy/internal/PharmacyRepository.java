package in.mysteriouszero.dawaza_backend.pharmacy.internal;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PharmacyRepository extends JpaRepository<PharmacyEntity, UUID> {

    Optional<PharmacyEntity> findBySlugIgnoreCase(String slug);
}
