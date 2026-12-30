package in.mysteriouszero.dawaza_backend.platform.security;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;

/**
 * Extracts Spring Security {@code SCOPE_*} and {@code ROLE_*} authorities from JWT claims.
 * Preserves standard OAuth scopes and maps {@code roles} / {@code realm_access.roles} claims.
 */
public class JwtRoleConverter implements Converter<Jwt, Collection<GrantedAuthority>> {

    private final JwtGrantedAuthoritiesConverter scopeConverter = new JwtGrantedAuthoritiesConverter();

    @Override
    public Collection<GrantedAuthority> convert(Jwt jwt) {
        Set<GrantedAuthority> authorities = new LinkedHashSet<>(scopeConverter.convert(jwt));

        extractRoleList(jwt.getClaim("roles"), authorities);

        Object realmAccess = jwt.getClaim("realm_access");
        if (realmAccess instanceof Map<?, ?> realmMap) {
            extractRoleList(realmMap.get("roles"), authorities);
        }

        return authorities;
    }

    private void extractRoleList(Object rawRoles, Set<GrantedAuthority> authorities) {
        if (!(rawRoles instanceof Collection<?> roles)) {
            return;
        }
        for (Object item : roles) {
            if (item instanceof String role && !role.isBlank()) {
                String upper = role.toUpperCase(Locale.ROOT);
                String normalized = upper.startsWith("ROLE_") ? upper : "ROLE_" + upper;
                authorities.add(new SimpleGrantedAuthority(normalized));
            }
        }
    }
}
