package com.Saihitesh.ResumeAnalyzer;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class ResumeAnalyzerApplication {

	public static void main(String[] args) {
		SpringApplication.run(ResumeAnalyzerApplication.class, args);
	}
	@Bean
	public CommandLineRunner runner(){
		return args -> {
			System.out.println("All the beans have instantiated successfully");
		};
	}

}
