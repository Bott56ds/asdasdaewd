package com.bottmc.client;
import net.minecraft.client.gui.GuiGraphicsExtractor;

// 200 animated themes: 40 colours, each in 5 moving styles
public final class Patterns {
    private static final String[] C = "Ruby Scarlet Coral Ember Amber Gold Honey Citrus Lime Meadow Jade Emerald Mint Teal Lagoon Aqua Cyan Sky Azure Cobalt Sapphire Navy Indigo Violet Grape Plum Orchid Magenta Fuchsia Rose Blush Wine Rust Copper Cocoa Moss Glacier Slate Dusk Neon".split(" ");
    private static final String[] P = {"Stars", "Waves", "Grid", "Stripes", "Bubbles"};

    public static String name(int k) { return C[k / 5] + " " + P[k % 5]; }

    private static int rgb(float h, float s, float v) { return 0xFF000000 | java.awt.Color.HSBtoRGB(h, s, v); }

    public static void draw(GuiGraphicsExtractor g, int x, int y, int w, int h, int k) {
        float hue = (k / 5) / 40f, tone = k / 5 >= 32 ? 0.55f : 0.85f;
        long t = System.currentTimeMillis();
        for (int i = 0; i < h; i += 4) g.fill(x, y + i, x + w, y + Math.min(h, i + 4), rgb(hue + i * 0.12f / h, tone, 0.12f + 0.2f * i / h));
        int ink = rgb(hue + 0.08f, 0.55f, 1f) & 0xFFFFFF;
        if (k % 5 == 0) for (int i = 0; i < 70; i++) {
            int a = (int) (90 + 80 * Math.sin(t / 300.0 + i));
            int px = x + i * 89 % (w - 2), py = y + i * 53 % (h - 2);
            g.fill(px, py, px + 1 + i % 2, py + 1 + i % 2, a << 24 | ink);
        }
        if (k % 5 == 1) for (int band = 0; band < 4; band++) for (int i = 0; i < w; i += 4) {
            int py = y + h * (band + 2) / 6 + (int) (Math.sin(i / 25.0 + t / 600.0 + band) * h / 14);
            g.fill(x + i, Math.max(y, py), x + Math.min(w, i + 4), y + h, 0x16000000 | ink);
        }
        if (k % 5 == 2) {
            int move = (int) (t / 90 % 20);
            for (int i = move; i < w; i += 20) g.fill(x + i, y, x + i + 1, y + h, 0x30000000 | ink);
            for (int i = move; i < h; i += 20) g.fill(x, y + i, x + w, y + i + 1, 0x30000000 | ink);
        }
        if (k % 5 == 3) for (int row = 0; row < h; row += 3)
            for (int i = -h + (int) (t / 60 % 36); i < w; i += 36) {
                int a = x + Math.max(0, i + row), b = x + Math.min(w, i + row + 12);
                if (b > a) g.fill(a, y + row, b, y + Math.min(h, row + 3), 0x1C000000 | ink);
            }
        if (k % 5 == 4) for (int i = 0; i < 28; i++) {
            int s = 3 + i % 5 * 2, px = x + i * 97 % Math.max(1, w - s), py = y + h - s - (int) ((t / (30 + i % 4 * 14) + i * 47) % Math.max(1, h - s));
            Ui.round(g, px, py, s, s, 0x34000000 | ink);
        }
    }
}
