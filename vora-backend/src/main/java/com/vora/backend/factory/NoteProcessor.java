package com.vora.backend.factory;

import com.vora.backend.domain.Note;
import java.util.UUID;

public interface NoteProcessor {
    Note process(UUID userId, Object payload);
}
