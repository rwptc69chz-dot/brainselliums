package dev.brainselium.gui;

import dev.brainselium.module.Category;
import dev.brainselium.module.Module;
import dev.brainselium.setting.BooleanSetting;
import dev.brainselium.setting.NumberSetting;
import dev.brainselium.setting.Setting;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

public class Panel {
    public static final int WIDTH = 132;
    public static final int HEADER = 20;
    public static final int ROW = 17;
    private static final int PAD = 8;
    private static final int SLIDER_X = PAD + 6;
    private static final int SLIDER_WIDTH = WIDTH - PAD * 2 - 12;

    private final Category category;
    private int x;
    private int y;
    private boolean expanded = true;

    private boolean dragging;
    private boolean moved;
    private double pressX;
    private double pressY;
    private int dragOffsetX;
    private int dragOffsetY;
    private NumberSetting activeSlider;

    public Panel(Category category, int x, int y) {
        this.category = category;
        this.x = x;
        this.y = y;
    }

    public Category getCategory() {
        return category;
    }

    public int getHeight(List<Module> modules) {
        if (!expanded) {
            return HEADER;
        }
        int height = HEADER;
        for (Module module : modules) {
            height += ROW;
            if (!module.isEnabled()) {
                continue;
            }
            for (Setting<?> ignored : module.getSettings()) {
                height += ROW;
            }
        }
        return height;
    }

    public void render(DrawContext context, int mouseX, int mouseY, List<Module> modules) {
        TextRenderer font = MinecraftClient.getInstance().textRenderer;
        int height = getHeight(modules);

        context.fill(x, y, x + WIDTH, y + height, 0xE80E0E15);
        context.fill(x, y, x + WIDTH, y + HEADER, expanded ? 0xFF7C6BFF : 0xFF1A1A24);
        context.drawTextWithShadow(font, category.getDisplayName(), x + PAD, y + 6, 0xFFFFFFFF);
        context.drawTextWithShadow(font, expanded ? "-" : "+", x + WIDTH - PAD - 4, y + 6, 0xFFFFFFFF);

        if (!expanded) {
            return;
        }

        int rowY = y + HEADER;
        for (Module module : modules) {
            if (inside(mouseX, mouseY, x + 1, rowY, WIDTH - 2, ROW)) {
                context.fill(x + 1, rowY, x + WIDTH - 1, rowY + ROW, 0x14FFFFFF);
            }
            context.drawTextWithShadow(font, module.getName(), x + PAD, rowY + 5,
                    module.isEnabled() ? 0xFF9C8CFF : 0xFF8E8EA0);

            int dotX = x + WIDTH - PAD - 5;
            context.fill(dotX, rowY + 6, dotX + 5, rowY + 11,
                    module.isEnabled() ? 0xFF7C6BFF : 0xFF34343F);
            rowY += ROW;

            if (!module.isEnabled()) {
                continue;
            }

            for (Setting<?> setting : module.getSettings()) {
                if (setting instanceof BooleanSetting bool) {
                    context.drawTextWithShadow(font, bool.getName(), x + SLIDER_X, rowY + 5, 0xFFB0B0C0);
                    int boxX = x + WIDTH - PAD - 7;
                    context.fill(boxX, rowY + 5, boxX + 7, rowY + 12,
                            bool.isEnabled() ? 0xFF7C6BFF : 0xFF34343F);
                } else if (setting instanceof NumberSetting number) {
                    context.drawTextWithShadow(font, number.getName(), x + SLIDER_X, rowY + 4, 0xFFB0B0C0);
                    String value = String.format("%.1f", number.getValue());
                    context.drawTextWithShadow(font, value, x + WIDTH - PAD - font.getWidth(value),
                            rowY + 4, 0xFF8E8EA0);
                    int barX = x + SLIDER_X;
                    int barY = rowY + 13;
                    context.fill(barX, barY, barX + SLIDER_WIDTH, barY + 2, 0xFF34343F);
                    context.fill(barX, barY, barX + (int) (SLIDER_WIDTH * number.getRatio()), barY + 2,
                            0xFF7C6BFF);
                }
                rowY += ROW;
            }
        }
    }

    public boolean mouseClicked(double mouseX, double mouseY, int button, List<Module> modules) {
        if (inside(mouseX, mouseY, x, y, WIDTH, HEADER)) {
            if (button == 0) {
                dragging = true;
                moved = false;
                pressX = mouseX;
                pressY = mouseY;
                dragOffsetX = (int) mouseX - x;
                dragOffsetY = (int) mouseY - y;
            } else if (button == 1) {
                expanded = !expanded;
            }
            return true;
        }
        return clickBody(mouseX, mouseY, button, modules);
    }

    private boolean clickBody(double mouseX, double mouseY, int button, List<Module> modules) {
        if (!expanded) {
            return false;
        }

        int rowY = y + HEADER;
        for (Module module : modules) {
            if (inside(mouseX, mouseY, x, rowY, WIDTH, ROW)) {
                if (button == 0) {
                    module.toggle();
                }
                return true;
            }
            rowY += ROW;

            if (!module.isEnabled()) {
                continue;
            }

            for (Setting<?> setting : module.getSettings()) {
                if (inside(mouseX, mouseY, x, rowY, WIDTH, ROW)) {
                    if (button != 0) {
                        return true;
                    }
                    if (setting instanceof BooleanSetting bool) {
                        bool.toggle();
                    } else if (setting instanceof NumberSetting number) {
                        activeSlider = number;
                        number.setFromRatio((mouseX - (x + SLIDER_X)) / (double) SLIDER_WIDTH);
                    }
                    return true;
                }
                rowY += ROW;
            }
        }
        return false;
    }

    public void mouseDragged(double mouseX, double mouseY, int button) {
        if (dragging) {
            if (Math.abs(mouseX - pressX) > 3 || Math.abs(mouseY - pressY) > 3) {
                moved = true;
            }
            x = (int) mouseX - dragOffsetX;
            y = (int) mouseY - dragOffsetY;
        } else if (activeSlider != null) {
            activeSlider.setFromRatio((mouseX - (x + SLIDER_X)) / (double) SLIDER_WIDTH);
        }
    }

    public void mouseReleased(double mouseX, double mouseY, int button) {
        if (dragging && !moved) {
            expanded = !expanded;
        }
        dragging = false;
        activeSlider = null;
    }

    private boolean inside(double mouseX, double mouseY, int rx, int ry, int width, int height) {
        return mouseX >= rx && mouseX <= rx + width && mouseY >= ry && mouseY <= ry + height;
    }
}
