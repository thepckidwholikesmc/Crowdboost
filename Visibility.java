package dev.crowd;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/** Decides which players are drawn. F8 toggles showing everyone. */
public final class Visibility {
    private static boolean showAll, keyWasDown;
    private static long lastUpdate;
    private static double limitSq;

    public static boolean hide(double distanceSq, double cx, double cy, double cz) {
        var mc = Minecraft.getInstance();
        boolean down = mc.screen == null && InputConstants.isKeyDown(mc.getWindow(), GLFW.GLFW_KEY_F8);
        if (down && !keyWasDown) {
            showAll = !showAll;
            mc.player.displayClientMessage(Component.literal(
                    showAll ? "Showing all players" : "Hiding far players"), true);
        }
        keyWasDown = down;
        if (showAll) return false;

        long now = System.nanoTime();
        if (now - lastUpdate > 200_000_000L) {   // recompute 5 times a second
            lastUpdate = now;
            double range = Config.get("hideDistance");
            limitSq = range * range;
            double[] d = mc.level.players().stream()
                    .filter(p -> p != mc.player)
                    .mapToDouble(p -> p.distanceToSqr(cx, cy, cz))
                    .sorted().toArray();
            int max = Math.max(1, Config.get("maxPlayers"));
            if (d.length > max) limitSq = Math.min(limitSq, d[max - 1]);
        }
        return distanceSq > limitSq;
    }
}
