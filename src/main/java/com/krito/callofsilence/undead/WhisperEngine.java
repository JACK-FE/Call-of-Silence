package com.krito.callofsilence.undead;

public final class WhisperEngine {
    private final int cooldownTicks;
    private boolean hasTriggered;
    private long lastTriggerTick;

    public WhisperEngine(int cooldownTicks) {
        if (cooldownTicks < 0) {
            throw new IllegalArgumentException("cooldownTicks must be >= 0");
        }
        this.cooldownTicks = cooldownTicks;
    }

    public boolean tryTrigger(long currentTick) {
        if (!hasTriggered) {
            hasTriggered = true;
            lastTriggerTick = currentTick;
            return true;
        }
        if (currentTick < lastTriggerTick) {
            lastTriggerTick = currentTick;
            return true;
        }
        if (currentTick - lastTriggerTick < cooldownTicks) {
            return false;
        }
        lastTriggerTick = currentTick;
        return true;
    }
}
