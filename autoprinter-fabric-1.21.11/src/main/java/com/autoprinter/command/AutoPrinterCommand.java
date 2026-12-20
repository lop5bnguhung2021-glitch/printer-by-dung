package com.autoprinter.command;

import com.autoprinter.AutoPrinterClient;
import com.autoprinter.config.ModConfig;
import com.autoprinter.schematic.SchematicData;
import com.autoprinter.screen.AutoPrinterScreen;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

import java.nio.file.Path;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

public class AutoPrinterCommand {
    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(literal("autoprinter")
                        .then(literal("menu")
                                .executes(ctx -> {
                                    MinecraftClient client = MinecraftClient.getInstance();
                                    client.execute(() -> client.setScreen(new AutoPrinterScreen(AutoPrinterClient.CONFIG)));
                                    return 1;
                                }))
                        .then(literal("load")
                                .then(argument("file", StringArgumentType.string())
                                        .executes(ctx -> {
                                            String fileName = StringArgumentType.getString(ctx, "file");
                                            Path dir = FabricLoader.getInstance()
                                                    .getConfigDir()
                                                    .resolve("autoprinter/schematics");
                                            Path file = dir.resolve(fileName);
                                            BlockPos origin = ctx.getSource().getPlayer().getBlockPos();
                                            try {
                                                SchematicData data = fileName.endsWith(".schem")
                                                        ? SchematicData.loadFromSpongeSchem(file, origin)
                                                        : SchematicData.loadFromJson(file, origin);
                                                AutoPrinterClient.ACTIVE_SCHEMATIC = data;
                                                ctx.getSource().sendFeedback(Text.literal(
                                                        "§a[Auto Printer]§r Đã tải " + data.getName()
                                                                + " (" + data.getBlocks().size() + " block)"
                                                ));
                                            } catch (Exception e) {
                                                ctx.getSource().sendError(Text.literal(
                                                        "Không đọc được schematic: " + e.getMessage()
                                                ));
                                            }
                                            return 1;
                                        })))
                        .then(literal("radius")
                                .then(argument("blocks", DoubleArgumentType.doubleArg(1.0, 6.0))
                                        .executes(ctx -> {
                                            double r = DoubleArgumentType.getDouble(ctx, "blocks");
                                            AutoPrinterClient.CONFIG.buildRadius = r;
                                            AutoPrinterClient.CONFIG.save();
                                            ctx.getSource().sendFeedback(Text.literal(
                                                    "§a[Auto Printer]§r Bán kính tự xây: " + r + " block"
                                            ));
                                            return 1;
                                        })))
                        .then(literal("mode")
                                .then(argument("type", StringArgumentType.word())
                                        .executes(ctx -> {
                                            String t = StringArgumentType.getString(ctx, "type");
                                            AutoPrinterClient.CONFIG.placementMode =
                                                    "carpet".equalsIgnoreCase(t)
                                                            ? ModConfig.PlacementMode.CARPET_ACCURATE
                                                            : ModConfig.PlacementMode.VANILLA_LOOK;
                                            AutoPrinterClient.CONFIG.save();
                                            ctx.getSource().sendFeedback(Text.literal(
                                                    "§a[Auto Printer]§r Chế độ đặt: "
                                                            + AutoPrinterClient.CONFIG.placementMode
                                            ));
                                            return 1;
                                        })))
                )
        );
    }
}
