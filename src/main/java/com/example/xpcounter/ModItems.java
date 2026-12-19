package com.example.xpcounter;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(XpCounterMod.MOD_ID);

    public static final DeferredItem<Item> AMETHYST_PICKAXE = ITEMS.registerItem(
            "amethyst_pickaxe",
            props -> new Item(props.pickaxe(ToolMaterial.NETHERITE, 1.0F, -2.8F)));
}
