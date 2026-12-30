package in.mysteriouszero.dawaza_backend.storefront.internal;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StorefrontConfigRepository extends JpaRepository<StorefrontConfigEntity, UUID> {
}
