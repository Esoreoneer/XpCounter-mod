package com.example.xpcounter;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockEvent;

@EventBusSubscriber(modid = XpCounterMod.MOD_ID)
public class HammerHandler {
    private static boolean busy = false;

    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (busy || !(event.getPlayer() instanceof ServerPlayer player)) {
            return;
        }

        ItemStack tool = player.getMainHandItem();
        if (!tool.is(ModItems.AMETHYST_PICKAXE.get())) {
            return;
        }
        if (player.isShiftKeyDown()) {
            return;
        }

        BlockPos origin = event.getPos();
        HitResult hit = player.pick(player.blockInteractionRange(), 1.0F, false);
        if (!(hit instanceof BlockHitResult blockHit) || !blockHit.getBlockPos().equals(origin)) {
            return;
        }

        Direction.Axis axis = blockHit.getDirection().getAxis();
        Level level = player.level();

        busy = true;
        try {
            for (int a = -1; a <= 1; a++) {
                for (int b = -1; b <= 1; b++) {
                    if (a == 0 && b == 0) {
                        continue;
                    }
                    BlockPos target = switch (axis) {
                        case X -> origin.offset(0, a, b);
                        case Y -> origin.offset(a, 0, b);
                        case Z -> origin.offset(a, b, 0);
                    };

                    BlockState state = level.getBlockState(target);
                    if (state.isAir() || state.getDestroySpeed(level, target) < 0) {
                        continue;
                    }
                    if (!tool.isCorrectToolForDrops(state)) {
                        continue;
                    }
                    player.gameMode.destroyBlock(target);
                    if (tool.isEmpty()) {
                        return;
                    }
                }
            }
        } finally {
            busy = false;
        }
    }
}
