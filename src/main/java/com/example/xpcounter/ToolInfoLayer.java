package com.example.xpcounter;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;

@EventBusSubscriber(modid = XpCounterMod.MOD_ID, value = Dist.CLIENT)
public class ToolInfoLayer {
    private static final ResourceLocation LAYER_ID =
            ResourceLocation.fromNamespaceAndPath(XpCounterMod.MOD_ID, "tool_info");

    private static final int X = 4;
    private static final int Y = 4;

    @SubscribeEvent
    public static void registerLayers(RegisterGuiLayersEvent event) {
        event.registerAboveAll(LAYER_ID, ToolInfoLayer::render);
    }

    private static void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || mc.options.hideGui) {
            return;
        }

        ItemStack stack = player.getMainHandItem();
        if (stack.isEmpty()) {
            return;
        }

        // Icon
        graphics.renderItem(stack, X, Y);

        // Name
        graphics.drawString(mc.font, stack.getHoverName(), X + 22, Y, 0xFFFFFFFF, true);

        // Durability, e.g. 1750/1750
        if (stack.isDamageableItem()) {
            int max = stack.getMaxDamage();
            int left = max - stack.getDamageValue();
            int color = 0xFF000000 | stack.getBarColor();
            graphics.drawString(mc.font, left + "/" + max, X + 22, Y + 10, color, true);
        }
    }
}
