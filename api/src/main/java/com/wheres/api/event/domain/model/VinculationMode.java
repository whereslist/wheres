package com.wheres.api.event.domain.model;

/**
 * Defines how a parent event handles child event linking requests.
 *
 * <p>The parent event organizer configures this once. Any event that declares
 * this event as its parent is subject to the mode's rules.</p>
 *
 * @author Pedro Lucas
 * @since 1.0
 */
public enum VinculationMode {

    /**
     * Any event that declares this as parent is automatically approved and
     * immediately listed on the parent's page.
     */
    OPEN,

    /**
     * Only accounts listed as co-organizers (staff) of the parent event
     * can link sub-events automatically. Others require approval.
     */
    STAFF_ONLY,

    /**
     * All link requests require explicit manual approval from the parent
     * event organizer before the child event appears on the parent's page.
     */
    MODERATED
}
