package dev.spectre;

import dev.spectre.module.Category;
import dev.spectre.module.HudModule;
import dev.spectre.module.Module;
import dev.spectre.module.ModuleManager;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

/**
 * Main-menu overlay in the same dark style as the HUD: a tint over the background, a watermark-style banner,
 * and a "module list" card with the modules per category. Everything sits in the side columns so the
 * vanilla buttons in the middle stay untouched.
 */
public final class TitleLogo {
    private static final int BORDER = 0xFF23252B;
    private static final int PANEL = 0xD00C0D10;

    private TitleLogo() {}

    private static void panel(GuiGraphics g, int x, int y, int w, int h) {
        g.fill(x, y, x + w, y + h, PANEL);
        g.fill(x, y, x + w, y + 1, BORDER);
        g.fill(x, y + h - 1, x + w, y + h, BORDER);
        g.fill(x, y, x + 1, y + h, BORDER);
        g.fill(x + w - 1, y, x + w, y + h, BORDER);
        g.fill(x + 1, y, x + w - 1, y + 1, 0xFFE8E8E8); // thin accent line
    }

    public static void draw(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        int sw = g.guiWidth(), sh = g.guiHeight();

        // dark tint, a little stronger at the bottom
        g.fill(0, 0, sw, sh, 0x58000000);
        g.fill(0, sh - 40, sw, sh, 0x50000000);

        // ---- banner (watermark style), top left
        Component title = Component.literal("SPECTRE").withStyle(ChatFormatting.BOLD);
        String ver = "v" + SpectreClient.VERSION;
        String by = "by " + SpectreClient.AUTHOR;
        int w = 6 + 18 + 5 + mc.font.width(title) + 6 + mc.font.width(ver) + 9 + mc.font.width(by) + 6;
        panel(g, 8, 8, w, 22);
        Logo.draw(g, 16, 11, 1, 0xFF000000, 0xFF8A8D96, 0xFFE8E8E8);
        int x = 8 + 6 + 18 + 5;
        g.drawString(mc.font, title, x, 15, 0xFFF2F2F2, false);
        x += mc.font.width(title) + 6;
        g.drawString(mc.font, ver, x, 15, 0xFF7C7F88, false);
        x += mc.font.width(ver);
        g.fill(x + 4, 13, x + 5, 25, 0xFF2A2C33);
        g.drawString(mc.font, by, x + 9, 15, 0xFFD8D8DE, false);

        // ---- module card, left column under the banner
        int cw = 150;
        int rows = 0;
        for (Category c : Category.values()) {
            if (c != Category.EXPLOIT && c != Category.CONFIGS) rows++;
        }
        int ch = 16 + rows * 11 + 16;
        panel(g, 8, 36, cw, ch);
        g.drawString(mc.font, "MODULES", 14, 42, 0xFFF2F2F2, false);
        int y = 55;
        int total = 0;
        for (Category c : Category.values()) {
            if (c == Category.EXPLOIT || c == Category.CONFIGS) continue;
            int n = 0, on = 0;
            for (Module m : ModuleManager.all()) {
                if (m.category != c) continue;
                n++;
                if (m.isEnabled()) on++;
            }
            total += n;
            g.drawString(mc.font, c.label, 14, y, 0xFFB8BAC2, false);
            String cnt = (c == Category.HUD ? on + "/" : "") + n;
            g.drawString(mc.font, cnt, 8 + cw - 8 - mc.font.width(cnt), y, 0xFF7C7F88, false);
            y += 11;
        }
        g.drawString(mc.font, total + " modules", 14, y + 3, 0xFF7C7F88, false);

        // ---- HUD preview, right column: the HUD elements that are switched on
        int shown = 0;
        int maxW = mc.font.width("HUD actif");
        for (Module m : ModuleManager.all()) {
            if (m instanceof HudModule && m.isEnabled()) maxW = Math.max(maxW, mc.font.width(m.name));
        }
        int pw = maxW + 16;
        int py = 8 + 16;
        for (Module m : ModuleManager.all()) {
            if (m instanceof HudModule && m.isEnabled()) shown++;
        }
        panel(g, sw - pw - 8, 8, pw, 16 + shown * 10 + 4);
        g.drawString(mc.font, "HUD actif", sw - pw - 2, 13, 0xFFF2F2F2, false);
        for (Module m : ModuleManager.all()) {
            if (!(m instanceof HudModule) || !m.isEnabled()) continue;
            int tw = mc.font.width(m.name);
            g.drawString(mc.font, m.name, sw - 8 - 6 - tw, py + 2, HudLayoutAccent.color(py), false);
            py += 10;
        }

        // ---- footer
        String hint = "Right Shift en jeu : menu   -   made with \u2665 by " + SpectreClient.AUTHOR;
        g.drawString(mc.font, hint, sw / 2 - mc.font.width(hint) / 2, sh - 12, 0xFF868995, false);
    }
}
