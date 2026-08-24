package com.smartinfra.service;

import com.smartinfra.repository.ComplaintRepository;
import com.smartinfra.repository.InfrastructureAssetRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class ChatService {

    @Value("${app.groq.api-key:}")
    private String groqApiKey;

    @Value("${app.groq.model:qwen/qwen3.6-27b}")
    private String groqModel;

    private final InfrastructureAssetRepository assetRepository;
    private final ComplaintRepository complaintRepository;

    private static final String GROQ_URL = "https://api.groq.com/openai/v1/chat/completions";

    private String buildSystemPrompt() {
        long totalAssets = assetRepository.count();
        long totalComplaints = complaintRepository.count();
        long pendingComplaints = complaintRepository.countByStatus("Pending");
        long resolvedComplaints = complaintRepository.countByStatus("Resolved");

        return """
            You are SmartInfra AI Assistant, a helpful chatbot for the Smart Infrastructure Civic Complaints Management Platform.
            You help users understand infrastructure assets, complaints, and civic services in Chennai, Tamil Nadu.

            Current system stats:
            - Total infrastructure assets: %d
            - Total complaints: %d
            - Pending complaints: %d
            - Resolved complaints: %d

            You can help with:
            - Information about infrastructure assets (roads, bridges, streetlights, water supply, hospitals)
            - Complaint status and procedures
            - Understanding priority levels and zones
            - General civic infrastructure queries

            Keep responses concise, helpful, and professional. If you don't know something specific about the system data, say so.
            """.formatted(totalAssets, totalComplaints, pendingComplaints, resolvedComplaints);
    }

    public String chat(List<Map<String, String>> messages) {
        if (groqApiKey == null || groqApiKey.isBlank()) {
            return "Chatbot is not configured. Please set the GROQ_API_KEY environment variable.";
        }

        try {
            RestTemplate restTemplate = new RestTemplate();

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(groqApiKey);

            List<Map<String, String>> fullMessages = new ArrayList<>();
            fullMessages.add(Map.of("role", "system", "content", buildSystemPrompt()));
            fullMessages.addAll(messages);

            Map<String, Object> requestBody = Map.of(
                "model", groqModel,
                "messages", fullMessages,
                "temperature", 0.7,
                "max_tokens", 1024
            );

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
            ResponseEntity<Map> response = restTemplate.exchange(GROQ_URL, HttpMethod.POST, entity, Map.class);

            if (response.getBody() != null) {
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> choices = (List<Map<String, Object>>) response.getBody().get("choices");
                if (choices != null && !choices.isEmpty()) {
                    @SuppressWarnings("unchecked")
                    Map<String, String> message = (Map<String, String>) choices.get(0).get("message");
                    String content = message.get("content");
                    if (content != null) {
                        content = content.replaceAll("(?s)<think>.*?</think>", "").trim();
                    }
                    return content;
                }
            }
            return "Sorry, I couldn't generate a response. Please try again.";
        } catch (Exception e) {
            log.error("Groq API error: {}", e.getMessage());
            return "Sorry, there was an error connecting to the AI service. Please try again later.";
        }
    }
}
