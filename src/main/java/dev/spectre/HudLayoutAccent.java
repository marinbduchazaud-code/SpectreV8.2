package dev.spectre;

import dev.spectre.module.ClientSettings;

/** Accent color helper usable outside the module package. */
final class HudLayoutAccent {
    private HudLayoutAccent() {}

    static int color(int offset) {
        return ClientSettings.accent(offset);
    }
}
