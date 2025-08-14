package com.plazoletadecomidas.plazoleta_ms_notifications;

import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class PlazoletaMsNotificationsApplication {

	public static void main(String[] args) {
		Dotenv dotenv = Dotenv.configure().ignoreIfMissing().load();

		System.setProperty("whatsapp.token", dotenv.get("WHATSAPP_TOKEN"));
		System.setProperty("whatsapp.phoneNumberId", dotenv.get("WHATSAPP_PHONE_ID"));
		SpringApplication.run(PlazoletaMsNotificationsApplication.class, args);
	}

}
