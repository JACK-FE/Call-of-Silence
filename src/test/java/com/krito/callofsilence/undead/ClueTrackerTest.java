package com.krito.callofsilence.undead;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.EnumSet;
import org.junit.jupiter.api.Test;

class ClueTrackerTest {
    @Test
    void add_clue_only_once() {
        UndeadProgress progress = new UndeadProgress();
        ClueTracker tracker = new ClueTracker();

        assertTrue(tracker.tryUnlock(progress, UndeadClue.ZOMBIE));
        assertFalse(tracker.tryUnlock(progress, UndeadClue.ZOMBIE));
        assertEquals(1, progress.clueCount());
    }

    @Test
    void ritual_unlocks_at_four_clues() {
        UndeadProgress progress = new UndeadProgress();
        ClueTracker tracker = new ClueTracker();

        tracker.tryUnlock(progress, UndeadClue.ZOMBIE);
        tracker.tryUnlock(progress, UndeadClue.SKELETON);
        tracker.tryUnlock(progress, UndeadClue.WITHER_SKELETON);
        tracker.tryUnlock(progress, UndeadClue.ZOMBIE_VILLAGER);

        assertTrue(progress.ritualUnlocked());
    }

    @Test
    void notebook_shows_full_hint_after_four_clues() {
        UndeadProgress progress = new UndeadProgress();
        progress.mutableClues().addAll(EnumSet.allOf(UndeadClue.class));
        progress.setRitualUnlocked(true);
        String page = NotebookService.renderUndeadHint(progress);
        assertTrue(page.contains("亡灵在呼唤自己的名字"));
    }

    @Test
    void notebook_shows_progress_before_unlock() {
        UndeadProgress progress = new UndeadProgress();
        progress.mutableClues().add(UndeadClue.ZOMBIE);

        String page = NotebookService.renderUndeadHint(progress);

        assertTrue(page.contains("1/4"));
    }

    @Test
    void notebook_parses_clues_count_and_final_hint_from_json() {
        UndeadProgress progress = new UndeadProgress();
        progress.mutableClues().add(UndeadClue.ZOMBIE);
        progress.mutableClues().add(UndeadClue.SKELETON);

        String progressPage = NotebookService.renderUndeadHint(progress);
        assertTrue(progressPage.contains("2/4"));

        progress.setRitualUnlocked(true);
        String finalPage = NotebookService.renderUndeadHint(progress);
        assertEquals("四道亡灵线索已交汇，亡灵在呼唤自己的名字。", finalPage);
    }
}
