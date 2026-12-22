package com.dkb.interview_loop_app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class InterviewLoopAppApplication {

	public static void main(String[] args) {
		SpringApplication.run(InterviewLoopAppApplication.class, args);
	}

}
