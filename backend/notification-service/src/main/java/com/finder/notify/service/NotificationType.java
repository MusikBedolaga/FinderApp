package com.finder.notify.service;

/**
 * Значения поля {@code type} у сущности уведомления.
 */
public final class NotificationType {

    public static final String USER_REGISTERED = "USER_REGISTERED";
    public static final String MATCH = "MATCH";
    public static final String MESSAGE = "MESSAGE";
    public static final String MESSAGE_BLOCKED = "MESSAGE_BLOCKED";

    private NotificationType() {}
}
