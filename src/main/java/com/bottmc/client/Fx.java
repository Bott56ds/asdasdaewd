package com.bottmc.client;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvents;

// the payment celebration: flash, light rays, shockwaves, fireworks, spinning coins and a shaking total
public final class Fx {
    private static long played;

    private static int rainbow(float hue, int alpha) { return alpha << 24 | (java.awt.Color.HSBtoRGB(hue, 0.85f, 1f) & 0xFFFFFF); }

    private static void dot(GuiGraphicsExtractor g, double x, double y, int s, int color) {
        g.fill((int) x - s / 2, (int) y - s / 2, (int) x - s / 2 + s, (int) y - s / 2 + s, color);
    }

    // a galaxy spins inward for 2 seconds, then explodes
    private static void galaxy(GuiGraphicsExtractor g, int w, int h, int cx, int cy, long age, float fade) {
        g.fill(0, 0, w, h, (int) (190 * fade * Math.min(1f, age / 600f)) << 24 | 0x05010F);
        for (int i = 0; i < 160; i++)
            dot(g, i * 137 % w, i * 71 % h, i % 11 == 0 ? 2 : 1, (int) ((120 + 120 * Math.sin(age / 150.0 + i)) * fade) << 24 | 0xFFFFFF);
        boolean boom = age >= 2000;
        float after = boom ? (age - 2000) / 1000f : 0;
        float shrink = boom ? 0 : 1 - age / 2000f * 0.85f;
        for (int arm = 0; arm < 4; arm++) for (int i = 0; i < 70; i++) {
            double a = arm * Math.PI / 2 + i * 0.11 + age / (boom ? 1400.0 : 500.0 - age / 6.0);
            double d = boom ? (i * 2.2 + 8) * (1 + after * (1.2 + i % 5 * 0.35)) : i * 2.6 * shrink;
            dot(g, cx + Math.cos(a) * d, cy + Math.sin(a) * d * 0.6, i % 9 == 0 ? 5 : 3,
                    rainbow(0.6f + i / 220f + arm * 0.04f, (int) (255 * fade * Math.max(0, 1 - after / 6f))));
        }
        if (!boom) {
            int core = 4 + (int) (age / 140);
            for (int r = core; r > 0; r -= 3) dot(g, cx, cy, r * 2, 0x40FFF0C0);
            return;
        }
        if (age < 2600) g.fill(0, 0, w, h, (int) (255 * (1 - (age - 2000) / 600f)) << 24 | 0xFFFFFF);
        for (int ring = 0; ring < 4; ring++) {
            double r = (after - ring * 0.25) * w * 0.45;
            if (r <= 0 || r > w) continue;
            for (int i = 0; i < 120; i++)
                dot(g, cx + Math.cos(i * Math.PI / 60) * r, cy + Math.sin(i * Math.PI / 60) * r * 0.6, 3,
                        rainbow(ring * 0.2f + after / 4, (int) (230 * fade * Math.max(0, 1 - r / w))));
        }
        for (int i = 0; i < 90; i++) { // flying planet chunks
            double a = i * 2.39996, d = after * (40 + i * 37 % 220);
            dot(g, cx + Math.cos(a) * d, cy + Math.sin(a) * d, 2 + i % 4 * 2, rainbow(0.02f + i % 7 * 0.02f, (int) (255 * fade)));
        }
    }

    private static final long[] BANDS = {5_000_000L, 10_000_000L, 25_000_000L, 50_000_000L, 100_000_000L, 250_000_000L, 500_000_000L, 1_000_000_000L};
    private static final String[] TITLES = {"COIN RAIN", "CONFETTI SPIRAL", "BUBBLE POP", "THUNDER PAY", "FIREWORKS", "MONEY VORTEX", "GOLD MATRIX", "METEOR SHOWER", "GALACTIC PAYDAY"};

