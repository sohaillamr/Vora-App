package com.vora.backend.ai.strategy;

import com.vora.backend.ai.GroqClientManager;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.*;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

@Component
public class TranscriptionStrategy implements ProcessingStrategy<MultipartFile, String> {

    @Override
    public String process(MultipartFile audioFile) {
        GroqClientManager client = GroqClientManager.getInstance();
        
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(client.getApiKey());
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", audioFile.getResource());
        body.add("model", "whisper-large-v3");
        
        HttpEntity<MultiValueMap<String, Object>> entity = new HttpEntity<>(body, headers);
        
        ResponseEntity<String> response = client.getRestTemplate().postForEntity(
            "https://api.groq.com/openai/v1/audio/transcriptions", 
            entity, 
            String.class
        );
        
        return response.getBody(); // Parse JSON for actual transcript in real world
    }
}