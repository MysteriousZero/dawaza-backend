package in.mysteriouszero.dawaza_backend.platform.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

class JwtRoleConverterTest {

    private final JwtRoleConverter converter = new JwtRoleConverter();

    @Test
    void convertsTopLevelAndRealmAccessRoles() {
        Jwt jwt = new Jwt(
            "token",
            Instant.now(),
            Instant.now().plusSeconds(300),
            Map.of("alg", "RS256"),
            Map.of(
                "sub", "user-123",
                "roles", List.of("customer", "ROLE_PHARMACIST"),
                "realm_access", Map.of("roles", List.of("pharmacy_staff", "admin"))
            )
        );

        Collection<GrantedAuthority> authorities = converter.convert(jwt);

        assertThat(authorities)
            .extracting(GrantedAuthority::getAuthority)
            .containsExactlyInAnyOrder(
                "ROLE_CUSTOMER",
                "ROLE_PHARMACIST",
                "ROLE_PHARMACY_STAFF",
                "ROLE_ADMIN"
            );
    }

    @Test
    void rejectsWildcardCorsOrigin() {
        assertThatThrownBy(() -> new CorsProperties(List.of("*")))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Wildcard");
    }
}
