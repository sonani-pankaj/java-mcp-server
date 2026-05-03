package com.example.splunkmcp.service;

import com.example.splunkmcp.config.SplunkProperties;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class SplunkService {

    private static final Logger log = LoggerFactory.getLogger(SplunkService.class);
    private final RestClient restClient;
    private final SplunkProperties properties;

    public SplunkService(SplunkProperties properties) {
        this.properties = properties;
        this.restClient = RestClient.builder()
                .baseUrl(properties.getUrl())
                .defaultHeader("Authorization", "Bearer " + properties.getToken())
                .build();
    }

    public String fetchLogs(String query, String earliestTime, String latestTime) {
        log.info("Fetching logs from Splunk. Query: {}", query);

        try {
            // This is a basic implementation of the Splunk REST API for search/jobs/export
            // For a real production app, you might use the Splunk Java SDK or handle the
            // async job creation.
            String response = restClient.post()
                    .uri("/services/search/jobs/export")
                    .body("search=search index=" + properties.getIndex() + " " + query +
                            "&earliest_time=" + earliestTime +
                            "&latest_time=" + latestTime +
                            "&output_mode=json")
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .retrieve()
                    .body(String.class);

            return response;
        } catch (Exception e) {
            log.error("Failed to fetch logs from Splunk", e);
            return "Error fetching logs from Splunk: " + e.getMessage() +
                    "\n\n(Note: If you haven't configured a real Splunk instance, this is expected.)";
        }
    }
}
