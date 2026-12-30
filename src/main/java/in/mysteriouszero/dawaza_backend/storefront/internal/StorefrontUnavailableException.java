package in.mysteriouszero.dawaza_backend.storefront.internal;

public class StorefrontUnavailableException extends RuntimeException {

    public StorefrontUnavailableException(String slug) {
        super("The pharmacy storefront for '" + slug + "' is currently unavailable.");
    }
}
