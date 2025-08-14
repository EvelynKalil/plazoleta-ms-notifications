package com.plazoletadecomidas.plazoleta_ms_notifications.application.handler;

import com.plazoletadecomidas.plazoleta_ms_notifications.domain.api.NotificationSenderPort;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.mockito.Mockito.*;

class NotificationHandlerTest {

    @Test
    void shouldCallSendOrderReadyWithCorrectParameters() {
        // Arrange
        NotificationSenderPort mockSender = Mockito.mock(NotificationSenderPort.class);
        NotificationHandler handler = new NotificationHandler(mockSender);

        String phone = "+573001112233";
        String orderId = "12345";
        String reference = "5678";

        // Act
        handler.orderReady(phone, orderId, reference);

        // Assert
        verify(mockSender, times(1))
                .sendOrderReady(phone, orderId, reference);
    }
}
