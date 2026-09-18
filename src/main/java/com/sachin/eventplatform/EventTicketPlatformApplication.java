package com.sachin.eventplatform;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
@SpringBootApplication
public class EventTicketPlatformApplication {

	public static void main(String[] args) {
		SpringApplication.run(EventTicketPlatformApplication.class, args);
	}

}
