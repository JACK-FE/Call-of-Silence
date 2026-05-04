package com.krito.callofsilence.undead;

import java.util.Objects;

public record PeaceZone(String dimension, int x, int y, int z, int radius) {
    public boolean contains(String targetDimension, int targetX, int targetY, int targetZ) {
        if (!Objects.equals(dimension, targetDimension)) {
            return false;
        }
        long dx = (long) targetX - x;
        long dz = (long) targetZ - z;
        long distanceSquared = dx * dx + dz * dz;
        long radiusSquared = (long) radius * radius;
        return distanceSquared <= radiusSquared;
    }
}
