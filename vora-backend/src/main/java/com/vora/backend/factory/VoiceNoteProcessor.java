package com.vora.backend.factory;

import com.vora.backend.domain.Note;
import com.vora.backend.ai.GroqClientManager;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class VoiceNoteProcessor implements NoteProcessor {

    private final GroqClientManager groqClientManager;
    private final TextNoteProcessor textNoteProcessor;

    public VoiceNoteProcessor(GroqClientManager groqClientManager, TextNoteProcessor textNoteProcessor) {
        this.groqClientManager = groqClientManager;
        this.textNoteProcessor = textNoteProcessor;
    }

    @Override
    public Note process(UUID userId, Object payload) {
        // TODO: Utilize GroqClientManager to get transcription from payload
        String transcription = String.valueOf(payload); // Placeholder
        
        // Call TextNoteProcessor with the transcribed text
        return textNoteProcessor.process(userId, transcription);
    }
}
