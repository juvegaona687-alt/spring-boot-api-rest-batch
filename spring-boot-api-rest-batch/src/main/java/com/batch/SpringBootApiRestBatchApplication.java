package com.batch;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class SpringBootApiRestBatchApplication {

	public static void main(String[] args) {
		SpringApplication.run(SpringBootApiRestBatchApplication.class, args);
	}
	
	/*
	 * SE PONE EN COMENTARIO EL METODO PORQUE EL API REST ES QUIEN
	 * EJECUTARA EL JOB
	 */
	
	/*
	@Bean
	CommandLineRunner run(JobLauncher jobLauncher, Job importJob) {
		return args -> {
			JobParameters params = new JobParametersBuilder()
					.addLong("time", System.currentTimeMillis())
					.toJobParameters();
			jobLauncher.run(importJob, params);
		};
	}
	*/

}




