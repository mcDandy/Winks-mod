package cz.mcdandy.winksmod.effect;

import cz.mcdandy.winksmod.WinksMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModEffects {
    public static final DeferredRegister<MobEffect> EFFECTS =
            DeferredRegister.create(Registries.MOB_EFFECT, WinksMod.MODID);

    public static final DeferredHolder<MobEffect, FairyTransformationEffect> FAIRY_TRANSFORMATION =
            EFFECTS.register("fairy_transformation", FairyTransformationEffect::new);

    private ModEffects() {
    }
}
