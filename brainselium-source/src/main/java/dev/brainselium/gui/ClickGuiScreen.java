package dev.brainselium.gui;

import dev.brainselium.BrainseliumClient;
import dev.brainselium.module.Category;
import dev.brainselium.module.Module;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class ClickGuiScreen extends Screen {
    private final List<Panel> panels = new ArrayList<>();

    public ClickGuiScreen() {
        super(Text.literal(BrainseliumClient.NAME));
    }

    @Override
    protected void init() {
        panels.clear();
        int panelX = 24;
        for (Category category : Category.values()) {
            panels.add(new Panel(category, panelX, 48));
            panelX += Panel.WIDTH + 12;
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0xB80B0B11);
        context.drawTextWithShadow(this.textRenderer,
                BrainseliumClient.NAME + " " + BrainseliumClient.VERSION, 8, 8, 0xFF9C8CFF);
        context.drawTextWithShadow(this.textRenderer, "Right Shift to close", 8, 20, 0xFF6E6E80);

        for (Panel panel : panels) {
            panel.render(context, mouseX, mouseY, modulesOf(panel));
        }
    }

    private List<Module> modulesOf(Panel panel) {
        return BrainseliumClient.modules.getModules(panel.getCategory());
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        for (Panel panel : panels) {
            if (panel.mouseClicked(mouseX, mouseY, button, modulesOf(panel))) {
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        for (Panel panel : panels) {
            panel.mouseDragged(mouseX, mouseY, button);
        }
        return true;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        for (Panel panel : panels) {
            panel.mouseReleased(mouseX, mouseY, button);
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
