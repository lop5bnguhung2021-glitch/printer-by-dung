package com.autoprinter.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class ModConfig {
    public enum PlacementMode {
        VANILLA_LOOK,
        CARPET_ACCURATE
    }

    public boolean autoBuildEnabled = true;
    public boolean renderGhost = true;
    public boolean showFacingArrows = true;
    public double buildRadius = 3.0;
    public int placeDelayTicks = 4;
    public int blocksPerTick = 1;
    public boolean layerByLayer = true;
    public boolean autoSwapHotbar = true;
    public boolean checkInventory = true;
    public boolean requireSneak = true;
    public PlacementMode placementMode = PlacementMode.VANILLA_LOOK;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH =
            FabricLoader.getInstance().getConfigDir().resolve("autoprinter/config.json");

    public static ModConfig load() {
        try {
            if (Files.exists(CONFIG_PATH)) {
                return GSON.fromJson(Files.readString(CONFIG_PATH), ModConfig.class);
            }
        } catch (IOException ignored) {
        }
        ModConfig cfg = new ModConfig();
        cfg.save();
        return cfg;
    }

    public void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            Files.writeString(CONFIG_PATH, GSON.toJson(this));
        } catch (IOException ignored) {
        }
    }
}
