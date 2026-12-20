@org.springframework.modulith.ApplicationModule(
        displayName = "Audit & Security Events",
        allowedDependencies = {"shared", "identity :: events", "organization :: events", "file :: events"}
)
package com.company.platform.audit;
