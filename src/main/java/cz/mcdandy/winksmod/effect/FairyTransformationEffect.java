package cz.mcdandy.winksmod.effect;

import cz.mcdandy.winksmod.attachment.ModAttachments;
import cz.mcdandy.winksmod.attachment.Species;
import cz.mcdandy.winksmod.attachment.Transformation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public final class FairyTransformationEffect extends MobEffect {
    public static final int COLOR = 0xFF69B4;

    public FairyTransformationEffect() {
        super(MobEffectCategory.BENEFICIAL, COLOR);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int tickCount, int amplification) {
        // The effect tick runs before its duration is decremented to zero.
        return tickCount == 1;
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplification) {
        if (entity instanceof Player player) {
            Transformation transformation = player.getData(ModAttachments.TRANSFORMATION);
            player.setData(ModAttachments.TRANSFORMATION, transformation.withSpecies(Species.FAIRY));
        }

        return true;
    }
}
