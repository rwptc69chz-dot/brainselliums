package dev.brainselium.module.modules;

import dev.brainselium.module.Category;
import dev.brainselium.module.Module;
import dev.brainselium.setting.BooleanSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.BlockPos;

public class WatermarkModule extends Module {
    private final BooleanSetting fps = add(new BooleanSetting("FPS", true));
    private final BooleanSetting coords = add(new BooleanSetting("Coordinates", true));

    public WatermarkModule() {
        super("Watermark", Category.MISC);
    }

    @Override
    public void renderHud(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        TextRenderer font = client.textRenderer;

        int y = 6;
        context.drawTextWithShadow(font, "Brainselium", 6, y, 0xFF9C8CFF);
        y += 11;

        if (fps.isEnabled()) {
            context.drawTextWithShadow(font, client.getCurrentFps() + " fps", 6, y, 0xFFE2E2EC);
            y += 10;
        }

        if (coords.isEnabled() && client.player != null) {
            BlockPos pos = client.player.getBlockPos();
            String text = pos.getX() + " " + pos.getY() + " " + pos.getZ();
            context.drawTextWithShadow(font, text, 6, y, 0xFFE2E2EC);
        }
    }
}
