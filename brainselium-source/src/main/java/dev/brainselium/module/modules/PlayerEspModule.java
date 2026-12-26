package dev.brainselium.module.modules;

import dev.brainselium.module.Category;
import dev.brainselium.module.Module;
import dev.brainselium.setting.BooleanSetting;
import dev.brainselium.setting.NumberSetting;
import dev.brainselium.util.Projection;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.util.math.Vec3d;

public class PlayerEspModule extends Module {
    private final BooleanSetting names = add(new BooleanSetting("Names", true));
    private final NumberSetting range = add(new NumberSetting("Range", 64.0, 16.0, 256.0, 16.0));

    public PlayerEspModule() {
        super("Player ESP", Category.RENDER);
    }

    @Override
    public void renderHud(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) {
            return;
        }
        TextRenderer font = client.textRenderer;

        for (AbstractClientPlayerEntity player : client.world.getPlayers()) {
            if (player == client.player) {
                continue;
            }
            double distance = client.player.distanceTo(player);
            if (distance > range.getValue()) {
                continue;
            }

            Vec3d feet = player.getPos();
            float[] bottom = Projection.project(context, feet);
            float[] top = Projection.project(context, feet.add(0.0, player.getHeight(), 0.0));
            if (bottom == null || top == null) {
                continue;
            }

            float halfWidth = 0.35f * bottom[2];
            int x1 = (int) (bottom[0] - halfWidth);
            int x2 = (int) (bottom[0] + halfWidth);
            int y1 = (int) Math.min(top[1], bottom[1]);
            int y2 = (int) Math.max(top[1], bottom[1]);
            if (x2 - x1 < 6) {
                x1 -= 3;
                x2 += 3;
            }
            if (y2 - y1 < 6) {
                y2 = y1 + 6;
            }

            context.fill(x1, y1, x2, y2, 0x337C6BFF);
            context.drawBorder(x1, y1, x2 - x1, y2 - y1, 0xFF7C6BFF);

            if (names.isEnabled()) {
                String label = player.getName().getString() + " " + String.format("%.0fm", distance);
                int textX = (int) (bottom[0] - font.getWidth(label) / 2.0);
                context.drawTextWithShadow(font, label, textX, y1 - 10, 0xFFE2E2EC);
            }
        }
    }
}
