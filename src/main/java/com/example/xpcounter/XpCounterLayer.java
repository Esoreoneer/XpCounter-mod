package com.example.xpcounter;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

@EventBusSubscriber(modid = XpCounterMod.MOD_ID, value = Dist.CLIENT)
public class XpCounterLayer {
    private static final ResourceLocation LAYER_ID =
            ResourceLocation.fromNamespaceAndPath(XpCounterMod.MOD_ID, "xp_counter");

    // The gap between hearts and hunger is only ~21px, so the text is drawn small to fit.
    private static final float SCALE = 0.5F;
    private static final int COLOR = 0xFF80FF20; // vanilla XP green (ARGB)

    @SubscribeEvent
    public static void registerLayers(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.FOOD_LEVEL, LAYER_ID, XpCounterLayer::render);
    }

    private static void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || mc.options.hideGui || mc.gameMode == null || !mc.gameMode.hasExperience()) {
            return;
        }

        int needed = player.getXpNeededForNextLevel();
        int current = Math.min(needed, (int) (player.experienceProgress * needed));
        String text = current + "/" + needed;

        Font font = mc.font;
        int centerX = graphics.guiWidth() / 2;
        int barY = graphics.guiHeight() - 39; // same row as the hearts/hunger icons

        float textWidth = font.width(text) * SCALE;
        float x = centerX - textWidth / 2.0F;
        float y = barY + (9 - font.lineHeight * SCALE) / 2.0F;

        graphics.pose().pushMatrix();
        graphics.pose().translate(x, y);
        graphics.pose().scale(SCALE, SCALE);
        graphics.drawString(font, text, 0, 0, COLOR, true);
        graphics.pose().popMatrix();
    }
}
