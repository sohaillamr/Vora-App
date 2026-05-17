package com.vora.backend.factory;

import com.vora.backend.domain.Note;
import com.vora.backend.ai.strategy.ExtractionStrategy;
import com.vora.backend.builder.ThoughtBuilder;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class TextNoteProcessor implements NoteProcessor {
    
    private final ExtractionStrategy extractionStrategy;
    private final ThoughtBuilder thoughtBuilder;

    public TextNoteProcessor(ExtractionStrategy extractionStrategy, ThoughtBuilder thoughtBuilder) {
        this.extractionStrategy = extractionStrategy;
        this.thoughtBuilder = thoughtBuilder;
    }

    @Override
    public Note process(UUID userId, Object payload) {
        // TODO: Utilize AI Strategies and Builder to parse text into Note
        String text = String.valueOf(payload);
        
        // Placeholder return
        return new Note(); 
    }
}
