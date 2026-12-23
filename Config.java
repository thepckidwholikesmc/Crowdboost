package dev.crowd;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import java.nio.file.*;
import java.util.Properties;

/** Settings live in config/crowdboost.properties. Distances are in blocks. */
public final class Config {
    private static final Properties P = new Properties();
    static {
        P.setProperty("minPlayers", "15");
        P.setProperty("hideDistance", "32");
        P.setProperty("maxPlayers", "60");
        P.setProperty("armor", "20");
        P.setProperty("cape", "12");
        P.setProperty("heldItem", "20");
        P.setProperty("nameTag", "16");
        P.setProperty("particles", "24");
        Path file = FabricLoader.getInstance().getConfigDir().resolve("crowdboost.properties");
        try {
            if (Files.exists(file)) {
                try (var in = Files.newInputStream(file)) { P.load(in); }
            } else {
                try (var out = Files.newOutputStream(file)) { P.store(out, "Crowd Boost"); }
            }
        } catch (Exception e) {
            System.err.println("[crowdboost] config error: " + e);
        }
    }

    private static final java.util.Map<String, Integer> CACHE = new java.util.HashMap<>();

    public static int get(String key) {
        return CACHE.computeIfAbsent(key, k -> {
            try { return Integer.parseInt(P.getProperty(k).trim()); }
            catch (Exception e) { return 32; }
        });
    }

    public static boolean crowded() {
        var level = Minecraft.getInstance().level;
        return level != null && level.players().size() >= get("minPlayers");
    }

    public static boolean far(double distanceSq, String key) {
        double d = get(key);
        return crowded() && distanceSq > d * d;
    }

    public static boolean farPlayer(EntityRenderState state, String key) {
        return state instanceof AvatarRenderState && far(state.distanceToCameraSq, key);
    }
}
