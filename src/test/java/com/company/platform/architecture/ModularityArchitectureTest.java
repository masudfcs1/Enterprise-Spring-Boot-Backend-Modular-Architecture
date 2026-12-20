package com.company.platform.architecture;

import com.company.platform.PlatformApplication;
import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;
import org.springframework.modulith.docs.Documenter;

class ModularityArchitectureTest {

    private static final ApplicationModules MODULES = ApplicationModules.of(PlatformApplication.class);

    @Test
    void verifiesStrictModuleBoundariesAndNoCycles() {
        MODULES.verify();
    }

    @Test
    void writesModuleDocumentationDiagrams() {
        new Documenter(MODULES)
                .writeDocumentation()
                .writeIndividualModulesAsPlantUml();
    }
}
