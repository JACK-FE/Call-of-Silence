package com.krito.callofsilence.undead;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class StarterKitRulesTest {
    @Test
    void should_grant_starter_kit_when_not_granted_before() {
        assertTrue(UndeadRules.shouldGrantStarterKit(false));
    }

    @Test
    void should_not_grant_starter_kit_when_already_granted() {
        assertFalse(UndeadRules.shouldGrantStarterKit(true));
    }
}
