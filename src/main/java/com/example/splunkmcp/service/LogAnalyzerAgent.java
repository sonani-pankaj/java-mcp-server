package com.example.splunkmcp.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class LogAnalyzerAgent {

    private static final Logger log = LoggerFactory.getLogger(LogAnalyzerAgent.class);
    private final ChatClient chatClient;

    private static final String SYSTEM_PROMPT = """
            You are an expert senior software engineer and debugging specialist.
            Your task is to analyze the provided logs and find the exact location and cause of the error.
            
            Instructions:
            1. Identify the primary exception or error message.
            2. Extract the exact file name, class name, and line number where the root cause occurred.
            3. Provide a concise, 1-2 sentence explanation of why the error happened.
            4. Do NOT output any unnecessary text. Format your response cleanly.
            
            Logs to analyze:
            {logs}
            """;

    public LogAnalyzerAgent(ChatClient.Builder chatClientBuilder) {
        // Build the ChatClient with the Ollama model configured in application.yml
        this.chatClient = chatClientBuilder.build();
    }

    public String analyzeLogs(String logs) {
        if (logs == null || logs.trim().isEmpty() || logs.startsWith("Error")) {
            return "Cannot analyze logs: " + logs;
        }

        log.info("Sending logs to Ollama for analysis...");
        try {
            PromptTemplate promptTemplate = new PromptTemplate(SYSTEM_PROMPT);
            String promptText = promptTemplate.render(Map.of("logs", logs));

            return chatClient.prompt()
                    .user(promptText)
                    .call()
                    .content();
        } catch (Exception e) {
            log.error("Error during LLM analysis", e);
            return "AI Analysis failed: " + e.getMessage();
        }
    }
}
