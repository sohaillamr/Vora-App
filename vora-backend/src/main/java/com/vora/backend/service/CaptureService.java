package com.vora.backend.service;

import com.vora.backend.ai.strategy.ExtractionStrategy;
import com.vora.backend.ai.strategy.TranscriptionStrategy;
import com.vora.backend.domain.Note;
import com.vora.backend.domain.Task;
import com.vora.backend.repository.NoteRepository;
import com.vora.backend.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;
import java.util.Map;

@Service
public class CaptureService {

    private final TranscriptionStrategy transcriptionStrategy;
    private final ExtractionStrategy extractionStrategy;
    private final NoteRepository noteRepository;
    private final TaskRepository taskRepository;

    public CaptureService(TranscriptionStrategy transcriptionStrategy,
                          ExtractionStrategy extractionStrategy,
                          NoteRepository noteRepository,
                          TaskRepository taskRepository) {
        this.transcriptionStrategy = transcriptionStrategy;
        this.extractionStrategy = extractionStrategy;
        this.noteRepository = noteRepository;
        this.taskRepository = taskRepository;
    }

    public void processAudio(MultipartFile audio) {
        String transcript = transcriptionStrategy.process(audio);
        extractAndSave(transcript);
    }

    public void processText(String text) {
        extractAndSave(text);
    }
    
    private void extractAndSave(String text) {
        Map<String, List<String>> extracted = extractionStrategy.process(text);
        
        if (extracted.containsKey("notes")) {
            extracted.get("notes").forEach(n -> noteRepository.save(new Note(n)));
        }
        
        if (extracted.containsKey("tasks")) {
            extracted.get("tasks").forEach(t -> taskRepository.save(new Task(t)));
        }
    }
}