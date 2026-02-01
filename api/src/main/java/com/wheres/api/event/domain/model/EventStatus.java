package com.wheres.api.event.domain.model;

/**
 * Represents the lifecycle status of an event.
 * Events transition through these states based on user actions and time.
 *
 * @author Pedro Lucas
 * @since 1.0
 */
public enum EventStatus {
    /**
     * Event is being created, invisible to the public.
     */
    DRAFT,

    /**
     * Event is visible and accepting confirmations.
     */
    PUBLISHED,

    /**
     * Event is currently happening.
     */
    ONGOING,

    /**
     * Event has ended; maintains history and reviews.
     */
    FINISHED,

    /**
     * Event was cancelled; displays notice but maintains history.
     */
    CANCELED
}
