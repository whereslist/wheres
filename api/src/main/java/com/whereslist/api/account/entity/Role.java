package com.whereslist.api.account.entity;

import java.util.Arrays;
import java.util.Optional;

/**
 * Enum representing the different roles a user can have in the application.
 * These roles are used to manage access control and permissions.
 *
 * @author Pedro Lucas
 * @since 1.0
 */
public enum Role {
    /**
     * Represents an administrator with full access and control over the application.
     */
    ROLE_ADMIN("admin"),
    /**
     * Represents a standard user with limited access to the application's features.
     */
    ROLE_USER("user"),
    /**
     * Represents a place owner who has the ability to manage their place-related resources.
     */
    ROLE_PLACE_OWNER("place_owner"),
    /**
     * Represents a place manager who assists the place owner in managing place-related resources.
     */
    ROLE_PLACE_EDITOR("place_editor"),
    /**
     * Represents an event owner responsible for organizing events.
     */
    ROLE_EVENT_OWNER("event_owner"),
    /**
     * Represents an event manager who assists the event organizer in managing events.
     */
    ROLE_EVENT_EDITOR("event_editor"),
    /**
     * Represents a product seller responsible for selling products.
     */
    ROLE_PRODUCT_OWNER("product_owner"),
    /**
     * Represents a service provider who offers services.
     */
    ROLE_SERVICE_OWNER("service_owner");

    private final String value;

    Role(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public static Role convertValue(String value) {
        if (value == null) {
            return null;
        }
        return Arrays.stream(values())
                .filter(role -> role.getValue().equalsIgnoreCase(value))
                .findFirst()
                .orElse(null);
    }

}
