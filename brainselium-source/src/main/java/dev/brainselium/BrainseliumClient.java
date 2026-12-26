package dev.brainselium;

import dev.brainselium.gui.ClickGuiScreen;
import dev.brainselium.module.ModuleManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class BrainseliumClient implements ClientModInitializer {
    public static final String NAME = "Brainselium";
    public static final String VERSION = "1.0.0";

    public static ModuleManager modules;

    private static KeyBinding clickGuiKey;

    @Override
    public void onInitializeClient() {
        modules = new ModuleManager();

        clickGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.brainselium.clickgui",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "key.categories.brainselium"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (clickGuiKey.wasPressed()) {
                client.setScreen(new ClickGuiScreen());
            }
            modules.onTick();
        });

        HudRenderCallback.EVENT.register((context, tickCounter) -> modules.renderHud(context));
    }
}
