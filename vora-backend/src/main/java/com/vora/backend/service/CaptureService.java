package com.vora.backend.service;

import com.vora.backend.ai.strategy.ExtractionStrategy;
import com.vora.backend.ai.strategy.TranscriptionStrategy;
import com.vora.backend.domain.Note;
import com.vora.backend.domain.Task;
import com.vora.backend.repository.NoteRepository;
import com.vora.backend.repository.TaskRepository;
import com.vora.backend.util.TextSanitizer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class CaptureService {
    private static final Logger log = LoggerFactory.getLogger(CaptureService.class);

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
        String cleanText = TextSanitizer.clean(text);
        if (!TextSanitizer.isUsable(cleanText)) {
            log.warn("Skipping empty or unreadable capture");
            return;
        }

        Map<String, List<String>> extracted = extractionStrategy.process(cleanText);
        Set<String> savedNoteKeys = noteRepository.findAll().stream()
            .map(note -> normalizeForMatch(note.getDescription()))
            .collect(Collectors.toSet());
        Set<String> savedTaskKeys = taskRepository.findAll().stream()
            .map(task -> normalizeForMatch(task.getDescription()))
            .collect(Collectors.toSet());

        if (extracted.containsKey("notes")) {
            extracted.get("notes").forEach(n -> {
                String cat = "Uncategorized";
                String desc = n;
                if (n.startsWith("[")) {
                    int end = n.indexOf("]");
                    if (end > 0) {
                        cat = n.substring(1, end);
                        desc = n.substring(end + 1).trim();
                    }
                }
                String cleanDescription = TextSanitizer.clean(desc);
                String key = normalizeForMatch(cleanDescription);
                if (TextSanitizer.isUsable(cleanDescription) && savedNoteKeys.add(key)) {
                    noteRepository.save(new Note(cleanDescription, cat));
                }
            });
        }

        if (extracted.containsKey("tasks")) {
            extracted.get("tasks").forEach(t -> {
                String cleanTask = TextSanitizer.clean(t);
                String key = normalizeForMatch(cleanTask);
                if (TextSanitizer.isUsable(cleanTask) && savedTaskKeys.add(key)) {
                    taskRepository.save(new Task(cleanTask));
                }
            });
        }
    }

    private String normalizeForMatch(String text) {
        return TextSanitizer.clean(text)
            .toLowerCase(Locale.ROOT)
            .replace('\u0623', '\u0627')
            .replace('\u0625', '\u0627')
            .replace('\u0622', '\u0627')
            .replace('\u0649', '\u064a')
            .replace('\u0629', '\u0647')
            .replaceAll("[\\p{M}\\p{P}\\p{S}\\s]+", "");
    }
}
