package com.krito.callofsilence.content;

import com.krito.callofsilence.CallofSilence;

import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class CosItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(CallofSilence.MODID);

    public static final DeferredItem<Item> SILENCE_AMULET = ITEMS.registerSimpleItem("silence_amulet");
    public static final DeferredItem<Item> SILENCE_NOTEBOOK = ITEMS.registerSimpleItem("silence_notebook");
    public static final DeferredItem<Item> MEMORY_CANDLE = ITEMS.registerSimpleItem("memory_candle");

    private CosItems() {
    }
}
