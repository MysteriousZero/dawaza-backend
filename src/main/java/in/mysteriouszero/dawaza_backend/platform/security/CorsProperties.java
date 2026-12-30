package in.mysteriouszero.dawaza_backend.platform.security;

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * CORS configuration properties for the separate SvelteKit frontend.
 */
@ConfigurationProperties(prefix = "dawaza.cors")
public record CorsProperties(List<String> allowedOrigins) {

    public CorsProperties {
        allowedOrigins = allowedOrigins == null ? List.of() : List.copyOf(allowedOrigins);
        if (allowedOrigins.contains("*")) {
            throw new IllegalArgumentException("Wildcard '*' CORS origin is not permitted");
        }
    }
}
