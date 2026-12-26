package dev.brainselium.module.modules;

import dev.brainselium.module.Category;
import dev.brainselium.module.Module;
import dev.brainselium.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;

public class FullbrightModule extends Module {
    private final NumberSetting level = add(new NumberSetting("Level", 8.0, 1.0, 10.0, 0.5));

    private double previousGamma = 0.5;
    private double applied = -1.0;

    public FullbrightModule() {
        super("Fullbright", Category.RENDER);
    }

    @Override
    public void onEnable() {
        previousGamma = MinecraftClient.getInstance().options.getGamma().getValue();
        applied = -1.0;
    }

    @Override
    public void onTick() {
        double target = level.getValue();
        if (target == applied) {
            return;
        }
        MinecraftClient.getInstance().options.getGamma().setValue(target);
        applied = target;
    }

    @Override
    public void onDisable() {
        MinecraftClient.getInstance().options.getGamma().setValue(previousGamma);
        applied = -1.0;
    }
}
