package com.example.xpcounter;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockEvent;

@EventBusSubscriber(modid = XpCounterMod.MOD_ID)
public class TreeFellerHandler {
    private static final int MAX_LOGS = 256;

    // Prevents the extra logs we break from triggering the tree logic again.
    private static boolean busy = false;

    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (busy || !(event.getPlayer() instanceof ServerPlayer player)) {
            return;
        }
        // Only while sneaking
        if (!player.isShiftKeyDown()) {
            return;
        }

        ItemStack tool = player.getMainHandItem();
        if (!tool.is(ItemTags.AXES)) {
            return;
        }
        if (!event.getState().is(BlockTags.LOGS)) {
            return;
        }

        Level level = player.level();
        BlockPos origin = event.getPos();

        // Flood fill through all connected logs (including diagonals, for branches).
        Set<BlockPos> visited = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        List<BlockPos> logs = new ArrayList<>();
        boolean naturalLeavesFound = false;

        visited.add(origin);
        queue.add(origin);

        while (!queue.isEmpty() && logs.size() < MAX_LOGS) {
            BlockPos current = queue.poll();
            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = -1; dy <= 1; dy++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        if (dx == 0 && dy == 0 && dz == 0) {
                            continue;
                        }
                        BlockPos next = current.offset(dx, dy, dz);
                        if (!visited.add(next)) {
                            continue;
                        }
                        BlockState state = level.getBlockState(next);
                        if (state.is(BlockTags.LOGS)) {
                            logs.add(next);
                            queue.add(next);
                        } else if (state.is(BlockTags.LEAVES)
                                && state.hasProperty(LeavesBlock.PERSISTENT)
                                && !state.getValue(LeavesBlock.PERSISTENT)) {
                            naturalLeavesFound = true;
                        }
                    }
                }
            }
        }

        // Safety: only fell real trees (with natural leaves), never log houses.
        if (!naturalLeavesFound) {
            return;
        }

        busy = true;
        try {
            for (BlockPos pos : logs) {
                // Keep the axe alive: stop before its last durability point.
                if (tool.isDamageableItem() && tool.getMaxDamage() - tool.getDamageValue() <= 1) {
                    break;
                }
                player.gameMode.destroyBlock(pos);
                if (tool.isEmpty()) {
                    break;
                }
            }
        } finally {
            busy = false;
        }
    }
}
