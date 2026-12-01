package com.agrotis.agroplatform;

import org.springframework.boot.SpringApplication;

public class TestAgroPlatformApplication {

	public static void main(String[] args) {
		SpringApplication.from(AgroPlatformApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
