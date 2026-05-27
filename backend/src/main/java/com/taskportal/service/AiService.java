package com.taskportal.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.taskportal.dto.Dto;
import com.taskportal.entity.Task;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class AiService {

    @Value("${ai.gemini.api-key}")
    private String geminiApiKey;

    @Value("${ai.gemini.base-url}")
    private String geminiBaseUrl;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public Dto.AiGenerateResponse generateTaskDetails(String taskTitle) {
        try {
            String prompt = buildPrompt(taskTitle);
            String url = geminiBaseUrl + "?key=" + geminiApiKey;

            Map<String, Object> requestBody = Map.of(
                "contents", new Object[]{
                    Map.of("parts", new Object[]{Map.of("text", prompt)})
                }
            );

            RestTemplate restTemplate = new RestTemplate();
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);

            if (response.getStatusCode() == HttpStatus.OK) {
                return parseGeminiResponse(response.getBody());
            }
        } catch (Exception e) {
            log.warn("AI service unavailable, using fallback: {}", e.getMessage());
        }
        // Graceful fallback
        return getFallbackResponse(taskTitle);
    }

    private String buildPrompt(String title) {
        return """
            You are a task management assistant. Given this task title, generate details in JSON format only.
            No markdown, no backticks, just raw JSON.
            
            Task title: "%s"
            
            Return exactly this JSON structure:
            {
              "description": "A clear 2-3 sentence description of what this task involves",
              "priority": "HIGH or MEDIUM or LOW or URGENT",
              "estimatedHours": 2.5
            }
            """.formatted(title);
    }

    private Dto.AiGenerateResponse parseGeminiResponse(String responseBody) throws Exception {
        JsonNode root = objectMapper.readTree(responseBody);
        String text = root.path("candidates").get(0)
                .path("content").path("parts").get(0)
                .path("text").asText();

        // Clean up response
        text = text.trim();
        if (text.startsWith("```")) {
            text = text.replaceAll("```json", "").replaceAll("```", "").trim();
        }

        JsonNode parsed = objectMapper.readTree(text);
        String priorityStr = parsed.path("priority").asText("MEDIUM").toUpperCase();
        Task.Priority priority;
        try {
            priority = Task.Priority.valueOf(priorityStr);
        } catch (IllegalArgumentException e) {
            priority = Task.Priority.MEDIUM;
        }

        return Dto.AiGenerateResponse.builder()
                .description(parsed.path("description").asText())
                .priority(priority)
                .estimatedHours(parsed.path("estimatedHours").asDouble(2.0))
                .aiPowered(true)
                .build();
    }

    private Dto.AiGenerateResponse getFallbackResponse(String title) {
        // Rule-based fallback when AI is unavailable
        String lower = title.toLowerCase();
        Task.Priority priority = Task.Priority.MEDIUM;
        double hours = 2.0;

        if (lower.contains("urgent") || lower.contains("critical") || lower.contains("asap")) {
            priority = Task.Priority.URGENT;
            hours = 1.0;
        } else if (lower.contains("presentation") || lower.contains("deploy") || lower.contains("release")) {
            priority = Task.Priority.HIGH;
            hours = 4.0;
        } else if (lower.contains("review") || lower.contains("meeting") || lower.contains("call")) {
            priority = Task.Priority.MEDIUM;
            hours = 1.0;
        } else if (lower.contains("research") || lower.contains("document") || lower.contains("report")) {
            priority = Task.Priority.LOW;
            hours = 3.0;
        }

        return Dto.AiGenerateResponse.builder()
                .description("This task involves: " + title + ". Please review requirements, plan your approach, execute the work, and validate the outcome.")
                .priority(priority)
                .estimatedHours(hours)
                .aiPowered(false)
                .build();
    }
}
