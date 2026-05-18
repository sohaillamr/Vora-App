package com.vora.backend.ai;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class GroqClientManager {
    
    private static GroqClientManager instance;
    private final RestTemplate restTemplate;
    private final String mindApiKey;
    private final String transcriptionApiKey;
    private final String mindModel;
    private final String transcriptionModel;
    
    public GroqClientManager(@Value("${groq.mind.api-key:${groq.api-key:}}") String mindApiKey,
                             @Value("${groq.transcription.api-key:${groq.api-key:}}") String transcriptionApiKey,
                             @Value("${groq.mind.model:llama-3.1-8b-instant}") String mindModel,
                             @Value("${groq.transcription.model:whisper-large-v3}") String transcriptionModel) {
        this.mindApiKey = mindApiKey;
        this.transcriptionApiKey = transcriptionApiKey;
        this.mindModel = mindModel;
        this.transcriptionModel = transcriptionModel;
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
        return mindApiKey;
    }

    public String getMindApiKey() {
        return mindApiKey;
    }

    public String getTranscriptionApiKey() {
        return transcriptionApiKey;
    }

    public String getMindModel() {
        return mindModel;
    }

    public String getTranscriptionModel() {
        return transcriptionModel;
    }
}
