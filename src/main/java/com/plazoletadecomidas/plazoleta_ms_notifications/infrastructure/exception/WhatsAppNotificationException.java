package com.plazoletadecomidas.plazoleta_ms_notifications.infrastructure.exception;

public class WhatsAppNotificationException extends RuntimeException {

    public WhatsAppNotificationException(String message) {
        super(message);
    }

    public WhatsAppNotificationException(String message, Throwable cause) {
        super(message, cause);
    }
}
