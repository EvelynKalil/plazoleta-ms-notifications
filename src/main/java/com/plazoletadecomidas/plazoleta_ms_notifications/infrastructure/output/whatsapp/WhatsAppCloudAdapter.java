package com.plazoletadecomidas.plazoleta_ms_notifications.infrastructure.output.whatsapp;

import com.plazoletadecomidas.plazoleta_ms_notifications.domain.api.NotificationSenderPort;
import com.plazoletadecomidas.plazoleta_ms_notifications.infrastructure.exception.WhatsAppNotificationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
@Profile("whatsapp-cloud")
public class WhatsAppCloudAdapter implements NotificationSenderPort {

    static final String BASE_URL = "https://graph.facebook.com/v20.0/";
    static final Duration TIMEOUT = Duration.ofSeconds(10);

    private final String token;
    private final String phoneNumberId;
    private final WebClient client;

    /**
     * Constructor principal usado por Spring para inyectar dependencias.
     */
    @Autowired
    public WhatsAppCloudAdapter(
            @Value("${whatsapp.token}") String token,
            @Value("${whatsapp.phoneNumberId}") String phoneNumberId,
            WebClient.Builder builder
    ) {
        this.token = token;
        this.phoneNumberId = phoneNumberId;
        this.client = builder
                .baseUrl(BASE_URL)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    /**
     * Constructor alternativo para uso en pruebas unitarias.
     */
    WhatsAppCloudAdapter(String token, String phoneNumberId, WebClient client) {
        this.token = token;
        this.phoneNumberId = phoneNumberId;
        this.client = client;
    }

    @Override
    public void sendOrderReady(String phone, String orderId, String pin) {
        String msisdn = phone.replace("+", "").replace(" ", "");
        Map<String, Object> payload = Map.of(
                "messaging_product", "whatsapp",
                "to", msisdn,
                "type", "template",
                "template", Map.of(
                        "name", "order_ready",
                        "language", Map.of("code", "es_CO"),
                        "components", List.of(
                                Map.of(
                                        "type", "body",
                                        "parameters", List.of(
                                                Map.of("type", "text", "text", orderId),
                                                Map.of("type", "text", "text", pin)
                                        )
                                )
                        )
                )
        );

        client.post()
                .uri("/{id}/messages", phoneNumberId)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .bodyValue(payload)
                .exchangeToMono(cr -> cr.bodyToMono(String.class)
                        .map(body -> {
                            if (cr.statusCode().isError()) {
                                throw new WhatsAppNotificationException("HTTP " + cr.statusCode() + ": " + body);
                            }
                            return body;
                        }))
                .timeout(TIMEOUT)
                .block();
    }
}
