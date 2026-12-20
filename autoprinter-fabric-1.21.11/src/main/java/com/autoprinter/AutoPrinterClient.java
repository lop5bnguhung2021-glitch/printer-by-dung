package com.autoprinter;

import com.autoprinter.command.AutoPrinterCommand;
import com.autoprinter.config.ModConfig;
import com.autoprinter.placement.ProximityAutoBuilder;
import com.autoprinter.render.GhostRenderer;
import com.autoprinter.schematic.SchematicData;
import com.autoprinter.screen.AutoPrinterScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class AutoPrinterClient implements ClientModInitializer {
    public static final String MOD_ID = "autoprinter";
    public static ModConfig CONFIG;
    public static SchematicData ACTIVE_SCHEMATIC;
    private static final ProximityAutoBuilder AUTO_BUILDER = new ProximityAutoBuilder();
    private static final KeyBinding.Category KEY_CATEGORY =
            KeyBinding.Category.create(Identifier.of(MOD_ID, "main"));

    private KeyBinding openMenuKey;
    private KeyBinding toggleAutoKey;
    private KeyBinding toggleGhostKey;

    @Override
    public void onInitializeClient() {
        CONFIG = ModConfig.load();

        // Mặc định nhấn Shift phải (Right Shift) để mở menu Auto Printer
        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.autoprinter.open_menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                KEY_CATEGORY
        ));
        toggleAutoKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.autoprinter.toggle_auto",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_B,
                KEY_CATEGORY
        ));
        toggleGhostKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.autoprinter.toggle_ghost",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_G,
                KEY_CATEGORY
        ));

        AutoPrinterCommand.register();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.wasPressed()) {
                client.setScreen(new AutoPrinterScreen(CONFIG));
            }
            while (toggleAutoKey.wasPressed()) {
                CONFIG.autoBuildEnabled = !CONFIG.autoBuildEnabled;
                CONFIG.save();
                if (client.player != null) {
                    client.player.sendMessage(Text.literal(
                            "§c[Auto Printer]§r Tự đặt block: " +
                            (CONFIG.autoBuildEnabled ? "§aBẬT" : "§eTẮT")
                    ), true);
                }
            }
            while (toggleGhostKey.wasPressed()) {
                CONFIG.renderGhost = !CONFIG.renderGhost;
                CONFIG.save();
            }
            AUTO_BUILDER.tick(client, ACTIVE_SCHEMATIC, CONFIG);
        });

        WorldRenderEvents.AFTER_TRANSLUCENT.register(context -> {
            if (CONFIG.renderGhost && ACTIVE_SCHEMATIC != null) {
                GhostRenderer.render(context, ACTIVE_SCHEMATIC, CONFIG);
            }
        });
    }
}
