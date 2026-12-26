package dev.brainselium.module;

import dev.brainselium.module.modules.ChestEspModule;
import dev.brainselium.module.modules.FlightModule;
import dev.brainselium.module.modules.FullbrightModule;
import dev.brainselium.module.modules.PlayerEspModule;
import dev.brainselium.module.modules.SprintModule;
import dev.brainselium.module.modules.WatermarkModule;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public class ModuleManager {
    private final List<Module> modules = new ArrayList<>();

    public ModuleManager() {
        modules.add(new SprintModule());
        modules.add(new FlightModule());
        modules.add(new FullbrightModule());
        modules.add(new PlayerEspModule());
        modules.add(new ChestEspModule());
        modules.add(new WatermarkModule());
    }

    public List<Module> getModules() {
        return modules;
    }

    public List<Module> getModules(Category category) {
        List<Module> filtered = new ArrayList<>();
        for (Module module : modules) {
            if (module.getCategory() == category) {
                filtered.add(module);
            }
        }
        return filtered;
    }

    public void onTick() {
        if (MinecraftClient.getInstance().player == null) {
            return;
        }
        for (Module module : modules) {
            if (module.isEnabled()) {
                module.onTick();
            }
        }
    }

    public void renderHud(DrawContext context) {
        for (Module module : modules) {
            if (module.isEnabled()) {
                module.renderHud(context);
            }
        }
    }
}
