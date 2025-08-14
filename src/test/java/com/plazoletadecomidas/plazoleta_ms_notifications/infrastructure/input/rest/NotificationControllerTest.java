package com.plazoletadecomidas.plazoleta_ms_notifications.infrastructure.input.rest;

import com.plazoletadecomidas.plazoleta_ms_notifications.application.handler.NotificationHandler;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.beans.factory.annotation.Autowired;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(NotificationController.class)
class NotificationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private NotificationHandler handler;

    @Test
    void testOrderReadyEndpoint() throws Exception {
        String json = """
            {
              "phone": "+573001112233",
              "orderId": "123e4567-e89b-12d3-a456-426614174000",
              "reference": "4321"
            }
        """;

        mockMvc.perform(post("/notifications/order-ready")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isAccepted());

        Mockito.verify(handler).orderReady("+573001112233",
                "123e4567-e89b-12d3-a456-426614174000",
                "4321");
    }
}
