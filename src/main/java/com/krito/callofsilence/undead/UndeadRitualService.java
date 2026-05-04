package com.krito.callofsilence.undead;

import com.krito.callofsilence.Config;
import com.krito.callofsilence.content.CosItems;
import java.util.Objects;
import java.util.function.IntSupplier;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;

public final class UndeadRitualService {
    private final IntSupplier peaceRadiusSupplier;

    public UndeadRitualService() {
        this(() -> Config.PEACE_RADIUS.get());
    }

    UndeadRitualService(IntSupplier peaceRadiusSupplier) {
        this.peaceRadiusSupplier = Objects.requireNonNull(peaceRadiusSupplier);
    }

    public boolean completeRitual(ServerPlayer player, BlockPos ritualPos) {
        Objects.requireNonNull(player);
        Objects.requireNonNull(ritualPos);

        UndeadProgress progress = UndeadProgress.load(player);
        return completeRitual(player, ritualPos, progress);
    }

    public boolean completeRitual(ServerPlayer player, BlockPos ritualPos, UndeadProgress progress) {
        Objects.requireNonNull(player);
        Objects.requireNonNull(ritualPos);
        Objects.requireNonNull(progress);

        ServerLevel level = (ServerLevel) player.level();
        if (progress.reconciled()) {
            return false;
        }
        boolean ritualUnlocked = progress.ritualUnlocked();
        boolean validRitualPoint = isValidRitualPoint(level, ritualPos);
        boolean hasMemoryCandle = hasMemoryCandle(player);
        if (!canCompleteRitual(ritualUnlocked, validRitualPoint, hasMemoryCandle)) {
            return false;
        }

        PeaceZoneSavedData peaceZoneSavedData = PeaceZoneSavedData.get(level);
        if (peaceZoneSavedData.hasZoneCenter(
                level.dimension().identifier().toString(), ritualPos.getX(), ritualPos.getY(), ritualPos.getZ())) {
            return false;
        }
        completeRitualInternal(
                progress,
                peaceZoneSavedData,
                level.dimension().identifier().toString(),
                ritualPos.getX(),
                ritualPos.getY(),
                ritualPos.getZ());
        progress.save(player);
        return true;
    }

    public boolean completeRitual(
            UndeadProgress progress,
            PeaceZoneSavedData peaceZoneSavedData,
            String dimension,
            int x,
            int y,
            int z) {
        Objects.requireNonNull(progress);
        Objects.requireNonNull(peaceZoneSavedData);
        if (!progress.ritualUnlocked() || progress.reconciled()) {
            return false;
        }
        if (peaceZoneSavedData.hasZoneCenter(dimension, x, y, z)) {
            return false;
        }
        completeRitualInternal(progress, peaceZoneSavedData, dimension, x, y, z);
        return true;
    }

    private void completeRitualInternal(
            UndeadProgress progress, PeaceZoneSavedData peaceZoneSavedData, String dimension, int x, int y, int z) {
        progress.setReconciled(true);
        peaceZoneSavedData.addZone(new PeaceZone(dimension, x, y, z, peaceRadiusSupplier.getAsInt()));
    }

    static boolean canCompleteRitual(boolean ritualUnlocked, boolean validRitualPoint, boolean hasMemoryCandle) {
        return ritualUnlocked && validRitualPoint && hasMemoryCandle;
    }

    private static boolean hasMemoryCandle(ServerPlayer player) {
        return player.getMainHandItem().is(CosItems.MEMORY_CANDLE.get())
                || player.getOffhandItem().is(CosItems.MEMORY_CANDLE.get());
    }

    private static boolean isValidRitualPoint(ServerLevel level, BlockPos ritualPos) {
        return level.getBlockState(ritualPos).is(Blocks.SOUL_SAND)
                || level.getBlockState(ritualPos.below()).is(Blocks.SOUL_SAND);
    }
}
