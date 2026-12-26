package dev.brainselium.module.modules;

import dev.brainselium.module.Category;
import dev.brainselium.module.Module;
import dev.brainselium.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerAbilities;

public class FlightModule extends Module {
    private final NumberSetting speed = add(new NumberSetting("Speed", 0.1, 0.05, 0.5, 0.05));

    private boolean previousAllowFlying;
    private boolean previousFlying;

    public FlightModule() {
        super("Flight", Category.MOVEMENT);
    }

    @Override
    public void onEnable() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) {
            return;
        }
        PlayerAbilities abilities = client.player.getAbilities();
        previousAllowFlying = abilities.allowFlying;
        previousFlying = abilities.flying;
    }

    @Override
    public void onTick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) {
            return;
        }
        PlayerAbilities abilities = client.player.getAbilities();
        if (!abilities.allowFlying) {
            abilities.allowFlying = true;
            client.player.sendAbilitiesUpdate();
        }
        abilities.setFlySpeed((float) speed.getValue());
    }

    @Override
    public void onDisable() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) {
            return;
        }
        PlayerAbilities abilities = client.player.getAbilities();
        abilities.allowFlying = previousAllowFlying;
        abilities.flying = previousAllowFlying && previousFlying;
        abilities.setFlySpeed(0.05f);
        client.player.sendAbilitiesUpdate();
    }
}
