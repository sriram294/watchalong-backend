package com.example.movietracker;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@SpringBootApplication
public class MovieTrackerApplication {
    private static final Logger logger = LoggerFactory.getLogger(MovieTrackerApplication.class);
    public static void main(String[] args) {
        logger.info("Starting MovieTrackerApplication");
        SpringApplication.run(MovieTrackerApplication.class, args);
    }
}
