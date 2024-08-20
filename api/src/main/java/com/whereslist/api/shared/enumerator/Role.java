package com.whereslist.api.shared.enumerator;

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
    ROLE_PLACE_MANAGER("place_manager"),
    /**
     * Represents an event organizer responsible for organizing events.
     */
    ROLE_EVENT_ORGANIZER("event_organizer"),
    /**
     * Represents an event manager who assists the event organizer in managing events.
     */
    ROLE_EVENT_MANAGER("event_manager"),
    /**
     * Represents a product seller responsible for selling products.
     */
    ROLE_PRODUCT_SELLER("product_seller"),
    /**
     * Represents a service provider who offers services.
     */
    ROLE_SERVICE_PROVIDER("service_provider");

    private final String value;

    Role(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

}
