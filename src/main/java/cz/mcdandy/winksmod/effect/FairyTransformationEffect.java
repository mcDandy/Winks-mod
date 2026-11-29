package cz.mcdandy.winksmod.effect;

import cz.mcdandy.winksmod.attachment.ModAttachments;
import cz.mcdandy.winksmod.attachment.FairyTransformationProgress;
import cz.mcdandy.winksmod.attachment.Species;
import cz.mcdandy.winksmod.attachment.Transformation;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import java.util.List;

public final class FairyTransformationEffect extends MobEffect {
    public static final int COLOR = 0xFF69B4;
    private static final int REQUIRED_TICKS = 9 * 60 * 20;
    private static final int RANDOM_EFFECT_INTERVAL = 30 * 20;
    private static final int RANDOM_EFFECT_DURATION = 10 * 20;
    private static final List<Holder<MobEffect>> RANDOM_EFFECTS = List.of(
            MobEffects.SPEED,
            MobEffects.JUMP_BOOST,
            MobEffects.SLOW_FALLING,
            MobEffects.GLOWING,
            MobEffects.SLOWNESS,
            MobEffects.WEAKNESS,
            MobEffects.NAUSEA
    );

    public FairyTransformationEffect() {
        super(MobEffectCategory.BENEFICIAL, COLOR);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int tickCount, int amplification) {
        return true;
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplification) {
        if (!(entity instanceof Player player)) {
            return true;
        }

        var transformationType = ModAttachments.TRANSFORMATION.get();
        Transformation transformation = player.getData(transformationType);
        if (transformation.isFairy()) {
            return false;
        }

        var progressType = ModAttachments.FAIRY_TRANSFORMATION_PROGRESS.get();
        int nextProgress = player.getData(progressType).ticks() + 1;
        if (nextProgress >= REQUIRED_TICKS) {
            player.setData(transformationType, transformation.withSpecies(Species.FAIRY));
            player.setData(progressType, FairyTransformationProgress.DEFAULT);
            return false;
        }

        player.setData(progressType, new FairyTransformationProgress(nextProgress));
        if (nextProgress % RANDOM_EFFECT_INTERVAL == 0 && player.getRandom().nextInt(4) == 0) {
            Holder<MobEffect> randomEffect = RANDOM_EFFECTS.get(player.getRandom().nextInt(RANDOM_EFFECTS.size()));
            player.addEffect(new MobEffectInstance(randomEffect, RANDOM_EFFECT_DURATION));
        }

        return true;
    }
}
