package com.krito.callofsilence.undead;

public final class UndeadRules {
    private UndeadRules() {}

    public static boolean canHearWhisper(boolean hasAmuletEquipped) {
        return hasAmuletEquipped;
    }

    public static boolean shouldGrantStarterKit(boolean alreadyGranted) {
        return !alreadyGranted;
    }

    public static boolean shouldInterceptTarget(
            boolean sourceIsUndead, boolean inPeaceZone, boolean targetIsServerPlayer, boolean targetIsVillager) {
        return sourceIsUndead && inPeaceZone && (targetIsServerPlayer || targetIsVillager);
    }

    public static boolean conditionSatisfied(
            String condition, boolean nearby, boolean isNight, boolean isNether, boolean targetingPlayer) {
        if (condition == null) {
            return false;
        }
        return switch (condition.toLowerCase(java.util.Locale.ROOT)) {
            case "nearby", "village_ruins" -> nearby;
            case "night" -> isNight;
            case "targeting_player", "line_of_sight" -> targetingPlayer;
            case "nether", "nether_proximity" -> isNether;
            default -> false;
        };
    }
}
