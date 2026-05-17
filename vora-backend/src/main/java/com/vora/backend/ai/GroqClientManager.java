package com.vora.backend.ai;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class GroqClientManager {
    
    private static GroqClientManager instance;
    private final RestTemplate restTemplate;
    private final String apiKey;
    
    public GroqClientManager(@Value("${groq.api.key:}") String apiKey) {
        this.apiKey = apiKey;
        this.restTemplate = new RestTemplate();
        instance = this;
    }
    
    public static GroqClientManager getInstance() {
        return instance;
    }
    
    public RestTemplate getRestTemplate() {
        return restTemplate;
    }
    
    public String getApiKey() {
        return apiKey;
    }
}