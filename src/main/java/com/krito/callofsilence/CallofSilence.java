package com.krito.callofsilence;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;
import com.krito.callofsilence.content.CosItems;
import com.krito.callofsilence.undead.UndeadEventHandler;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

// The value here should match an entry in the META-INF/neoforge.mods.toml file
@Mod(CallofSilence.MODID)
public class CallofSilence {
    // Define mod id in a common place for everything to reference
    public static final String MODID = "callofsilence";
    // Directly reference a slf4j logger
    public static final Logger LOGGER = LogUtils.getLogger();
    // Create a Deferred Register to hold CreativeModeTabs which will all be registered under the "callofsilence" namespace
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    // Creates a dedicated creative tab for this mod.
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN_TAB = CREATIVE_MODE_TABS.register("main_tab", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.callofsilence.main"))
            .withTabsBefore(CreativeModeTabs.COMBAT)
            .icon(() -> CosItems.SILENCE_AMULET.get().getDefaultInstance())
            .displayItems((parameters, output) -> {
                output.accept(CosItems.SILENCE_AMULET.get());
                output.accept(CosItems.SILENCE_NOTEBOOK.get());
                output.accept(CosItems.MEMORY_CANDLE.get());
            }).build());

    // The constructor for the mod class is the first code that is run when your mod is loaded.
    // FML will recognize some parameter types like IEventBus or ModContainer and pass them in automatically.
    public CallofSilence(IEventBus modEventBus, ModContainer modContainer) {
        // Register project gameplay items (amulet/notebook/ritual items)
        CosItems.ITEMS.register(modEventBus);
        // Register the Deferred Register to the mod event bus so tabs get registered
        CREATIVE_MODE_TABS.register(modEventBus);

        NeoForge.EVENT_BUS.register(UndeadEventHandler.class);

        // Register our mod's ModConfigSpec so that FML can create and load the config file for us
        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }
}
