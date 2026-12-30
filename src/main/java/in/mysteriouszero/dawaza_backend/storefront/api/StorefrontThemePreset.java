package in.mysteriouszero.dawaza_backend.storefront.api;

import com.fasterxml.jackson.annotation.JsonValue;
import java.util.Locale;

/**
 * Approved storefront theme presets.
 */
public enum StorefrontThemePreset {
    TEAL,
    EMERALD,
    INDIGO,
    AMBER,
    SLATE;

    @JsonValue
    public String jsonValue() {
        return name().toLowerCase(Locale.ROOT);
    }
}
