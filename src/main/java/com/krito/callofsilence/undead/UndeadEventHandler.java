package com.krito.callofsilence.undead;

import com.krito.callofsilence.Config;
import com.krito.callofsilence.content.CosItems;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

public final class UndeadEventHandler {
    private static final String WHISPERS_PATH = "/assets/callofsilence/whispers/undead/initial.json";
    private static final String STARTER_KIT_GRANTED_TAG = "callofsilence.starter_kit_granted";
    private static final String NETHER_DIMENSION_ID = "minecraft:the_nether";
    private static final Map<EntityType<?>, WhisperLine> ENTITY_TO_WHISPER_LINE = loadWhisperMap();
    private static final Map<UUID, WhisperEngine> WHISPER_ENGINES = new HashMap<>();
    private static final ClueTracker CLUE_TRACKER = new ClueTracker();
    private static final UndeadRitualService RITUAL_SERVICE = new UndeadRitualService();

    private UndeadEventHandler() {}

    public static boolean canHearWhisper(boolean hasAmuletEquipped) {
        return UndeadRules.canHearWhisper(hasAmuletEquipped);
    }

    static boolean shouldInterceptTarget(
            boolean sourceIsUndead, boolean inPeaceZone, boolean targetIsServerPlayer, boolean targetIsVillager) {
        return UndeadRules.shouldInterceptTarget(sourceIsUndead, inPeaceZone, targetIsServerPlayer, targetIsVillager);
    }

