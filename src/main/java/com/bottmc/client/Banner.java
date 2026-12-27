package com.bottmc.client;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;

// the auction card at the top of the screen, drawn on the current theme
public final class Banner {
    private static long end, length = 1;

    public static void draw(GuiGraphicsExtractor g) {
        if (Bott.item == null || !Bott.show[6]) return;
        Minecraft c = Minecraft.getInstance();
        long now = System.currentTimeMillis();
        if (Bott.endAt != end) { end = Bott.endAt; length = Math.max(1, end - now); }
        int w = 220, h = 78, x = (g.guiWidth() - w) / 2, y = 6;
        Ui.round(g, x - 2, y - 2, w + 4, h + 4, Hub.accent);
        g.fill(x, y, x + w, y + h, 0xFF101218);
        Hub.paint(g, x, y, w, h, Hub.theme);
        g.fill(x, y, x + w, y + h, 0x66000000);
        Ui.round(g, x + 7, y + 7, 40, 40, 0xC0000000);
        for (var item : BuiltInRegistries.ITEM) {
            ItemStack stack = new ItemStack(item);
            if (!stack.getHoverName().getString().equalsIgnoreCase(Bott.item)) continue;
            g.pose().pushMatrix();
            g.pose().translate(x + 11, y + 11);
            g.pose().scale(2, 2);
            g.item(stack, 0, 0);
            g.pose().popMatrix();
            break;
        }
        Ui.text(g, c.font, Bott.leader == null ? "No bids" : Bott.leader, x + 54, y + 8, 0xFFFFFFFF);
        Ui.text(g, c.font, Bott.item, x + 54, y + 21, 0xFFB8C0CC);
        Ui.round(g, x + 54, y + 34, 66, 13, 0xC0000000);
        Ui.text(g, c.font, "Min " + Bott.money(Bott.min), x + 59, y + 36, 0xFFE5E7EB);
        long left = Bott.endAt == 0 ? 0 : Math.max(0, (Bott.endAt - now + 999) / 1000);
        Ui.round(g, x + w - 52, y + 10, 44, 18, 0xC0000000);
        Ui.text(g, c.font, Bott.endAt == 0 ? "--" : left / 60 + ":" + (left % 60 < 10 ? "0" : "") + left % 60, x + w - 42, y + 15, 0xFFFFFFFF);
        Ui.round(g, x + 7, y + 52, 90, 13, 0xE07F1D1D);
        Ui.text(g, c.font, "Worth " + Bott.money(Math.max(Bott.best, Bott.min)), x + 12, y + 54, 0xFFFFFFFF);
        Ui.text(g, c.font, "/pay " + c.getUser().getName(), x + 104, y + 54, 0xFFFFB4B4);
        g.fill(x + 7, y + 70, x + w - 7, y + 73, 0x60FFFFFF);
        if (Bott.endAt != 0) g.fill(x + 7, y + 70, x + 7 + (int) ((w - 14) * Math.min(1.0, (Bott.endAt - now) / (double) length)), y + 73, Hub.accent);
    }
}
