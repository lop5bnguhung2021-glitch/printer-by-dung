package com.autoprinter.screen;

import com.autoprinter.config.ModConfig;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/**
 * Menu cấu hình Auto Printer mở trong game bằng phím Shift phải (Right Shift).
 */
public class AutoPrinterScreen extends Screen {
    private final ModConfig config;

    public AutoPrinterScreen(ModConfig config) {
        super(Text.literal("Auto Printer — Cài đặt"));
        this.config = config;
    }

    @Override
    protected void init() {
        super.init();

        int centerX = this.width / 2;
        int startY = Math.max(38, this.height / 2 - 122);
        int colW = 152;
        int gap = 8;
        int leftX = centerX - colW - gap / 2;
        int rightX = centerX + gap / 2;
        int rowH = 24;

        // Hàng 1: Bật/tắt Auto Printer & Hologram
        this.addDrawableChild(ButtonWidget.builder(
                toggleLabel("Auto Printer", config.autoBuildEnabled),
                btn -> {
                    config.autoBuildEnabled = !config.autoBuildEnabled;
                    config.save();
                    btn.setMessage(toggleLabel("Auto Printer", config.autoBuildEnabled));
                }
        ).dimensions(leftX, startY, colW, 20).build());

        this.addDrawableChild(ButtonWidget.builder(
                toggleLabel("Hologram", config.renderGhost),
                btn -> {
                    config.renderGhost = !config.renderGhost;
                    config.save();
                    btn.setMessage(toggleLabel("Hologram", config.renderGhost));
                }
        ).dimensions(rightX, startY, colW, 20).build());

        // Hàng 2: Mũi tên hướng & Xây từng lớp
        this.addDrawableChild(ButtonWidget.builder(
                toggleLabel("Mũi tên hướng", config.showFacingArrows),
                btn -> {
                    config.showFacingArrows = !config.showFacingArrows;
                    config.save();
                    btn.setMessage(toggleLabel("Mũi tên hướng", config.showFacingArrows));
                }
        ).dimensions(leftX, startY + rowH, colW, 20).build());

        this.addDrawableChild(ButtonWidget.builder(
                toggleLabel("Từng lớp", config.layerByLayer),
                btn -> {
                    config.layerByLayer = !config.layerByLayer;
                    config.save();
                    btn.setMessage(toggleLabel("Từng lớp", config.layerByLayer));
                }
        ).dimensions(rightX, startY + rowH, colW, 20).build());

        // Hàng 3: Tự đổi hotbar & Kiểm tra túi đồ
        this.addDrawableChild(ButtonWidget.builder(
                toggleLabel("Đổi hotbar", config.autoSwapHotbar),
                btn -> {
                    config.autoSwapHotbar = !config.autoSwapHotbar;
                    config.save();
                    btn.setMessage(toggleLabel("Đổi hotbar", config.autoSwapHotbar));
                }
        ).dimensions(leftX, startY + rowH * 2, colW, 20).build());

        this.addDrawableChild(ButtonWidget.builder(
                toggleLabel("Kiểm tra túi", config.checkInventory),
                btn -> {
                    config.checkInventory = !config.checkInventory;
                    config.save();
                    btn.setMessage(toggleLabel("Kiểm tra túi", config.checkInventory));
                }
        ).dimensions(rightX, startY + rowH * 2, colW, 20).build());

        // Hàng 4: Yêu cầu ngồi (Shift) khi tự đặt (full width)
        this.addDrawableChild(ButtonWidget.builder(
                toggleLabel("Chỉ đặt khi ngồi (Shift)", config.requireSneak),
                btn -> {
                    config.requireSneak = !config.requireSneak;
                    config.save();
                    btn.setMessage(toggleLabel("Chỉ đặt khi ngồi (Shift)", config.requireSneak));
                }
        ).dimensions(leftX, startY + rowH * 3, colW * 2 + gap, 20).build());

        // Hàng 5: Chế độ đặt (full width)
        this.addDrawableChild(ButtonWidget.builder(
                modeLabel(),
                btn -> {
                    config.placementMode = config.placementMode == ModConfig.PlacementMode.CARPET_ACCURATE
                            ? ModConfig.PlacementMode.VANILLA_LOOK
                            : ModConfig.PlacementMode.CARPET_ACCURATE;
                    config.save();
                    btn.setMessage(modeLabel());
                }
        ).dimensions(leftX, startY + rowH * 4, colW * 2 + gap, 20).build());

        // Hàng 6: Chỉnh bán kính (1.0 - 6.0 block)
        ButtonWidget radiusLabelBtn = ButtonWidget.builder(
                Text.literal(String.format("Bán kính: %.1f block", config.buildRadius)),
                btn -> {}
        ).dimensions(leftX + 36, startY + rowH * 5, colW * 2 + gap - 72, 20).build();
        radiusLabelBtn.active = false;
        this.addDrawableChild(radiusLabelBtn);

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("-"),
                btn -> {
                    config.buildRadius = Math.max(1.0, Math.round((config.buildRadius - 0.5) * 10.0) / 10.0);
                    config.save();
                    radiusLabelBtn.setMessage(Text.literal(String.format("Bán kính: %.1f block", config.buildRadius)));
                }
        ).dimensions(leftX, startY + rowH * 5, 32, 20).build());

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("+"),
                btn -> {
                    config.buildRadius = Math.min(6.0, Math.round((config.buildRadius + 0.5) * 10.0) / 10.0);
                    config.save();
                    radiusLabelBtn.setMessage(Text.literal(String.format("Bán kính: %.1f block", config.buildRadius)));
                }
        ).dimensions(rightX + colW - 32, startY + rowH * 5, 32, 20).build());

        // Hàng 7: Chỉnh độ trễ đặt block (tick)
        ButtonWidget delayLabelBtn = ButtonWidget.builder(
                Text.literal("Độ trễ: " + config.placeDelayTicks + " tick"),
                btn -> {}
        ).dimensions(leftX + 36, startY + rowH * 6, colW * 2 + gap - 72, 20).build();
        delayLabelBtn.active = false;
        this.addDrawableChild(delayLabelBtn);

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("-"),
                btn -> {
                    config.placeDelayTicks = Math.max(1, config.placeDelayTicks - 1);
                    config.save();
                    delayLabelBtn.setMessage(Text.literal("Độ trễ: " + config.placeDelayTicks + " tick"));
                }
        ).dimensions(leftX, startY + rowH * 6, 32, 20).build());

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("+"),
                btn -> {
                    config.placeDelayTicks = Math.min(20, config.placeDelayTicks + 1);
                    config.save();
                    delayLabelBtn.setMessage(Text.literal("Độ trễ: " + config.placeDelayTicks + " tick"));
                }
        ).dimensions(rightX + colW - 32, startY + rowH * 6, 32, 20).build());

        // Hàng 8: Nút Đóng
        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Xong"),
                btn -> this.close()
        ).dimensions(centerX - 60, startY + rowH * 7 + 10, 120, 20).build());
    }

    private Text toggleLabel(String name, boolean enabled) {
        return Text.literal(name + ": " + (enabled ? "§aBẬT" : "§cTẮT"));
    }

    private Text modeLabel() {
        String label = config.placementMode == ModConfig.PlacementMode.CARPET_ACCURATE
                ? "Carpet Accurate Placement"
                : "Hướng nhìn thường (Vanilla)";
        return Text.literal("Chế độ đặt: " + label);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(
                this.textRenderer,
                this.title,
                this.width / 2,
                Math.max(18, this.height / 2 - 134),
                0xFFFFFF
        );
        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.literal("§7Nhấn Shift phải hoặc ESC để đóng · Dùng trong singleplayer / server cho phép"),
                this.width / 2,
                Math.min(this.height - 16, this.height / 2 + 82),
                0xCCCCCC
        );
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return true;
    }
}
