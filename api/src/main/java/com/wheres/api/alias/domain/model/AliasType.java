package com.wheres.api.alias.domain.model;

import java.util.stream.Stream;

/**
 * Represents the alias type.
 *
 * @author Pedro Lucas
 * @since 1.0
 */
public enum AliasType {
    /**
     * Represents the alias of a place.
     */
    PLACE("PL"),
    /**
     * Represents the alias of a person.
     */
    PERSON("PE"),
    /**
     * Represents the alias of an event.
     */
    EVENT("EV"),
    /**
     * Represents the alias of a service provider profile.
     */
    SERVICE_PROVIDER("SP"),
    /**
     * Represents the alias of a community.
     */
    COMMUNITY("CM");

    private final String value;

    AliasType(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public static AliasType of(String value) {
        if (value == null) {
            return null;
        }
        return Stream.of(AliasType.values())
                .filter(c -> c.getValue().equals(value))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Invalid alias type: " + value));
    }

}