    @SubscribeEvent
    public static void onLivingChangeTarget(LivingChangeTargetEvent event) {
        LivingEntity source = event.getEntity();
        if (!(source.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        boolean sourceIsUndead = source.is(EntityTypeTags.UNDEAD);

        LivingEntity newTarget = event.getNewAboutToBeSetTarget();
        if (newTarget == null) {
            return;
        }

        BlockPos targetPos = newTarget.blockPosition();
        String dimension = serverLevel.dimension().identifier().toString();
        boolean inPeaceZone =
                PeaceZoneSavedData.get(serverLevel).isPeaceful(dimension, targetPos.getX(), targetPos.getY(), targetPos.getZ());
        boolean targetIsServerPlayer = newTarget instanceof ServerPlayer;
        boolean targetIsVillager = newTarget.getType() == EntityType.VILLAGER;
        if (shouldInterceptTarget(sourceIsUndead, inPeaceZone, targetIsServerPlayer, targetIsVillager)) {
            event.setNewAboutToBeSetTarget(null);
        }
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        CompoundTag persistentData = player.getPersistentData();
        if (!UndeadRules.shouldGrantStarterKit(persistentData.getBoolean(STARTER_KIT_GRANTED_TAG).orElse(false))) {
            return;
        }
        giveItemIfMissing(player, CosItems.SILENCE_AMULET.get());
        giveItemIfMissing(player, CosItems.SILENCE_NOTEBOOK.get());
        persistentData.putBoolean(STARTER_KIT_GRANTED_TAG, true);
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (!(player.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        if (!canHearWhisper(hasAmulet(player))) {
            return;
        }

        WhisperEngine whisperEngine = WHISPER_ENGINES.computeIfAbsent(
                player.getUUID(), id -> new WhisperEngine(Config.WHISPER_INTERVAL_TICKS.get()));
        if (!whisperEngine.tryTrigger(serverLevel.getGameTime())) {
            return;
        }

        int whisperRange = Config.WHISPER_RANGE.get();
        UndeadProgress progress = UndeadProgress.load(player);
        boolean updated = false;
        boolean whispered = false;
        boolean isNight = serverLevel.getSkyDarken() > 4;
        boolean isNether = NETHER_DIMENSION_ID.equals(serverLevel.dimension().identifier().toString());
        for (LivingEntity nearby : serverLevel.getEntitiesOfClass(
                LivingEntity.class, player.getBoundingBox().inflate(whisperRange), UndeadEventHandler::isTrackedUndead)) {
            WhisperLine whisperLine = ENTITY_TO_WHISPER_LINE.get(nearby.getType());
            if (whisperLine == null) {
                continue;
            }
            boolean targetingPlayer = nearby instanceof Mob mob && mob.getTarget() == player;
            if (!UndeadRules.conditionSatisfied(whisperLine.condition(), true, isNight, isNether, targetingPlayer)) {
                continue;
            }
            if (!whispered && !whisperLine.text().isBlank()) {
                sendTextHint(player, whisperLine.text());
                whispered = true;
            }
            UndeadClue clue = parseClue(whisperLine.clue());
            if (clue == null) {
                continue;
            }
            if (CLUE_TRACKER.tryUnlock(progress, clue)) {
                updated = true;
                sendTranslatableHint(player, "callofsilence.system.clue_added");
            }
        }

        if (!updated) {
            return;
        }

        progress.save(player);
        if (progress.ritualUnlocked()) {
            sendTextHint(player, NotebookService.renderUndeadHint(progress));
        }
    }

    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (!event.getItemStack().is(CosItems.SILENCE_NOTEBOOK.get())) {
            return;
        }
        UndeadProgress progress = UndeadProgress.load(player);
        sendTextHint(player, NotebookService.renderUndeadHint(progress));
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (!event.getItemStack().is(CosItems.MEMORY_CANDLE.get())) {
            return;
        }
        if (RITUAL_SERVICE.completeRitual(player, event.getPos())) {
            sendTranslatableHint(player, "callofsilence.system.ritual_complete");
        }
    }

    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            UndeadEventInternals.removeWhisperEngine(WHISPER_ENGINES, player.getUUID());
        }
    }

    private static boolean hasAmulet(ServerPlayer player) {
        return player.getMainHandItem().is(CosItems.SILENCE_AMULET.get())
                || player.getOffhandItem().is(CosItems.SILENCE_AMULET.get())
                || player.getInventory().contains(new ItemStack(CosItems.SILENCE_AMULET.get()));
    }

    private static void giveItemIfMissing(ServerPlayer player, Item item) {
        ItemStack stack = new ItemStack(item);
        if (player.getInventory().contains(stack)) {
            return;
        }
        if (!player.getInventory().add(stack)) {
            player.drop(stack, false);
        }
    }

    private static boolean isTrackedUndead(LivingEntity entity) {
        return entity.isAlive() && ENTITY_TO_WHISPER_LINE.containsKey(entity.getType());
    }

    private static void sendTranslatableHint(ServerPlayer player, String key) {
        sendHint(player, Component.translatable(key));
    }

    private static void sendTextHint(ServerPlayer player, String message) {
        sendHint(player, Component.literal(message));
    }

    private static void sendHint(ServerPlayer player, Component message) {
        if (Config.SUBTITLE_ONLY.get()) {
            player.sendSystemMessage(message, true);
            return;
        }
        player.sendSystemMessage(message);
    }

    private static UndeadClue parseClue(String clue) {
        try {
            return UndeadClue.valueOf(clue);
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    private static Map<EntityType<?>, WhisperLine> loadWhisperMap() {
        // Phase-1 strategy: read clue/entity/condition/text from resource JSON, then fallback to hardcoded lines.
        Map<EntityType<?>, WhisperLine> mapped = loadWhisperMapFromResource();
        if (mapped.size() == UndeadClue.values().length) {
            return Map.copyOf(mapped);
        }
        mapped.putIfAbsent(
                EntityType.ZOMBIE,
                new WhisperLine("ZOMBIE", "minecraft:zombie", "night", "腐朽的脚步在黑暗里回响。"));
        mapped.putIfAbsent(
                EntityType.SKELETON,
                new WhisperLine("SKELETON", "minecraft:skeleton", "targeting_player", "空洞的目光穿透夜色。"));
        mapped.putIfAbsent(
                EntityType.WITHER_SKELETON,
                new WhisperLine("WITHER_SKELETON", "minecraft:wither_skeleton", "nether", "焦黑的余烬低语着旧战场。"));
        mapped.putIfAbsent(
                EntityType.ZOMBIE_VILLAGER,
                new WhisperLine("ZOMBIE_VILLAGER", "minecraft:zombie_villager", "nearby", "被遗忘的名字仍在喉间挣扎。"));
        return Map.copyOf(mapped);
    }

    private static Map<EntityType<?>, WhisperLine> loadWhisperMapFromResource() {
        Map<EntityType<?>, WhisperLine> mapped = new HashMap<>();
        try (InputStream stream = UndeadEventHandler.class.getResourceAsStream(WHISPERS_PATH)) {
            if (stream == null) {
                return mapped;
            }
            String json = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
            try {
                for (WhisperLine whisperLine : UndeadEventInternals.parseWhisperLinesSafely(json)) {
                    try {
                        UndeadClue.valueOf(whisperLine.clue());
                        Identifier entityId = Identifier.parse(whisperLine.entity());
                        BuiltInRegistries.ENTITY_TYPE
                                .getOptional(entityId)
                                .ifPresent(entityType -> mapped.put(entityType, whisperLine));
                    } catch (Exception ignored) {
                        // Skip malformed entries and keep loading remaining mappings.
                    }
                }
            } catch (RuntimeException ignored) {
                // Keep default fallback mapping when JSON parsing fails unexpectedly.
            }
        } catch (IOException ignored) {
            // Keep default fallback mapping when JSON cannot be read.
        }
        return mapped;
    }
}
