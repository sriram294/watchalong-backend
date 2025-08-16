package com.example.movietracker;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;

@SpringBootApplication
public class MovieTrackerApplication {
    public static void main(String[] args) {
        SpringApplication.run(MovieTrackerApplication.class, args);
    }
}
