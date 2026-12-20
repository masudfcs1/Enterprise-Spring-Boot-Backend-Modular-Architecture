@org.springframework.modulith.ApplicationModule(
        displayName = "Notifications",
        allowedDependencies = {"shared", "identity :: api", "identity :: dto", "identity :: events", "organization :: events"}
)
package com.company.platform.notification;
