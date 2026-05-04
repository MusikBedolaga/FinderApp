package com.finder.match.kafka;

/**
 * Топики Kafka. {@code finder.match.created} слушает chat-service (создание чата).
 */
public final class Topics {

    public static final String MATCH_CREATED = "finder.match.created";
    public static final String SWIPE_CREATED = "finder.swipe.created";

    private Topics() {}
}
