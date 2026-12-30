package in.mysteriouszero.dawaza_backend.storefront.internal;

public class StorefrontNotFoundException extends RuntimeException {

    public StorefrontNotFoundException(String slug) {
        super("No pharmacy storefront was found for slug '" + slug + "'.");
    }
}
