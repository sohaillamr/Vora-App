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
    private static final List<String> TEMPORAL_TERMS = List.of(
        "today", "tomorrow", "tonight", "morning", "afternoon", "evening", "am", "pm",
        "\u0628\u0643\u0631\u0627", "\u0628\u0627\u0643\u0631", "\u0627\u0644\u0646\u0647\u0627\u0631\u062f\u0629",
        "\u0627\u0644\u0646\u0647\u0627\u0631\u062f\u0647", "\u0627\u0644\u064a\u0648\u0645", "\u0627\u0644\u0644\u064a\u0644\u0629",
        "\u0627\u0644\u0644\u064a\u0644\u0647", "\u062f\u0644\u0648\u0642\u062a\u064a", "\u0627\u0644\u0633\u0627\u0639\u0629",
        "\u0635\u0628\u062d", "\u0628\u0627\u0644\u0644\u064a\u0644", "\u0628\u0639\u062f\u064a\u0646", "\u0627\u0644\u0627\u0633\u0628\u0648\u0639"
    );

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

        if (TextSanitizer.isUsable(cleanText)) {
            String category = firstExtractedCategory(extracted);
            String key = normalizeForMatch(cleanText);
            if (savedNoteKeys.add(key)) {
                noteRepository.save(new Note(cleanText, category));
            }
        }

        if (extracted.containsKey("tasks")) {
            extracted.get("tasks").forEach(t -> {
                String cleanTask = preserveTemporalContext(TextSanitizer.clean(t), cleanText);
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

    private String firstExtractedCategory(Map<String, List<String>> extracted) {
        return extracted.getOrDefault("notes", List.of()).stream()
            .filter(note -> note != null && note.startsWith("["))
            .map(note -> {
                int end = note.indexOf("]");
                return end > 0 ? note.substring(1, end).trim() : "";
            })
            .filter(category -> !category.isBlank())
            .findFirst()
            .orElse("Uncategorized");
    }

    private String preserveTemporalContext(String task, String source) {
        if (task.isBlank() || source.isBlank()) {
            return task;
        }

        String lowerSource = source.toLowerCase(Locale.ROOT);
        String lowerTask = task.toLowerCase(Locale.ROOT);
        int taskStart = lowerSource.indexOf(lowerTask);
        if (taskStart <= 0 || !containsTemporalTerm(source)) {
            return task;
        }

        String prefix = source.substring(0, taskStart).trim();
        if (prefix.isBlank() || prefix.length() > 60 || !containsTemporalTerm(prefix)) {
            return task;
        }

        return (prefix + " " + task).trim();
    }

    private boolean containsTemporalTerm(String text) {
        String lower = text.toLowerCase(Locale.ROOT);
        return TEMPORAL_TERMS.stream().anyMatch(lower::contains) || lower.matches(".*\\b\\d{1,2}:\\d{2}\\b.*");
    }
}
