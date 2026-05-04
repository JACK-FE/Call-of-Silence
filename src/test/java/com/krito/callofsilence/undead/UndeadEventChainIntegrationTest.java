package com.krito.callofsilence.undead;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.EnumSet;
import org.junit.jupiter.api.Test;

class UndeadEventChainIntegrationTest {
    @Test
    void whisper_chain_requires_amulet_before_triggering_engine() {
        WhisperEngine engine = new WhisperEngine(60);

        assertFalse(tryWhisperTick(false, engine, 0));
        assertTrue(tryWhisperTick(true, engine, 0));
        assertFalse(tryWhisperTick(true, engine, 30));
        assertTrue(tryWhisperTick(true, engine, 60));
    }

    @Test
    void clue_progression_stays_consistent_before_and_after_persistence_roundtrip() {
        UndeadProgress progress = new UndeadProgress();
        ClueTracker tracker = new ClueTracker();
        tracker.tryUnlock(progress, UndeadClue.ZOMBIE);
        tracker.tryUnlock(progress, UndeadClue.SKELETON);
        tracker.tryUnlock(progress, UndeadClue.WITHER_SKELETON);
        assertFalse(progress.ritualUnlocked());
        assertTrue(NotebookService.renderUndeadHint(progress).contains("3/4"));

        tracker.tryUnlock(progress, UndeadClue.ZOMBIE_VILLAGER);
        assertTrue(progress.ritualUnlocked());
        String beforePersistHint = NotebookService.renderUndeadHint(progress);

        UndeadProgress restored = roundTripBySnapshot(progress);

        assertEquals(progress.clueCount(), restored.clueCount());
        assertEquals(progress.mutableClues(), restored.mutableClues());
        assertEquals(progress.ritualUnlocked(), restored.ritualUnlocked());
        assertEquals(progress.reconciled(), restored.reconciled());
        assertEquals(beforePersistHint, NotebookService.renderUndeadHint(restored));
    }

    @Test
    void ritual_prechecks_reject_unlocked_candle_and_soul_sand_failures() {
        assertFalse(UndeadRitualService.canCompleteRitual(false, true, true));
        assertFalse(UndeadRitualService.canCompleteRitual(true, true, false));
        assertFalse(UndeadRitualService.canCompleteRitual(true, false, true));

        UndeadProgress progress = new UndeadProgress();
        PeaceZoneSavedData savedData = new PeaceZoneSavedData();
        UndeadRitualService ritualService = new UndeadRitualService(() -> 16);

        boolean completed = ritualService.completeRitual(progress, savedData, "minecraft:overworld", 0, 64, 0);

        assertFalse(completed);
        assertFalse(progress.reconciled());
        assertTrue(savedData.zones().isEmpty());
    }

    @Test
    void peace_zone_result_is_enforced_by_target_intercept_rule() {
        UndeadProgress progress = new UndeadProgress();
        progress.setRitualUnlocked(true);
        PeaceZoneSavedData savedData = new PeaceZoneSavedData();
        UndeadRitualService ritualService = new UndeadRitualService(() -> 16);

        assertTrue(ritualService.completeRitual(progress, savedData, "minecraft:overworld", 10, 64, 10));

        boolean inPeaceZone = savedData.isPeaceful("minecraft:overworld", 20, 80, 20);
        boolean outsidePeaceZone = savedData.isPeaceful("minecraft:overworld", 50, 64, 50);

        assertTrue(inPeaceZone);
        assertFalse(outsidePeaceZone);
        assertTrue(UndeadRules.shouldInterceptTarget(true, inPeaceZone, true, false));
        assertTrue(UndeadRules.shouldInterceptTarget(true, inPeaceZone, false, true));
        assertFalse(UndeadRules.shouldInterceptTarget(true, outsidePeaceZone, true, false));
        assertFalse(UndeadRules.shouldInterceptTarget(false, inPeaceZone, true, false));
    }

    private static boolean tryWhisperTick(boolean hasAmuletEquipped, WhisperEngine engine, long gameTime) {
        if (!UndeadRules.canHearWhisper(hasAmuletEquipped)) {
            return false;
        }
        return engine.tryTrigger(gameTime);
    }

    private static UndeadProgress roundTripBySnapshot(UndeadProgress source) {
        ProgressSnapshot snapshot = ProgressSnapshot.from(source);
        return snapshot.restore();
    }

    private record ProgressSnapshot(EnumSet<UndeadClue> clues, boolean ritualUnlocked, boolean reconciled) {
        private static ProgressSnapshot from(UndeadProgress source) {
            return new ProgressSnapshot(
                    EnumSet.copyOf(source.mutableClues()), source.ritualUnlocked(), source.reconciled());
        }

        private UndeadProgress restore() {
            UndeadProgress restored = new UndeadProgress();
            restored.mutableClues().addAll(clues);
            restored.setRitualUnlocked(ritualUnlocked);
            restored.setReconciled(reconciled);
            return restored;
        }
    }
}
