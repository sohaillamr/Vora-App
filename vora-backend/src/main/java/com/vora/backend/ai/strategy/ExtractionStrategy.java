package com.vora.backend.ai.strategy;

import com.vora.backend.ai.GroqClientManager;
import org.springframework.stereotype.Component;
import org.springframework.http.*;
import java.util.Map;
import java.util.List;
import java.util.HashMap;

@Component
public class ExtractionStrategy implements ProcessingStrategy<String, Map<String, List<String>>> {

    @Override
    public Map<String, List<String>> process(String text) {
        GroqClientManager client = GroqClientManager.getInstance();
        
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(client.getApiKey());
        headers.setContentType(MediaType.APPLICATION_JSON);
        
        String prompt = "Extract actionable tasks and core notes from the following text:\\n" + text;
        
        Map<String, Object> body = new HashMap<>();
        body.put("model", "llama3-8b-8192");
        body.put("messages", List.of(
            Map.put("role", "system", "content", "You are an AI that extracts data."),
            Map.put("role", "user", "content", prompt)
        ));
        
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
        
        ResponseEntity<String> response = client.getRestTemplate().postForEntity(
            "https://api.groq.com/openai/v1/chat/completions", 
            entity, 
            String.class
        );
        
        // Return dummy parsed data for now, actual implementation would parse response string
        Map<String, List<String>> result = new HashMap<>();
        result.put("tasks", List.of("Sample task extracted"));
        result.put("notes", List.of("Sample note extracted"));
        return result;
    }
}