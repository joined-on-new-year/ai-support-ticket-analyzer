package com.ticketanalyzer;

import com.ticketanalyzer.config.LLMProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(LLMProperties.class)
public class TicketAnalyzerApplication {

    public static void main(String[] args) {
        SpringApplication.run(TicketAnalyzerApplication.class, args);
    }
}
