package com.allocate.taskdispatcher;

import java.util.TimeZone;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class TaskdispatcherApplication {

	public static void main(String[] args) {
		System.out.println("Default JVM TimeZone: " + TimeZone.getDefault().getID());
		TimeZone.setDefault(TimeZone.getTimeZone("Asia/Kolkata"));
		SpringApplication.run(TaskdispatcherApplication.class, args);
		
	}

}
