package com.bottmc.client;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.Identifier;
import java.nio.file.*;

public final class Capes {
    public static final String[] NAMES = {"Off", "Aurora", "Lava", "Galaxy", "Matrix"};
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("bottcape.txt");
    public static int chosen;
    static {
        try { chosen = Math.floorMod(Integer.parseInt(Files.readString(FILE).trim()), NAMES.length); } catch (Exception ignored) {}
    }
    public static void choose(int n) {
        chosen = n;
        try { Files.writeString(FILE, "" + n); } catch (Exception ignored) {}
    }
    // one of six pictures, swapped to animate
    public static Identifier frame() {
        return Identifier.fromNamespaceAndPath("bottclient", "capes/" + NAMES[chosen].toLowerCase(java.util.Locale.ROOT) + (System.currentTimeMillis() / 140 % 6));
    }
}
