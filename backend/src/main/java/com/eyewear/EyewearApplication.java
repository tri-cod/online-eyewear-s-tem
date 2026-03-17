package com.eyewear;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.TimeZone;

@SpringBootApplication
public class EyewearApplication {
    public static void main(String[] args) {
        // Keep JVM timezone compatible with PostgreSQL tz database on all OSes.
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        SpringApplication.run(EyewearApplication.class, args);
    }
}
