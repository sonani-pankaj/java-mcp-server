package com.example.splunkmcp.service;

import org.apache.commons.io.FileUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.charset.StandardCharsets;

@Service
public class LocalFileReaderService {

    private static final Logger log = LoggerFactory.getLogger(LocalFileReaderService.class);

    public String readLogFile(String filePath) {
        log.info("Reading local log file at path: {}", filePath);
        try {
            File file = new File(filePath);
            if (!file.exists()) {
                return "Error: File not found at path: " + filePath;
            }
            
            // Read up to last few MBs if it's too large, but for now we read the whole file
            // as this is a basic implementation. We could use a tailing approach for large files.
            String content = FileUtils.readFileToString(file, StandardCharsets.UTF_8);
            
            // Truncate if too large to prevent overwhelming the LLM prompt context window
            int maxLength = 100_000; // rough limit for context window
            if (content.length() > maxLength) {
                log.warn("File too large, truncating to last {} characters", maxLength);
                return content.substring(content.length() - maxLength);
            }
            
            return content;
        } catch (Exception e) {
            log.error("Failed to read log file", e);
            return "Error reading log file: " + e.getMessage();
        }
    }
}
