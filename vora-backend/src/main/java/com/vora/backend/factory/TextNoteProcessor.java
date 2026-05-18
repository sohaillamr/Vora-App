package com.vora.backend.factory;

import com.vora.backend.domain.Note;
import com.vora.backend.ai.strategy.ExtractionStrategy;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Component
public class TextNoteProcessor implements NoteProcessor {
    
    private final ExtractionStrategy extractionStrategy;

    public TextNoteProcessor(ExtractionStrategy extractionStrategy) {
        this.extractionStrategy = extractionStrategy;
    }

    @Override
    public Note process(UUID userId, Object payload) {
        String text = String.valueOf(payload);
        Map<String, List<String>> extracted = extractionStrategy.process(text);
        String note = extracted.getOrDefault("notes", List.of()).stream().findFirst().orElse(text);
        String category = "Uncategorized";

        if (note.startsWith("[")) {
            int end = note.indexOf("]");
            if (end > 0) {
                category = note.substring(1, end);
                note = note.substring(end + 1).trim();
            }
        }

        return new Note(note, category);
    }
}
