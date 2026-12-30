package in.mysteriouszero.dawaza_backend;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

class ModularityTests {

    private static final List<String> DOMAIN_MODULES = List.of(
        "identity",
        "pharmacy",
        "storefront",
        "catalog",
        "order",
        "payment",
        "notification",
        "audit"
    );

    @Test
    void verifiesModularStructure() {
        ApplicationModules modules = ApplicationModules.of(DawazaBackendApplication.class);
        modules.verify();

        for (String moduleName : DOMAIN_MODULES) {
            assertThat(modules.getModuleByName(moduleName)).isPresent();
        }
    }
}
