package com.batch.controller;

import java.io.File;
import java.util.Date;

import javax.sql.DataSource;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.item.database.JdbcCursorItemReader;
import org.springframework.batch.item.json.JsonFileItemWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.batch.export.json.PersonExportToJsonConfig;
import com.batch.modelo.Person;

@RestController
@RequestMapping("/jobs")
public class JobLauncherController {

	@Autowired
	private JobLauncher jobLauncher;
	
	@Autowired
	private JobRepository jobRepository;
	
	@Autowired
	private PlatformTransactionManager transactionManager;
	
	@Autowired
	private DataSource dataSource;
	
	@Autowired
	private PersonExportToJsonConfig jobConfig;
	
	@Autowired
	private Job importJob;

	
	//ENDPOINT, METHOD POST: http://localhost:7575/jobs/export-persons
	
	@PostMapping("/export-persons")
	public String laucherExportJson(
	@RequestParam(defaultValue = "persons_export.json") String fileName) {
		try {
			File exportDir = new File("exports");
			if(!exportDir.exists()) {
				exportDir.mkdirs();
			}
			
			String filePath = "exports/" + fileName;
			
			JdbcCursorItemReader<Person> reader = jobConfig.personDbReader(dataSource);
			JsonFileItemWriter<Person> writer = jobConfig.personJsonWriter(filePath);
			Step step = 
			jobConfig.exportPersonToJsonStep(jobRepository, transactionManager, reader, writer);
			Job job = jobConfig.exportPersonToJsonJob(jobRepository, step);
			
			JobParameters parameters = new JobParametersBuilder()
					.addLong("timestamp",System.currentTimeMillis())
					.addString("outputFile", filePath)
					.toJobParameters();
			
			jobLauncher.run(job, parameters);
			
			return "✅ JOB LANZADO CORRECTAMENTE, ARCHIVO:" + fileName;
		} catch (Exception e) {
			return "❌ ERROR AL EJECUTAR EL JOB:" + e.getMessage();
		}
	}
	
	@GetMapping("/download-json")
	public ResponseEntity<FileSystemResource> downloadJson(
	@RequestParam(defaultValue = "person_export.json") String fileName){
		File file = new File("exports/" + fileName);
		if(!file.exists()) {
			return ResponseEntity.notFound().build();
		}
		
		FileSystemResource resource = new FileSystemResource(file);
		
		return ResponseEntity
				.ok()
				.header("Content-Disposition", "attachment; fileName=" + file.getName())
				.contentLength(file.length())
				.body(resource);
	}
	
	//ENDPOINT, METHOD: GET       http://localhost:7575/jobs/import-csv
	@PostMapping("/import-csv")
	public String importCsvJob() {
		try {
			JobParameters parameters = new JobParametersBuilder()
					.addLong("timestamp", new Date().getTime())
					.toJobParameters();
			
			JobExecution execution = jobLauncher.run(importJob, parameters);
			
			return "JOB EJECUTADO CON ESTADO:" + execution.getStatus();
		} catch (Exception e) {
			e.printStackTrace();
			return "❌ ERROR AL EJECUTAR EL JOB:" + e.getMessage();
		}
	}
	
}


