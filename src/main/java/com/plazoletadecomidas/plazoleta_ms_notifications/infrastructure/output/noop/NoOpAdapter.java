package com.plazoletadecomidas.plazoleta_ms_notifications.infrastructure.output.noop;

import com.plazoletadecomidas.plazoleta_ms_notifications.domain.api.NotificationSenderPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@Profile("!whatsapp-cloud")
public class NoOpAdapter implements NotificationSenderPort {
    @Override
    public void sendOrderReady(String phone, String orderId, String reference) {
        log.info("NoOp: enviaría WhatsApp a {} -> pedido={}, referencia={}", phone, orderId, reference);
    }
}
