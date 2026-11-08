package com.dentalfinder.dentist_finder;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;


@SpringBootApplication
@EnableScheduling
public class DentistFinderApplication {

	public static void main(String[] args) {
		SpringApplication.run(DentistFinderApplication.class, args);
	}

}
