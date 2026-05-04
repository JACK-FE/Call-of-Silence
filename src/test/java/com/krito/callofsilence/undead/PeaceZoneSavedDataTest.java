package com.krito.callofsilence.undead;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class PeaceZoneSavedDataTest {
    @Test
    void point_inside_radius_is_peaceful() {
        PeaceZone zone = new PeaceZone("minecraft:overworld", 0, 64, 0, 48);
        assertTrue(zone.contains("minecraft:overworld", 10, 120, 10));
        assertFalse(zone.contains("minecraft:overworld", 80, -20, 80));
    }

    @Test
    void added_zone_can_be_queried() {
        PeaceZoneSavedData savedData = new PeaceZoneSavedData();
        savedData.addZone(new PeaceZone("minecraft:overworld", 100, 70, 100, 16));

        assertTrue(savedData.isPeaceful("minecraft:overworld", 108, 70, 108));
        assertFalse(savedData.isPeaceful("minecraft:overworld", 140, 70, 140));
    }

    @Test
    void boundary_equal_to_radius_is_peaceful() {
        PeaceZone zone = new PeaceZone("minecraft:overworld", 0, 64, 0, 48);
        assertTrue(zone.contains("minecraft:overworld", 48, 500, 0));
    }

    @Test
    void different_dimension_is_not_peaceful() {
        PeaceZone zone = new PeaceZone("minecraft:overworld", 0, 64, 0, 48);
        assertFalse(zone.contains("minecraft:the_nether", 10, 64, 10));
    }

    @Test
    void multiple_zones_query_can_hit() {
        PeaceZoneSavedData savedData = new PeaceZoneSavedData();
        savedData.addZone(new PeaceZone("minecraft:overworld", 0, 64, 0, 10));
        savedData.addZone(new PeaceZone("minecraft:overworld", 200, 64, 200, 12));

        assertTrue(savedData.isPeaceful("minecraft:overworld", 206, 20, 206));
        assertFalse(savedData.isPeaceful("minecraft:overworld", 230, 64, 230));
    }

    @Test
    void ritual_overload_sets_reconciled_and_writes_zone() {
        UndeadProgress progress = new UndeadProgress();
        progress.setRitualUnlocked(true);
        PeaceZoneSavedData savedData = new PeaceZoneSavedData();
        UndeadRitualService ritualService = new UndeadRitualService(() -> 48);

        boolean completed = ritualService.completeRitual(progress, savedData, "minecraft:overworld", 0, 64, 0);

        assertTrue(completed);
        assertTrue(progress.reconciled());
        assertTrue(savedData.isPeaceful("minecraft:overworld", 48, 0, 0));
    }

    @Test
    void ritual_overload_requires_unlock() {
        UndeadProgress progress = new UndeadProgress();
        PeaceZoneSavedData savedData = new PeaceZoneSavedData();
        UndeadRitualService ritualService = new UndeadRitualService(() -> 48);

        boolean completed = ritualService.completeRitual(progress, savedData, "minecraft:overworld", 0, 64, 0);

        assertFalse(completed);
        assertFalse(progress.reconciled());
        assertFalse(savedData.isPeaceful("minecraft:overworld", 0, 64, 0));
    }

    @Test
    void ritual_validation_requires_all_conditions() {
        assertFalse(UndeadRitualService.canCompleteRitual(false, true, true));
        assertFalse(UndeadRitualService.canCompleteRitual(true, false, true));
        assertFalse(UndeadRitualService.canCompleteRitual(true, true, false));
        assertTrue(UndeadRitualService.canCompleteRitual(true, true, true));
    }

    @Test
    void ritual_overload_is_idempotent_for_repeated_trigger() {
        UndeadProgress progress = new UndeadProgress();
        progress.setRitualUnlocked(true);
        PeaceZoneSavedData savedData = new PeaceZoneSavedData();
        UndeadRitualService ritualService = new UndeadRitualService(() -> 48);

        boolean firstCompleted = ritualService.completeRitual(progress, savedData, "minecraft:overworld", 0, 64, 0);
        boolean secondCompleted = ritualService.completeRitual(progress, savedData, "minecraft:overworld", 0, 64, 0);

        assertTrue(firstCompleted);
        assertFalse(secondCompleted);
        assertEquals(1, savedData.zones().size());
    }
}
