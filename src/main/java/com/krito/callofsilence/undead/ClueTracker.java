package com.krito.callofsilence.undead;

public final class ClueTracker {
    public boolean tryUnlock(UndeadProgress progress, UndeadClue clue) {
        boolean added = progress.mutableClues().add(clue);
        if (progress.clueCount() >= 4) {
            progress.setRitualUnlocked(true);
        }
        return added;
    }
}
