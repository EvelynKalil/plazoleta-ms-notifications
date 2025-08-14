package com.plazoletadecomidas.plazoleta_ms_notifications.application.handler;

import com.plazoletadecomidas.plazoleta_ms_notifications.domain.api.NotificationSenderPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class NotificationHandler {

    private final NotificationSenderPort sender;

    public void orderReady(String phone, String orderId, String reference) {
        sender.sendOrderReady(phone, orderId, reference);
    }
}
