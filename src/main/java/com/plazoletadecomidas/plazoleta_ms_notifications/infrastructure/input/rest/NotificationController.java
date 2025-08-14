// infrastructure/input/rest/NotificationController.java
package com.plazoletadecomidas.plazoleta_ms_notifications.infrastructure.input.rest;

import com.plazoletadecomidas.plazoleta_ms_notifications.application.handler.NotificationHandler;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationHandler handler;

    @PostMapping("/order-ready")
    public ResponseEntity<Void> orderReady(@RequestBody OrderReadyRequest req) {
        handler.orderReady(req.getPhone(), req.getOrderId(), req.getReference());
        return ResponseEntity.accepted().build();
    }

    @Data
    public static class OrderReadyRequest {
        private String phone;     // E.164 (+573…)
        private String orderId;   // {{1}} de la plantilla
        private String reference; // {{2}} de la plantilla (antes “PIN”)
    }
}
