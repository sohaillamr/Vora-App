package com.vora.backend.factory;

import com.vora.backend.domain.Note;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class VoiceNoteProcessor implements NoteProcessor {

    private final TextNoteProcessor textNoteProcessor;

    public VoiceNoteProcessor(TextNoteProcessor textNoteProcessor) {
        this.textNoteProcessor = textNoteProcessor;
    }

    @Override
    public Note process(UUID userId, Object payload) {
        String transcription = String.valueOf(payload);
        return textNoteProcessor.process(userId, transcription);
    }
}
