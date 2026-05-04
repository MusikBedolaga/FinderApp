package com.finder.chat.kafka;

/**
 * match-service публикует в {@link #MATCH_CREATED}; уведомления — {@link #MESSAGE_NEW_FOR_NOTIFICATION}.
 */
public final class Topics {
    public static final String MATCH_CREATED = "finder.match.created";
    /** Совместимость: notification-service подписан на старое имя. */
    public static final String MESSAGE_NEW_FOR_NOTIFICATION = "finder.message.new";
    public static final String MESSAGE_CREATED = "finder.message.created";
    public static final String MESSAGE_BLOCKED = "finder.message.blocked";

    private Topics() {}
}
