package com.autoprinter.placement;

import com.autoprinter.config.ModConfig;
import com.autoprinter.schematic.SchematicBlock;
import com.autoprinter.schematic.SchematicData;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Tự động đặt block từ schematic trong bán kính cấu hình (mặc định 3.0 block).
 * Lưu ý: Chỉ sử dụng trong singleplayer, creative hoặc server cho phép schematic printer / Carpet.
 */
public class ProximityAutoBuilder {
    private int tickCooldown = 0;

    public void tick(MinecraftClient client, SchematicData schematic, ModConfig config) {
        if (!config.autoBuildEnabled || schematic == null) return;
        if (client.player == null || client.world == null || client.interactionManager == null) return;
        if (client.currentScreen != null) return;
        if (config.requireSneak && !client.player.isSneaking()) return;

        if (tickCooldown > 0) {
            tickCooldown--;
            return;
        }

        ClientPlayerEntity player = client.player;
        Vec3d eyePos = player.getEyePos();
        double maxDistSq = config.buildRadius * config.buildRadius;

        List<Candidate> candidates = new ArrayList<>();
        for (SchematicBlock sb : schematic.getBlocks()) {
            BlockPos worldPos = sb.toWorldPos(schematic.getOrigin());
            double distSq = eyePos.squaredDistanceTo(
                    worldPos.getX() + 0.5,
                    worldPos.getY() + 0.5,
                    worldPos.getZ() + 0.5
            );
            if (distSq > maxDistSq) continue;

            BlockState current = client.world.getBlockState(worldPos);
            BlockState expected = sb.toBlockState();
            if (!current.isAir() && !current.isReplaceable()) continue;
            if (SchematicBlock.isOrientationMatch(current, expected)) continue;

            candidates.add(new Candidate(worldPos, expected, distSq));
        }

        if (candidates.isEmpty()) return;

        candidates.sort(Comparator
                .comparingInt((Candidate c) -> config.layerByLayer ? c.pos.getY() : 0)
                .thenComparingDouble(c -> c.distSq));

        int placed = 0;
        for (Candidate c : candidates) {
            if (placed >= config.blocksPerTick) break;
            if (placeBlock(client, player, c.pos, c.state, config)) {
                placed++;
            }
        }

        if (placed > 0) {
            tickCooldown = config.placeDelayTicks;
        }
    }

    private boolean placeBlock(
            MinecraftClient client,
            ClientPlayerEntity player,
            BlockPos targetPos,
            BlockState expectedState,
            ModConfig config
    ) {
        if (config.checkInventory && !player.getAbilities().creativeMode) {
            Item neededItem = expectedState.getBlock().asItem();
            int slot = findItemSlot(player.getInventory(), neededItem);
            if (slot == -1) return false;
            if (config.autoSwapHotbar && slot < 9) {
                player.getInventory().setSelectedSlot(slot);
            } else if (slot >= 9) {
                return false;
            }
        }

        PlacementRotationSolver.PlacementSolution solution =
                PlacementRotationSolver.solve(targetPos, expectedState, config.placementMode);

        // Chế độ VANILLA_LOOK xoay góc nhìn thật của người chơi (không giả mạo gói tin)
        if (config.placementMode == ModConfig.PlacementMode.VANILLA_LOOK) {
            player.setYaw(solution.yaw());
            player.setPitch(solution.pitch());
        }

        BlockHitResult hitResult = createHitResult(targetPos, solution.clickedSide(), solution.hitVec());
        client.interactionManager.interactBlock(player, Hand.MAIN_HAND, hitResult);
        player.swingHand(Hand.MAIN_HAND);
        return true;
    }

    private BlockHitResult createHitResult(BlockPos targetPos, Direction clickedSide, Vec3d hitVec) {
        return new BlockHitResult(hitVec, clickedSide, targetPos, false);
    }

    private int findItemSlot(PlayerInventory inv, Item item) {
        for (int i = 0; i < inv.size(); i++) {
            ItemStack stack = inv.getStack(i);
            if (!stack.isEmpty() && stack.isOf(item)) {
                return i;
            }
        }
        return -1;
    }

    private record Candidate(BlockPos pos, BlockState state, double distSq) {}
}
