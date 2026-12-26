package dev.brainselium.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.Vec3d;

public final class Projection {
    private Projection() {
    }

    /**
     * Projects a world position onto the screen.
     * Returns {x, y, scale} where scale converts world size to pixels, or null when behind the camera.
     */
    public static float[] project(DrawContext context, Vec3d pos) {
        MinecraftClient client = MinecraftClient.getInstance();
        Vec3d cam = client.gameRenderer.getCamera().getPos();
        double yaw = Math.toRadians(client.gameRenderer.getCamera().getYaw());
        double pitch = Math.toRadians(client.gameRenderer.getCamera().getPitch());
        double sinY = Math.sin(yaw);
        double cosY = Math.cos(yaw);
        double sinP = Math.sin(pitch);
        double cosP = Math.cos(pitch);

        double dx = pos.x - cam.x;
        double dy = pos.y - cam.y;
        double dz = pos.z - cam.z;

        // forward, right and up vectors of the camera
        double fx = -sinY * cosP;
        double fy = -sinP;
        double fz = cosY * cosP;
        double rx = cosY;
        double rz = sinY;
        double ux = -sinY * sinP;
        double uy = cosP;
        double uz = cosY * sinP;

        double depth = dx * fx + dy * fy + dz * fz;
        if (depth <= 0.05) {
            return null;
        }

        double right = dx * rx + dz * rz;
        double up = dx * ux + dy * uy + dz * uz;

        double fov = Math.toRadians(client.options.getFov().getValue());
        double width = context.getScaledWindowWidth();
        double height = context.getScaledWindowHeight();
        double focal = (height / 2.0) / Math.tan(fov / 2.0);

        float scale = (float) (focal / depth);
        float screenX = (float) (width / 2.0 + right * scale);
        float screenY = (float) (height / 2.0 - up * scale);
        return new float[]{screenX, screenY, scale};
    }
}
