package com.sportygroup.f1betting;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Entry point that starts the Spring Boot application. */
@SpringBootApplication
public class F1BettingPlatformApplication {

	/**
	 * Launches the application and its embedded web server.
	 *
	 * @param args command-line arguments passed to Spring Boot
	 */
	public static void main(String[] args) {
		SpringApplication.run(F1BettingPlatformApplication.class, args);
	}

}
