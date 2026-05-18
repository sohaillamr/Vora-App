package com.vora.backend.controller;

import com.vora.backend.service.CaptureService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.Map;

@RestController
@CrossOrigin(origins="*")
@RequestMapping("/api/v1/capture")
public class CaptureController {

    private final CaptureService captureService;

    public CaptureController(CaptureService captureService) {
        this.captureService = captureService;
    }

    @PostMapping("/voice")
    public ResponseEntity<String> captureAudio(@RequestParam("audio") MultipartFile file, @RequestParam(value="userId", required=false) String userId) {
        captureService.processAudio(file);
        return ResponseEntity.ok("Audio processed successfully");
    }

    @PostMapping("/text")
    public ResponseEntity<String> captureText(@RequestBody Map<String, String> payload) {
        captureService.processText(payload.get("text"));
        return ResponseEntity.ok("Text processed successfully");
    }
}