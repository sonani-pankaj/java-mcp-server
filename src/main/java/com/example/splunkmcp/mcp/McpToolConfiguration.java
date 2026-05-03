package com.example.splunkmcp.mcp;

import com.example.splunkmcp.service.LocalFileReaderService;
import com.example.splunkmcp.service.LogAnalyzerAgent;
import com.example.splunkmcp.service.SplunkService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

@Configuration
public class McpToolConfiguration {

    @Bean
    public MethodToolCallbackProvider splunkToolCallbackProvider(SplunkTools splunkTools) {
        return MethodToolCallbackProvider.builder()
                .toolObjects(splunkTools)
                .build();
    }

    @Component
    public static class SplunkTools {

        private static final Logger log = LoggerFactory.getLogger(SplunkTools.class);

        private final SplunkService splunkService;
        private final LocalFileReaderService fileReaderService;
        private final LogAnalyzerAgent logAnalyzerAgent;

        public SplunkTools(SplunkService splunkService,
                LocalFileReaderService fileReaderService,
                @org.springframework.context.annotation.Lazy LogAnalyzerAgent logAnalyzerAgent) {
            this.splunkService = splunkService;
            this.fileReaderService = fileReaderService;
            this.logAnalyzerAgent = logAnalyzerAgent;
        }

        @Tool(description = "Fetch logs from Splunk using a query and time range, then analyze them using AI to find the exact error location and root cause.")
        public String analyzeSplunkLogsTool(
                @ToolParam(description = "Splunk search query") String query,
                @ToolParam(description = "Earliest time e.g. -1h") String earliestTime,
                @ToolParam(description = "Latest time e.g. now") String latestTime) {
            log.info("Tool analyzeSplunkLogsTool called with query: {}", query);
            String rawLogs = splunkService.fetchLogs(query, earliestTime, latestTime);
            return logAnalyzerAgent.analyzeLogs(rawLogs);
        }

        @Tool(description = "Read a local log file and analyze it using AI to find the exact error location, stack trace, and root cause.")
        public String analyzeLocalLogFileTool(
                @ToolParam(description = "Absolute path to the local log file") String filePath) {
            log.info("Tool analyzeLocalLogFileTool called for file: {}", filePath);
            String rawLogs = fileReaderService.readLogFile(filePath);
            return logAnalyzerAgent.analyzeLogs(rawLogs);
        }
    }
}