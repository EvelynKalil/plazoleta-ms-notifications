package com.plazoletadecomidas.plazoleta_ms_notifications.infrastructure.output.whatsapp;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.Map;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class WhatsAppCloudAdapterTest {

    private WebClient.RequestBodyUriSpec requestBodyUriSpec;
    private WebClient.RequestBodySpec requestBodySpec;
    @SuppressWarnings("rawtypes")
    private WebClient.RequestHeadersSpec requestHeadersSpec;
    private WebClient webClient;

    private WhatsAppCloudAdapter adapter;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() {
        webClient = mock(WebClient.class);
        requestBodyUriSpec = mock(WebClient.RequestBodyUriSpec.class);
        requestBodySpec = mock(WebClient.RequestBodySpec.class);
        requestHeadersSpec = mock(WebClient.RequestHeadersSpec.class); // sin genéricos

        // Cadena de mocks
        when(webClient.post()).thenReturn(requestBodyUriSpec);
        when(requestBodyUriSpec.uri(anyString(), anyString())).thenReturn(requestBodySpec);
        when(requestBodySpec.header(anyString(), anyString())).thenReturn(requestBodySpec);
        when(requestBodySpec.bodyValue(any())).thenReturn(requestHeadersSpec);

        adapter = new WhatsAppCloudAdapter("test-token", "12345", webClient);
    }

    @Test
    void sendOrderReady_sendsCorrectPayload() {
        // Simulamos respuesta exitosa
        when(requestHeadersSpec.exchangeToMono(any())).thenAnswer(inv -> {
            @SuppressWarnings("unchecked")
            Function<ClientResponse, Mono<String>> func = inv.getArgument(0);
            ClientResponse response = ClientResponse
                    .create(HttpStatus.OK)
                    .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                    .body("ok")
                    .build();
            return func.apply(response);
        });

        adapter.sendOrderReady("+57 3001234567", "ORD-1", "PIN-99");

        // Verificar el payload enviado
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(requestBodySpec).bodyValue(captor.capture());

        Map<?, ?> payload = (Map<?, ?>) captor.getValue();
        assertEquals("whatsapp", payload.get("messaging_product"));
        assertEquals("573001234567", payload.get("to")); // sin + ni espacios
    }

    @Test
    void sendOrderReady_throwsExceptionOnErrorStatus() {
        // Simulamos respuesta con error HTTP 400
        when(requestHeadersSpec.exchangeToMono(any())).thenAnswer(inv -> {
            @SuppressWarnings("unchecked")
            Function<ClientResponse, Mono<String>> func = inv.getArgument(0);
            ClientResponse response = ClientResponse
                    .create(HttpStatus.BAD_REQUEST)
                    .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                    .body("error")
                    .build();
            return func.apply(response);
        });

        assertThrows(RuntimeException.class, () ->
                adapter.sendOrderReady("3001234567", "ORD-2", "PIN-22")
        );
    }
}
