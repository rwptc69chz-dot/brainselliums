package dev.brainselium.module.modules;

import dev.brainselium.module.Category;
import dev.brainselium.module.Module;
import dev.brainselium.setting.NumberSetting;
import dev.brainselium.util.Projection;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public class ChestEspModule extends Module {
    private final NumberSetting range = add(new NumberSetting("Range", 24.0, 8.0, 48.0, 8.0));
    private final List<BlockPos> chests = new ArrayList<>();
    private int cooldown;

    public ChestEspModule() {
        super("Chest ESP", Category.RENDER);
    }

    @Override
    public void onEnable() {
        cooldown = 0;
        chests.clear();
    }

    @Override
    public void onDisable() {
        chests.clear();
    }

    @Override
    public void onTick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) {
            return;
        }
        if (cooldown-- > 0) {
            return;
        }
        cooldown = 20;

        chests.clear();
        int r = (int) range.getValue();
        BlockPos origin = client.player.getBlockPos();
        for (int x = -r; x <= r; x++) {
            for (int y = -r; y <= r; y++) {
                for (int z = -r; z <= r; z++) {
                    BlockPos pos = origin.add(x, y, z);
                    BlockState state = client.world.getBlockState(pos);
                    if (state.isOf(Blocks.CHEST) || state.isOf(Blocks.TRAPPED_CHEST)
                            || state.isOf(Blocks.ENDER_CHEST) || state.isOf(Blocks.BARREL)) {
                        chests.add(pos.toImmutable());
                    }
                }
            }
        }
    }

    @Override
    public void renderHud(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) {
            return;
        }
        double maxDistance = range.getValue() + 16.0;

        for (BlockPos pos : chests) {
            Vec3d center = Vec3d.ofCenter(pos);
            if (client.player.squaredDistanceTo(center) > maxDistance * maxDistance) {
                continue;
            }
            float[] point = Projection.project(context, center);
            if (point == null) {
                continue;
            }

            int half = Math.max(4, (int) (0.5f * point[2]));
            int x1 = (int) point[0] - half;
            int y1 = (int) point[1] - half;
            int size = half * 2;
            context.fill(x1, y1, x1 + size, y1 + size, 0x33FFC857);
            context.drawBorder(x1, y1, size, size, 0xFFFFC857);
        }
    }
}
