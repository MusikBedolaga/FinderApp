package com.finder.notify.kafka;

/**
 * Топики согласованы с auth, match, chat.
 */
public final class Topics {
    public static final String USER_REGISTERED = "user.registered";
    public static final String MATCH_CREATED = "finder.match.created";
    public static final String MESSAGE_CREATED = "finder.message.created";
    public static final String MESSAGE_BLOCKED = "finder.message.blocked";

    private Topics() {}
}
