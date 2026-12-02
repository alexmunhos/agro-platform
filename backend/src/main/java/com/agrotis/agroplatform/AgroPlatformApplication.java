package com.agrotis.agroplatform;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@ConfigurationPropertiesScan
@EnableScheduling
public class AgroPlatformApplication {

	public static void main(String[] args) {
		SpringApplication.run(AgroPlatformApplication.class, args);
	}

}
