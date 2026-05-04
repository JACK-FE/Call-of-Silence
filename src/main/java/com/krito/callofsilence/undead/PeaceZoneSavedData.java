package com.krito.callofsilence.undead;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

public final class PeaceZoneSavedData extends SavedData {
    private final List<PeaceZone> zones = new ArrayList<>();

    public PeaceZoneSavedData() {}

    private PeaceZoneSavedData(List<PeaceZone> zones) {
        this.zones.addAll(zones);
    }

    public static PeaceZoneSavedData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(TypeHolder.TYPE);
    }

    public void addZone(PeaceZone zone) {
        PeaceZone nonNullZone = Objects.requireNonNull(zone);
        if (hasZoneCenter(nonNullZone.dimension(), nonNullZone.x(), nonNullZone.y(), nonNullZone.z())) {
            return;
        }
        zones.add(nonNullZone);
        setDirty();
    }

    public boolean isPeaceful(String dimension, int x, int y, int z) {
        return zones.stream().anyMatch(zone -> zone.contains(dimension, x, y, z));
    }

    public List<PeaceZone> zones() {
        return List.copyOf(zones);
    }

    public boolean hasZoneCenter(String dimension, int x, int y, int z) {
        return zones.stream()
                .anyMatch(zone ->
                        Objects.equals(zone.dimension(), dimension) && zone.x() == x && zone.y() == y && zone.z() == z);
    }

    private static final class TypeHolder {
        private static final Codec<PeaceZone> ZONE_CODEC = RecordCodecBuilder.create(instance ->
                instance.group(
                                Codec.STRING.fieldOf("dimension").forGetter(PeaceZone::dimension),
                                Codec.INT.fieldOf("x").forGetter(PeaceZone::x),
                                Codec.INT.fieldOf("y").forGetter(PeaceZone::y),
                                Codec.INT.fieldOf("z").forGetter(PeaceZone::z),
                                Codec.INT.fieldOf("radius").forGetter(PeaceZone::radius))
                        .apply(instance, PeaceZone::new));

        private static final Codec<PeaceZoneSavedData> CODEC = RecordCodecBuilder.create(instance ->
                instance.group(ZONE_CODEC.listOf().optionalFieldOf("zones", List.of()).forGetter(PeaceZoneSavedData::zones))
                        .apply(instance, PeaceZoneSavedData::new));

        private static final SavedDataType<PeaceZoneSavedData> TYPE = new SavedDataType<>(
                Identifier.withDefaultNamespace("callofsilence_peace_zones"),
                PeaceZoneSavedData::new,
                CODEC,
                DataFixTypes.SAVED_DATA_MAP_DATA);

        private TypeHolder() {}
    }
}
