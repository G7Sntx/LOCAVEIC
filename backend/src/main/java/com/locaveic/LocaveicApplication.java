package com.locaveic;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.scheduling.annotation.EnableScheduling;

/** Ponto de entrada. O agendamento é usado para expirar orçamentos vencidos (RF-07). */
@SpringBootApplication
@EnableScheduling
@ConfigurationPropertiesScan
public class LocaveicApplication {

    public static void main(String[] args) {
        SpringApplication.run(LocaveicApplication.class, args);
    }
}
