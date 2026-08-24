package com.example.vaultz;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class VaultzApplication {

	public static void main(String[] args) 
	{
		SpringApplication.run(VaultzApplication.class, args);
		System.out.println("Valutz is working");
	}
}
