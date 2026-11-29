package cz.mcdandy.winksmod.potion;

import cz.mcdandy.winksmod.WinksMod;
import cz.mcdandy.winksmod.effect.ModEffects;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.alchemy.Potion;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModPotions {
    private static final int DURATION_TICKS = 3 * 60 * 20;

    public static final DeferredRegister<Potion> POTIONS =
            DeferredRegister.create(Registries.POTION, WinksMod.MODID);

    public static final DeferredHolder<Potion, Potion> FAIRY_TRANSFORMATION = POTIONS.register(
            "fairy_transformation",
            () -> new Potion("fairy_transformation",
                    new MobEffectInstance(ModEffects.FAIRY_TRANSFORMATION, DURATION_TICKS))
    );

    private ModPotions() {
    }
}
