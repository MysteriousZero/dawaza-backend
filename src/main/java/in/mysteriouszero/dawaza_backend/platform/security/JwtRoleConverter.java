package in.mysteriouszero.dawaza_backend.platform.security;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

/**
 * Extracts Spring Security {@code ROLE_*} authorities from JWT claims.
 * Supports top-level {@code roles} and OIDC {@code realm_access.roles} claims.
 */
public class JwtRoleConverter implements Converter<Jwt, Collection<GrantedAuthority>> {

    @Override
    public Collection<GrantedAuthority> convert(Jwt jwt) {
        Set<GrantedAuthority> authorities = new LinkedHashSet<>();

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
                String normalized = role.startsWith("ROLE_") ? role : "ROLE_" + role.toUpperCase();
                authorities.add(new SimpleGrantedAuthority(normalized));
            }
        }
    }
}
