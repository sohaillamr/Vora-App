package com.vora.backend.ai.strategy;

import com.vora.backend.ai.GroqClientManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.*;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.core.io.ByteArrayResource;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;
import java.io.IOException;

@Component
public class TranscriptionStrategy implements ProcessingStrategy<MultipartFile, String> {
    private static final Logger log = LoggerFactory.getLogger(TranscriptionStrategy.class);

    @Override
    public String process(MultipartFile audioFile) {
        GroqClientManager client = GroqClientManager.getInstance();
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(client.getTranscriptionApiKey());
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        try {
            ByteArrayResource fileResource = new ByteArrayResource(audioFile.getBytes()) {
                @Override
                public String getFilename() {
                    return audioFile.getOriginalFilename() != null ? audioFile.getOriginalFilename() : "audio.webm";
                }
            };
            body.add("file", fileResource);
        } catch (IOException e) {
            log.warn("Could not read uploaded audio", e);
            return "Task failed: " + e.getMessage();
        }
        
        body.add("model", client.getTranscriptionModel());
        body.add("language", "ar");
        body.add("prompt", "Transcribe the audio exactly. Keep Egyptian Arabic dialect as spoken. Do not translate. Keep English words if the speaker uses them.");

        HttpEntity<MultiValueMap<String, Object>> entity = new HttpEntity<>(body, headers);
        
        try {
            ResponseEntity<String> response = client.getRestTemplate().postForEntity(
                "https://api.groq.com/openai/v1/audio/transcriptions",
                entity,
                String.class
            );
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(response.getBody());
            return root.path("text").asText();
        } catch (Exception e) {
            log.warn("Audio transcription failed", e);
            return "TASK: Error transcribing audio - " + e.getMessage();
        }
    }
}
