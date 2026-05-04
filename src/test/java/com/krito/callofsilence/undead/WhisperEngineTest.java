package com.krito.callofsilence.undead;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class WhisperEngineTest {
    @Test
    void can_hear_whisper_only_when_amulet_equipped() {
        assertTrue(UndeadRules.canHearWhisper(true));
        assertFalse(UndeadRules.canHearWhisper(false));
    }

    @Test
    void intercepts_player_target_in_peace_zone() {
        assertTrue(UndeadRules.shouldInterceptTarget(true, true, true, false));
    }

    @Test
    void intercepts_villager_target_in_peace_zone() {
        assertTrue(UndeadRules.shouldInterceptTarget(true, true, false, true));
    }

    @Test
    void does_not_intercept_other_living_target() {
        assertFalse(UndeadRules.shouldInterceptTarget(true, true, false, false));
    }

    @Test
    void cooldown_blocks_second_whisper() {
        WhisperEngine engine = new WhisperEngine(60);
        assertTrue(engine.tryTrigger(0));
        assertFalse(engine.tryTrigger(30));
        assertTrue(engine.tryTrigger(61));
    }

    @Test
    void same_tick_second_call_is_blocked() {
        WhisperEngine engine = new WhisperEngine(60);
        assertTrue(engine.tryTrigger(120));
        assertFalse(engine.tryTrigger(120));
    }

    @Test
    void trigger_allowed_at_exact_cooldown_boundary() {
        WhisperEngine engine = new WhisperEngine(60);
        assertTrue(engine.tryTrigger(200));
        assertTrue(engine.tryTrigger(260));
    }

    @Test
    void tick_rollback_resets_baseline_and_allows_trigger() {
        WhisperEngine engine = new WhisperEngine(60);
        assertTrue(engine.tryTrigger(500));
        assertTrue(engine.tryTrigger(100));
        assertFalse(engine.tryTrigger(120));
    }

    @Test
    void supports_required_whisper_conditions() {
        assertTrue(UndeadRules.conditionSatisfied("nearby", true, false, false, false));
        assertTrue(UndeadRules.conditionSatisfied("night", false, true, false, false));
        assertTrue(UndeadRules.conditionSatisfied("nether", false, false, true, false));
        assertTrue(UndeadRules.conditionSatisfied("targeting_player", false, false, false, true));

        assertFalse(UndeadRules.conditionSatisfied("night", true, false, false, false));
        assertFalse(UndeadRules.conditionSatisfied("nether", true, true, false, true));
        assertFalse(UndeadRules.conditionSatisfied("unknown_condition", true, true, true, true));
    }
}
