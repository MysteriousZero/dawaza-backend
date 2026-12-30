package in.mysteriouszero.dawaza_backend.platform.security;

/**
 * Canonical authorization roles recognized by the Dawaza backend.
 */
public enum Role {
    CUSTOMER,
    PHARMACY_OWNER,
    PHARMACIST,
    PLATFORM_ADMIN;

    public String authority() {
        return "ROLE_" + name();
    }
}
