package com.krito.callofsilence.undead;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

public final class UndeadProgress {
    private final EnumSet<UndeadClue> clues = EnumSet.noneOf(UndeadClue.class);
    private boolean ritualUnlocked;
    private boolean reconciled;

    public EnumSet<UndeadClue> mutableClues() {
        return clues;
    }

    public int clueCount() {
        return clues.size();
    }

    public boolean ritualUnlocked() {
        return ritualUnlocked;
    }

    public void setRitualUnlocked(boolean ritualUnlocked) {
        this.ritualUnlocked = ritualUnlocked;
    }

    public boolean reconciled() {
        return reconciled;
    }

    public void setReconciled(boolean reconciled) {
        this.reconciled = reconciled;
    }

    public static UndeadProgress load(ServerPlayer player) {
        Objects.requireNonNull(player);
        return PlayerProgressSavedData.get(player.level()).loadFor(player.getUUID());
    }

    public void save(ServerPlayer player) {
        Objects.requireNonNull(player);
        PlayerProgressSavedData.get(player.level()).saveFor(player.getUUID(), this);
    }

    private static final class PlayerProgressSavedData extends SavedData {
        private final Map<UUID, PlayerProgressRecord> progressByPlayer = new HashMap<>();

        private PlayerProgressSavedData() {}

        private PlayerProgressSavedData(Map<UUID, PlayerProgressRecord> progressByPlayer) {
            this.progressByPlayer.putAll(progressByPlayer);
        }

        private static PlayerProgressSavedData get(ServerLevel level) {
            return level.getServer().overworld().getDataStorage().computeIfAbsent(TypeHolder.TYPE);
        }

        private UndeadProgress loadFor(UUID playerId) {
            UndeadProgress progress = new UndeadProgress();
            PlayerProgressRecord record = progressByPlayer.get(playerId);
            if (record == null) {
                return progress;
            }
            progress.mutableClues().addAll(record.toClues());
            progress.setRitualUnlocked(record.ritualUnlocked());
            progress.setReconciled(record.reconciled());
            return progress;
        }

        private void saveFor(UUID playerId, UndeadProgress progress) {
            PlayerProgressRecord current = PlayerProgressRecord.from(progress);
            PlayerProgressRecord previous = progressByPlayer.put(playerId, current);
            if (!Objects.equals(previous, current)) {
                setDirty();
            }
        }

        private Map<UUID, PlayerProgressRecord> snapshot() {
            return Map.copyOf(progressByPlayer);
        }

        private record PlayerProgressRecord(Set<String> clues, boolean ritualUnlocked, boolean reconciled) {
            private static final Codec<Set<String>> CLUES_CODEC =
                    Codec.list(Codec.STRING).xmap(Set::copyOf, List::copyOf);
            private static final Codec<PlayerProgressRecord> CODEC = RecordCodecBuilder.create(instance ->
                    instance.group(
                                    CLUES_CODEC.optionalFieldOf("clues", Set.of()).forGetter(PlayerProgressRecord::clues),
                                    Codec.BOOL.optionalFieldOf("ritualUnlocked", false)
                                            .forGetter(PlayerProgressRecord::ritualUnlocked),
                                    Codec.BOOL.optionalFieldOf("reconciled", false).forGetter(PlayerProgressRecord::reconciled))
                            .apply(instance, PlayerProgressRecord::new));

            private EnumSet<UndeadClue> toClues() {
                EnumSet<UndeadClue> restored = EnumSet.noneOf(UndeadClue.class);
                for (String clue : clues) {
                    try {
                        restored.add(UndeadClue.valueOf(clue));
                    } catch (IllegalArgumentException ignored) {
                        // Ignore unknown clues from old or future versions.
                    }
                }
                return restored;
            }

            private static PlayerProgressRecord from(UndeadProgress progress) {
                Set<String> clueNames = progress.mutableClues().stream()
                        .map(Enum::name)
                        .collect(java.util.stream.Collectors.toUnmodifiableSet());
                return new PlayerProgressRecord(clueNames, progress.ritualUnlocked(), progress.reconciled());
            }
        }

        private static final class TypeHolder {
            private static final Codec<UUID> UUID_CODEC = Codec.STRING.xmap(UUID::fromString, UUID::toString);
            private static final Codec<PlayerProgressSavedData> CODEC = RecordCodecBuilder.create(instance ->
                    instance.group(
                                    Codec.unboundedMap(UUID_CODEC, PlayerProgressRecord.CODEC)
                                            .optionalFieldOf("progressByPlayer", Map.of())
                                            .forGetter(PlayerProgressSavedData::snapshot))
                            .apply(instance, PlayerProgressSavedData::new));

            private static final SavedDataType<PlayerProgressSavedData> TYPE = new SavedDataType<>(
                    Identifier.withDefaultNamespace("callofsilence_undead_progress"),
                    PlayerProgressSavedData::new,
                    CODEC,
                    DataFixTypes.SAVED_DATA_MAP_DATA);

            private TypeHolder() {}
        }
    }
}
