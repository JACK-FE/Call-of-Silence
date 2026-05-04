package com.krito.callofsilence;

import net.neoforged.neoforge.common.ModConfigSpec;

public class Config {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.IntValue WHISPER_RANGE = BUILDER
            .comment("低语触发半径（方块）")
            .defineInRange("whisperRange", 16, 4, 64);

    public static final ModConfigSpec.IntValue WHISPER_INTERVAL_TICKS = BUILDER
            .comment("两次低语之间的最小间隔（刻）")
            .defineInRange("whisperIntervalTicks", 60, 10, 600);

    public static final ModConfigSpec.IntValue PEACE_RADIUS = BUILDER
            .comment("安魂仪式完成后的安息结界半径（方块）")
            .defineInRange("peaceRadius", 48, 8, 256);

    public static final ModConfigSpec.BooleanValue SUBTITLE_ONLY = BUILDER
            .comment("为 true 时，仪式与线索提示仅显示为字幕")
            .define("subtitleOnly", true);

    static final ModConfigSpec SPEC = BUILDER.build();
}
