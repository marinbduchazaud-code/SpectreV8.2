package dev.spectre.module;

import dev.spectre.BlockEsp;
import dev.spectre.Config;
import dev.spectre.Setting;
import net.minecraft.client.Minecraft;

public class BlockEspModule extends Module {
    public static BlockEspModule I;

    public final Setting.Bool tracers;
    public final Setting.Num tracerMax;
    public final Setting.Num tracerWidth;
    public final Setting.Num tracerAlpha;

    public BlockEspModule() {
        super("Block ESP", "Highlights chosen blocks through walls");
        I = this;
        settings.add(new Setting.Num("Radius", 4, 128, 1, () -> Config.radius, v -> Config.radius = (int) v, 24));
        settings.add(new Setting.Num("Fill opacity", 0, 1, 0.05, () -> Config.fillAlpha, v -> Config.fillAlpha = (float) v, 0.25));
        settings.add(new Setting.Bool("Outlines", () -> Config.outlines, v -> Config.outlines = v, true));
        tracers = bool("Traceurs vers les blocs", false);
        tracerMax = num("Nombre de traceurs", 8, 1, 40, 1);
        tracerWidth = num("Épaisseur des traceurs", 1.0, 0.5, 4.0, 0.25).unit(" px");
        tracerAlpha = num("Opacité des traceurs", 0.8, 0.1, 1.0, 0.05);
        tracerMax.when(tracers::get);
        tracerWidth.when(tracers::get);
        tracerAlpha.when(tracers::get);
        settings.add(new Setting.Blocks("Blocs surlignés", Config.blocks, Config.blockColors, Config::changed));
    }

    @Override public boolean isEnabled() { return BlockEsp.isEnabled(); }
    @Override public void setEnabled(Minecraft mc, boolean on) { BlockEsp.set(mc, on); }
    @Override public void reset() { BlockEsp.reset(); }
}
