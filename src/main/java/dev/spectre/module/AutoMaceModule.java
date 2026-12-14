package dev.spectre.module;

import dev.spectre.Freecam;
import dev.spectre.Inv;
import dev.spectre.Setting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Items;

/**
 * Mace smash: while you fall onto a target, switches to the mace, looks at the target and hits it at full cooldown.
 * Optional wind charge: launches you into the air next to a target so you can drop on it.
 */
public class AutoMaceModule extends Module {
    private final Setting.Num minFall = num("Chute minimale", 1.5, 0.5, 20, 0.5);
    private final Setting.Num range = num("Portée", 4.0, 2.0, 6.0, 0.1);
    private final Setting.Bool swap = bool("Prendre la masse", true);
    private final Setting.Bool swapBack = bool("Revenir au slot précédent", true);
    private final Setting.Bool aim = bool("Viser la cible", true);
    private final Setting.Bool wind = bool("Wind charge (propulsion)", false);
    private final Setting.Num windRange = num("Portée du wind charge", 7.0, 3.0, 12.0, 0.5);

    private int prevSlot = -1;
    private int windCd;
    private boolean attacked;

    public AutoMaceModule() {
        super("AutoMace", "Smashes targets with the mace while you fall");
        windRange.when(wind::get);
    }

    @Override
    public void onTick(Minecraft mc) {
        LocalPlayer p = mc.player;
        if (p == null || mc.gameMode == null || mc.screen != null || Freecam.isEnabled()) return;
        if (windCd > 0) windCd--;

        if (attacked) {
            attacked = false;
            if (swapBack.get()) restore(mc);
        }

        if (p.onGround() || p.isInWater() || p.getAbilities().flying) {
            restore(mc);
            if (wind.get() && windCd == 0 && p.onGround()) tryWind(mc);
            return;
        }

        if (p.fallDistance < minFall.get()) return;
        LivingEntity target = Targeting.find(mc, range.get(), 180);
        if (target == null) return;

        int mace = Inv.find(mc, s -> s.is(Items.MACE));
        if (mace < 0) return;
        if (p.getInventory().getSelectedSlot() != mace) {
            if (!swap.get()) return;
            if (prevSlot < 0) prevSlot = p.getInventory().getSelectedSlot();
            Inv.select(mc, mace);
        }

        if (aim.get()) {
            float[] r = Targeting.rotationsTo(mc, target);
            p.setYRot(r[0]);
            p.setXRot(r[1]);
        }
        if (p.getAttackStrengthScale(0.5f) >= 1.0f) {
            mc.gameMode.attack(p, target);
            p.swing(InteractionHand.MAIN_HAND);
            attacked = true;
        }
    }

    private void tryWind(Minecraft mc) {
        LocalPlayer p = mc.player;
        if (Targeting.find(mc, windRange.get(), 180) == null) return;
        int slot = Inv.find(mc, s -> s.is(Items.WIND_CHARGE));
        if (slot < 0) return;
        if (prevSlot < 0) prevSlot = p.getInventory().getSelectedSlot();
        Inv.select(mc, slot);
        p.setXRot(90f); // throw it at your feet
        mc.gameMode.useItem(p, InteractionHand.MAIN_HAND);
        windCd = 25;
    }

    private void restore(Minecraft mc) {
        if (prevSlot >= 0) {
            Inv.select(mc, prevSlot);
            prevSlot = -1;
        }
    }

    @Override
    protected void onDisable(Minecraft mc) {
        restore(mc);
    }
}
