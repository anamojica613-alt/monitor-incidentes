package com.anagabriel.monitorincidentes;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync // para que AvisoDiscord envíe el aviso sin que la petición lo espere
public class MonitorincidentesApplication {

	public static void main(String[] args) {
		SpringApplication.run(MonitorincidentesApplication.class, args);
	}

}
