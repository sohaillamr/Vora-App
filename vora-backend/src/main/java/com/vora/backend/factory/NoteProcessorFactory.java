package com.vora.backend.factory;

import org.springframework.stereotype.Component;

@Component
public class NoteProcessorFactory {
    
    private final TextNoteProcessor textNoteProcessor;
    private final VoiceNoteProcessor voiceNoteProcessor;

    public NoteProcessorFactory(TextNoteProcessor textNoteProcessor, VoiceNoteProcessor voiceNoteProcessor) {
        this.textNoteProcessor = textNoteProcessor;
        this.voiceNoteProcessor = voiceNoteProcessor;
    }

    public NoteProcessor getProcessor(String type) {
        if ("TEXT".equalsIgnoreCase(type)) {
            return textNoteProcessor;
        } else if ("VOICE".equalsIgnoreCase(type)) {
            return voiceNoteProcessor;
        }
        throw new IllegalArgumentException("Unknown note processor type: " + type);
    }
}
