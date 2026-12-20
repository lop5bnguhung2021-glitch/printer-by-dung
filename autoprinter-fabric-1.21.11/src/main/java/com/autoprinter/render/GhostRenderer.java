package com.autoprinter.render;

import com.autoprinter.config.ModConfig;
import com.autoprinter.schematic.SchematicBlock;
import com.autoprinter.schematic.SchematicData;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexRendering;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

import java.util.Optional;

public final class GhostRenderer {
    private GhostRenderer() {}

    public static void render(WorldRenderContext ctx, SchematicData data, ModConfig config) {
        if (ctx.world() == null || ctx.consumers() == null) return;
        MatrixStack matrices = ctx.matrixStack();
        Vec3d cam = ctx.camera().getPos();
        VertexConsumer lineConsumer = ctx.consumers().getBuffer(RenderLayer.getLines());

        matrices.push();
        matrices.translate(-cam.x, -cam.y, -cam.z);

        for (SchematicBlock sb : data.getBlocks()) {
            BlockPos pos = sb.toWorldPos(data.getOrigin());
            BlockState actual = ctx.world().getBlockState(pos);
            BlockState expected = sb.toBlockState();

            if (SchematicBlock.isOrientationMatch(actual, expected)) continue;

            double dist = cam.distanceTo(pos.toCenterPos());
            if (dist > 32.0) continue;

            boolean inRange = dist <= config.buildRadius;
            float r = inRange ? 0.14f : 0.15f;
            float g = inRange ? 0.72f : 0.39f;
            float b = inRange ? 0.38f : 0.92f;

            // Khung hộp viền hologram (xanh lá khi nằm trong phạm vi 3.0 block)
            VertexRendering.drawBox(
                    matrices,
                    lineConsumer,
                    new Box(pos).contract(0.02),
                    r, g, b, 0.85f
            );

            // Vẽ mũi tên chỉ hướng đối với Piston / Observer / Dispenser / Repeater
            if (config.showFacingArrows) {
                Optional<Direction> facingOpt = sb.getTargetFacing();
                if (facingOpt.isPresent()) {
                    drawFacingArrow(matrices, lineConsumer, pos, facingOpt.get(), r, g, b);
                }
            }
        }
        matrices.pop();
    }

    private static void drawFacingArrow(
            MatrixStack matrices,
            VertexConsumer consumer,
            BlockPos pos,
            Direction dir,
            float r, float g, float b
    ) {
        float cx = pos.getX() + 0.5f;
        float cy = pos.getY() + 0.5f;
        float cz = pos.getZ() + 0.5f;
        float tx = cx + dir.getOffsetX() * 0.48f;
        float ty = cy + dir.getOffsetY() * 0.48f;
        float tz = cz + dir.getOffsetZ() * 0.48f;

        MatrixStack.Entry entry = matrices.peek();
        consumer.vertex(entry, cx, cy, cz).color(r, g, b, 1.0f).normal(entry, 0, 1, 0);
        consumer.vertex(entry, tx, ty, tz).color(r, g, b, 1.0f).normal(entry, 0, 1, 0);
    }
}
