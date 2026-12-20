package com.autoprinter.schematic;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtSizeTracker;
import net.minecraft.util.math.BlockPos;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SchematicData {
    private final String name;
    private final List<SchematicBlock> blocks;
    private BlockPos origin;

    public SchematicData(String name, BlockPos origin, List<SchematicBlock> blocks) {
        this.name = name;
        this.origin = origin;
        this.blocks = blocks;
    }

    public String getName() { return name; }
    public BlockPos getOrigin() { return origin; }
    public void setOrigin(BlockPos origin) { this.origin = origin; }
    public List<SchematicBlock> getBlocks() { return blocks; }

    /**
     * Đọc file schematic JSON do Auto Printer xuất ra (.json).
     * Đặt file vào thư mục .minecraft/config/autoprinter/schematics/
     */
    public static SchematicData loadFromJson(Path file, BlockPos origin) throws IOException {
        JsonObject root = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
        String name = root.has("name") ? root.get("name").getAsString() : file.getFileName().toString();
        JsonArray arr = root.getAsJsonArray("blocks");
        List<SchematicBlock> list = new ArrayList<>();

        for (JsonElement el : arr) {
            JsonObject obj = el.getAsJsonObject();
            int x = obj.get("x").getAsInt();
            int y = obj.get("y").getAsInt();
            int z = obj.get("z").getAsInt();
            String blockId = obj.get("block").getAsString();
            Map<String, String> props = new HashMap<>();
            if (obj.has("properties") && obj.get("properties").isJsonObject()) {
                for (Map.Entry<String, JsonElement> e : obj.getAsJsonObject("properties").entrySet()) {
                    props.put(e.getKey(), e.getValue().getAsString());
                }
            }
            list.add(new SchematicBlock(x, y, z, blockId, props));
        }
        return new SchematicData(name, origin, list);
    }

    /**
     * Đọc file Sponge Schematic (.schem) nén GZIP NBT (1.21.11).
     */
    public static SchematicData loadFromSpongeSchem(Path file, BlockPos origin) throws IOException {
        NbtCompound root = NbtIo.readCompressed(file, NbtSizeTracker.ofUnlimitedBytes());
        root = root.getCompound("Schematic").orElse(root);
        int width = root.getShort("Width").orElse((short) 0);
        int height = root.getShort("Height").orElse((short) 0);
        int length = root.getShort("Length").orElse((short) 0);

        NbtCompound paletteNbt = root.getCompound("Palette").orElseGet(NbtCompound::new);
        Map<Integer, String> palette = new HashMap<>();
        for (String key : paletteNbt.getKeys()) {
            palette.put(paletteNbt.getInt(key).orElse(0), key);
        }

        byte[] blockData = root.getByteArray("BlockData").orElse(new byte[0]);
        List<SchematicBlock> blocks = new ArrayList<>();
        int index = 0;

        for (int y = 0; y < height; y++) {
            for (int z = 0; z < length; z++) {
                for (int x = 0; x < width; x++) {
                    if (index >= blockData.length) break;
                    int value = 0;
                    int varintLength = 0;
                    while (true) {
                        byte current = blockData[index++];
                        value |= (current & 127) << (varintLength * 7);
                        varintLength++;
                        if ((current & 128) != 128) break;
                    }
                    String rawState = palette.get(value);
                    if (rawState == null || rawState.startsWith("minecraft:air")) continue;
                    blocks.add(parseRawBlockState(x, y, z, rawState));
                }
            }
        }
        return new SchematicData(file.getFileName().toString(), origin, blocks);
    }

    private static SchematicBlock parseRawBlockState(int x, int y, int z, String raw) {
        int bracket = raw.indexOf('[');
        if (bracket < 0) {
            return new SchematicBlock(x, y, z, raw, Map.of());
        }
        String blockId = raw.substring(0, bracket);
        String inside = raw.substring(bracket + 1, raw.length() - 1);
        Map<String, String> props = new HashMap<>();
        for (String pair : inside.split(",")) {
            String[] kv = pair.split("=");
            if (kv.length == 2) {
                props.put(kv[0].trim(), kv[1].trim());
            }
        }
        return new SchematicBlock(x, y, z, blockId, props);
    }
}
