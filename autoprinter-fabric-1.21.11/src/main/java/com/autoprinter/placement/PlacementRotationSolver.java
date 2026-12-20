package com.autoprinter.placement;

import com.autoprinter.config.ModConfig;
import net.minecraft.block.*;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/**
 * Bộ tính hướng đặt block theo mã nguồn Vanilla Minecraft Java Edition 1.21.11.
 *
 * Quy tắc:
 * - Piston / Sticky Piston / Dispenser / Dropper:
 *     FACING = ctx.getPlayerLookDirection().getOpposite()
 *     => Đầu block quay về phía người chơi, nên cần nhìn NGƯỢC hướng đích.
 * - Observer (Java Edition):
 *     FACING = ctx.getPlayerLookDirection()
 *     => Mặt cảm biến quay ra xa người chơi, chấm đỏ đầu ra hướng về người chơi.
 * - Repeater / Comparator:
 *     HORIZONTAL_FACING = ctx.getHorizontalPlayerFacing().getOpposite()
 * - Hopper:
 *     FACING = ctx.getSide().getOpposite() (không thể hướng UP, tự chuyển về DOWN).
 */
public final class PlacementRotationSolver {

    public record PlacementSolution(
            Direction targetFacing,
            Direction requiredLookDirection,
            Direction clickedSide,
            float yaw,
            float pitch,
            Vec3d hitVec
    ) {}

    private PlacementRotationSolver() {}

    public static PlacementSolution solve(
            BlockPos targetPos,
            BlockState expectedState,
            ModConfig.PlacementMode mode
    ) {
        Block block = expectedState.getBlock();
        Direction targetFacing = extractFacing(expectedState);
        Direction requiredLook = targetFacing;
        Direction clickedSide = targetFacing.getOpposite();

        if (block instanceof PistonBlock
                || block instanceof DispenserBlock) {
            requiredLook = targetFacing.getOpposite();
            clickedSide = targetFacing;
        } else if (block instanceof ObserverBlock) {
            requiredLook = targetFacing;
            clickedSide = targetFacing.getOpposite();
        } else if (block instanceof AbstractRedstoneGateBlock) {
            if (targetFacing.getAxis().isVertical()) {
                targetFacing = Direction.NORTH;
            }
            requiredLook = targetFacing.getOpposite();
            clickedSide = Direction.UP;
        } else if (block instanceof HopperBlock) {
            if (targetFacing == Direction.UP) {
                targetFacing = Direction.DOWN;
            }
            requiredLook = targetFacing;
            clickedSide = targetFacing;
        }

        float[] yawPitch = directionToYawPitch(requiredLook);
        double hitX = targetPos.getX() + 0.5;
        double hitY = targetPos.getY() + 0.5;
        double hitZ = targetPos.getZ() + 0.5;

        // Giao thức Carpet Accurate Block Placement (chỉ dành cho server/world có hỗ trợ Carpet)
        if (mode == ModConfig.PlacementMode.CARPET_ACCURATE && hasFacing(expectedState)) {
            hitX += 2.0 + 2.0 * targetFacing.getId();
        }

        return new PlacementSolution(
                targetFacing,
                requiredLook,
                clickedSide,
                yawPitch[0],
                yawPitch[1],
                new Vec3d(hitX, hitY, hitZ)
        );
    }

    public static float[] directionToYawPitch(Direction dir) {
        return switch (dir) {
            case SOUTH -> new float[]{0.0f, 0.0f};
            case WEST -> new float[]{90.0f, 0.0f};
            case NORTH -> new float[]{180.0f, 0.0f};
            case EAST -> new float[]{-90.0f, 0.0f};
            case DOWN -> new float[]{0.0f, 90.0f};
            case UP -> new float[]{0.0f, -90.0f};
        };
    }

    private static boolean hasFacing(BlockState state) {
        return state.contains(Properties.FACING)
                || state.contains(Properties.HORIZONTAL_FACING)
                || state.contains(Properties.HOPPER_FACING);
    }

    private static Direction extractFacing(BlockState state) {
        if (state.contains(Properties.FACING)) {
            return state.get(Properties.FACING);
        }
        if (state.contains(Properties.HORIZONTAL_FACING)) {
            return state.get(Properties.HORIZONTAL_FACING);
        }
        if (state.contains(Properties.HOPPER_FACING)) {
            return state.get(Properties.HOPPER_FACING);
        }
        return Direction.NORTH;
    }
}
