package com.krito.callofsilence.undead;

import java.util.Objects;

public record WhisperLine(String clue, String entity, String condition, String text) {
    public WhisperLine {
        clue = Objects.requireNonNull(clue, "clue");
        entity = Objects.requireNonNull(entity, "entity");
        condition = Objects.requireNonNull(condition, "condition");
        text = Objects.requireNonNull(text, "text");
    }
}