    public static void draw(GuiGraphicsExtractor g) {
        Banner.draw(g);
        long age = System.currentTimeMillis() - Bott.fxStart;
        // bigger payments get a bigger show: 1M+, 10M+, 100M+ and 1B+
        long amount = Bott.fxAmount;
        int tier = amount >= 1_000_000_000L ? 4 : amount >= 100_000_000L ? 3 : amount >= 10_000_000L ? 2 : 1;
        int life = tier == 4 ? 9000 : tier == 3 ? 6500 : tier == 2 ? 5000 : 3500;
        if (!Bott.fx || age > life) return;
        Minecraft c = Minecraft.getInstance();
        if (played != Bott.fxStart) {
            played = Bott.fxStart;
            var sound = SoundEvents.PLAYER_LEVELUP;
            c.getSoundManager().play(SimpleSoundInstance.forUI(sound, 0.9f, 1f));
        }
        int w = g.guiWidth(), h = g.guiHeight(), cx = w / 2, cy = h / 3;
        float fade = Math.min(1f, (life - age) / 1000f);
        int band = 0;
        for (long limit : BANDS) if (amount >= limit) band++;
        int solid = (int) (255 * fade) << 24;
        if (band == 8) galaxy(g, w, h, cx, cy, age, fade);
        for (int i = 0; band < 8 && i < 110; i++) {
            int rx = i * 97 % w, fall = (int) ((age * (90 + i % 6 * 30) / 1000 + i * 61) % (h + 20)) - 10;
            double a = i * 0.29 + age / 300.0;
            switch (band) {
                case 0 -> { int half = 1 + (int) (Math.abs(Math.sin(age / 120.0 + i)) * 4); g.fill(rx - half, fall - 4, rx + half, fall + 4, solid | 0xFFD830); }
                case 1 -> dot(g, cx + Math.cos(a) * (i * 1.6 + age / 30.0), cy + Math.sin(a) * (i * 1.6 + age / 30.0), 4, rainbow(i / 110f, solid >>> 24));
                case 2 -> { int s = 4 + i % 6 * 2; Ui.round(g, rx, h - fall, s, s, (int) (150 * fade) << 24 | 0x67E8F9); }
                case 3 -> {
                    int bolt = i / 14, step = i % 14, bx = (bolt * 131 + (int) (age / 250) * 77) % w + (step * 37 % 23) - 11;
                    if (age / 90 % 3 != 0) g.fill(bx, step * h / 18, bx + 3, (step + 1) * h / 18, solid | 0xBFE6FF);
                }
                case 4 -> {
                    int burst = i / 11; long p = (age + burst * 370) % 1200;
                    for (int j = 0; j < 3; j++) dot(g, burst * 139 % w + Math.cos(a + j * 2.1) * p / 14.0, 30 + burst * 83 % (h / 2) + Math.sin(a + j * 2.1) * p / 14.0, 3, rainbow(burst / 10f, (int) (255 * fade * (1 - p / 1200f))));
                }
                case 5 -> { double r = (i * 3 + 220 - age / 8.0 % 220) % 240; dot(g, cx + Math.cos(a + r / 40) * r, cy + Math.sin(a + r / 40) * r * 0.6, 5, solid | (i % 2 == 0 ? 0x22C55E : 0xFDE047)); }
                case 6 -> { for (int j = 0; j < 6; j++) g.fill(i * 11 % w, fall - j * 9, i * 11 % w + 3, fall - j * 9 + 6, (int) ((255 - j * 40) * fade) << 24 | 0xFFC400); }
                default -> { for (int j = 0; j < 8; j++) dot(g, (rx + fall + w - j * 7) % w, fall - j * 7, 6 - j / 2, (int) ((255 - j * 30) * fade) << 24 | (j < 2 ? 0xFFF3B0 : 0xF97316)); }
            }
        }
        g.pose().pushMatrix();
        g.pose().translate(cx, cy + 56);
        g.centeredText(c.font, TITLES[band], 0, 0, rainbow(band / 9f, 255));
        g.pose().popMatrix();
        String big = "+" + Bott.money(Bott.fxAmount);
        float pop = age < 300 ? age / 300f * 6 : 5 + (float) Math.sin(age / 110.0) * 0.4f;
        int shake = age < 1500 ? (int) (Math.sin(age / 18.0) * 4) : 0;
        g.pose().pushMatrix();
        g.pose().translate(cx + shake, cy - 12);
        g.pose().scale(pop, pop);
        g.centeredText(c.font, big, 0, 0, rainbow(age / 900f % 1, 255));
        g.pose().popMatrix();
        g.pose().pushMatrix();
        g.pose().translate(cx, cy + 36);
        g.pose().scale(2, 2);
        g.centeredText(c.font, (tier == 4 ? "GALACTIC PAYDAY from " : tier == 3 ? "JACKPOT from " : tier == 2 ? "BIG MONEY from " : "PAID by ") + Bott.fxName, 0, 0, 0xFFFFFFFF);
        g.pose().popMatrix();
    }
}
