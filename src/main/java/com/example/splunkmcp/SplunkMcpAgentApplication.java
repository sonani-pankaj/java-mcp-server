package com.example.splunkmcp;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.lang.reflect.Field;

@SpringBootApplication
public class SplunkMcpAgentApplication {

    public static void main(String[] args) {
        SpringApplication.run(SplunkMcpAgentApplication.class, args);
    }
}
