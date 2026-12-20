package com.autoprinter.schematic;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.registry.Registries;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.state.property.Property;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

import java.util.Map;
import java.util.Optional;

public record SchematicBlock(
        int relX,
        int relY,
        int relZ,
        String blockId,
        Map<String, String> properties
) {
    public BlockPos toWorldPos(BlockPos origin) {
        return origin.add(relX, relY, relZ);
    }

    public Block getBlock() {
        return Registries.BLOCK.get(Identifier.of(blockId));
    }

    public BlockState toBlockState() {
        Block block = getBlock();
        BlockState state = block.getDefaultState();
        if (properties == null || properties.isEmpty()) {
            return state;
        }
        for (Map.Entry<String, String> entry : properties.entrySet()) {
            Property<?> prop = block.getStateManager().getProperty(entry.getKey());
            if (prop != null) {
                state = applyProperty(state, prop, entry.getValue());
            }
        }
        return state;
    }

    public Optional<Direction> getTargetFacing() {
        BlockState state = toBlockState();
        if (state.contains(Properties.FACING)) {
            return Optional.of(state.get(Properties.FACING));
        }
        if (state.contains(Properties.HORIZONTAL_FACING)) {
            return Optional.of(state.get(Properties.HORIZONTAL_FACING));
        }
        if (state.contains(Properties.HOPPER_FACING)) {
            return Optional.of(state.get(Properties.HOPPER_FACING));
        }
        return Optional.empty();
    }

    private static <T extends Comparable<T>> BlockState applyProperty(
            BlockState state, Property<T> prop, String rawValue
    ) {
        return prop.parse(rawValue).map(val -> state.with(prop, val)).orElse(state);
    }

    public static boolean isOrientationMatch(BlockState actual, BlockState expected) {
        if (!actual.isOf(expected.getBlock())) return false;
        DirectionProperty[] facingProps = {
                Properties.FACING,
                Properties.HORIZONTAL_FACING,
                Properties.HOPPER_FACING
        };
        for (DirectionProperty prop : facingProps) {
            if (expected.contains(prop) && actual.contains(prop)) {
                if (expected.get(prop) != actual.get(prop)) {
                    return false;
                }
            }
        }
        return true;
    }
}
