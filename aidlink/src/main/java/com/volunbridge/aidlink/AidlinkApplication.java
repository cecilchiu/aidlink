package com.volunbridge.aidlink;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class AidlinkApplication {

	public static void main(String[] args) {
		SpringApplication.run(AidlinkApplication.class, args);
	}

}
