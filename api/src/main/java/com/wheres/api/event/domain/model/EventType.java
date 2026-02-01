package com.wheres.api.event.domain.model;

/**
 * Represents how an event is conducted.
 *
 * @author Pedro Lucas
 * @since 1.0
 */
public enum EventType {
    /**
     * Event happens online only.
     */
    ONLINE,

    /**
     * Event happens in person at a physical location.
     */
    PRESENTIAL,

    /**
     * Event has both online and in-person components.
     */
    HYBRID
}
