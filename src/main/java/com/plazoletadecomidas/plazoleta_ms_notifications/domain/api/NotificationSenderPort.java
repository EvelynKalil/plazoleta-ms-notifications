// domain/api/NotificationSenderPort.java
package com.plazoletadecomidas.plazoleta_ms_notifications.domain.api;

public interface NotificationSenderPort {
    void sendOrderReady(String e164Phone, String orderId, String reference);
}
