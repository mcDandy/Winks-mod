package cz.mcdandy.winksmod.client;

import cz.mcdandy.winksmod.WinksMod;
import cz.mcdandy.winksmod.attachment.FlightMode;
import cz.mcdandy.winksmod.attachment.ModAttachments;
import cz.mcdandy.winksmod.attachment.Transformation;
import cz.mcdandy.winksmod.entity.ModEntities;
import net.minecraft.client.entity.ClientAvatarEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.monster.skeleton.SkeletonModel;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.player.PlayerModelType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.renderstate.AvatarRenderStateModifier;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;

import java.util.Map;
import java.util.WeakHashMap;

/** Client side registration: entity renderers and the model layers they bake. */
@EventBusSubscriber(value = Dist.CLIENT, modid = WinksMod.MODID)
public final class ModRenderers {
    /** Body of the prisoner — same mesh as a skeleton, on our own layer id. */
    public static final ModelLayerLocation PRISONER_BODY = new ModelLayerLocation(Identifier.fromNamespaceAndPath(WinksMod.MODID, "prisoner"), "main");

    /** The clothes overlay rendered over the prisoner's body (0.25 pixel inflation, like a stray's coat). */
    public static final ModelLayerLocation PRISONER_CLOTHES = new ModelLayerLocation(PRISONER_BODY.model(), "outer");

    /** Fairy wings — custom mesh baked on its own layer so it can carry our texture and pose. */
    public static final ModelLayerLocation FAIRY_WINGS = new ModelLayerLocation(Identifier.fromNamespaceAndPath(WinksMod.MODID, "fairy_wings"), "main");

    /** Render data key holding what the avatar being rendered currently is; filled by {@link #extractTransformation}. */
    public static final ContextKey<Transformation> TRANSFORMATION =
            new ContextKey<>(Identifier.fromNamespaceAndPath(WinksMod.MODID, "transformation"));
    public static final ContextKey<Double> POWERED_SPEED =
            new ContextKey<>(Identifier.fromNamespaceAndPath(WinksMod.MODID, "powered_speed"));

    private static final Map<Avatar, WingAnimation> WING_ANIMATIONS = new WeakHashMap<>();

    /** Wings at rest: folded back against the player like elytra on a walking player. */
    private static final float FOLDED_X_ROT = (float) (Math.PI / 12.0);
    private static final float FOLDED_Z_ROT = (float) (-Math.PI / 12.0);

    /** Wings in flight: fully deployed and tilted for powered flight or hovering. */
    private static final float OPEN_X_ROT = (float) (Math.PI / 9.0);
    private static final float OPEN_Z_ROT = (float) (-Math.PI / 4.0);
    private static final float FULL_SPEED_OPEN_Z_ROT = (float) (-Math.PI / 2.0);
    private static final float HOVER_FLAP_ANGLE = 0.30F;
    static final float HOVER_FLAP_PERIOD = 10.0F;
    private static final float HOVER_BODY_BOB_AMPLITUDE = 0.018F;
    private static final float POWERED_FLAP_ANGLE = 0.08F;
    private static final float POWERED_POSE_DELAY_TICKS = 3.0F;
    static final double MAX_FLIGHT_SPEED = 0.8D;

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.PRISONER.get(), PrisonerRenderer::new);
        event.registerEntityRenderer(ModEntities.SUN_SPELL.get(), SunSpellRenderer::new);
    }

    @SubscribeEvent
    public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(PRISONER_BODY, SkeletonModel::createBodyLayer);
        event.registerLayerDefinition(PRISONER_CLOTHES, () -> LayerDefinition.create(
            HumanoidModel.createMesh(new CubeDeformation(0.25F), 0.0F), 64, 32
        ));
        event.registerLayerDefinition(FAIRY_WINGS, FairyWingsModel::createLayer);
    }

    /** Puts the fairy wings on every player skin renderer. */
    @SubscribeEvent
    public static void addPlayerLayers(EntityRenderersEvent.AddLayers event) {
        for (PlayerModelType skin : event.getSkins()) {
            AvatarRenderer<AbstractClientPlayer> renderer = event.getPlayerRenderer(skin);
            if (renderer != null) {
                renderer.addLayer(new FairyWingsLayer(renderer, event.getEntityModels()));
            }
        }
    }

    @SubscribeEvent
    public static void registerRenderStateModifiers(RegisterRenderStateModifiersEvent event) {
        event.registerAvatarEntityModifier(new AvatarRenderStateModifier() {
            @Override
            public <T extends Avatar & ClientAvatarEntity> void accept(T avatar, AvatarRenderState renderState) {
                ModRenderers.extractTransformation(avatar, renderState);
            }
        });
    }

    /**
     * Copies the player's form onto the render state and poses the wings for it. Vanilla drives its own wing pose off
     * the fall flying flag, which we never set (nothing is equipped), so the pose is computed here from the synced
     * {@link cz.mcdandy.winksmod.attachment.FlightMode} instead — that is also why the flight mode has to be synced:
     * every client needs it to animate everyone else's wings.
     */
    private static void extractTransformation(Avatar avatar, AvatarRenderState renderState) {
        Transformation transformation = avatar.getData(ModAttachments.TRANSFORMATION.get());
        renderState.setRenderData(TRANSFORMATION, transformation);

        boolean transformedFairy = transformation.isFairy() && transformation.isTransformed();
        boolean poweredFlight = transformedFairy && transformation.flight() == FlightMode.POWERED;
        boolean open = transformedFairy && transformation.flight().isFlying();
        boolean hovering = transformedFairy && transformation.flight() == FlightMode.HOVER;
        double speed = poweredFlight ? avatar.getDeltaMovement().horizontalDistance() : 0.0D;
        float speedFactor = (float) Math.max(0.0D, Math.min(1.0D, speed / MAX_FLIGHT_SPEED));
        if (hovering) {
            renderState.y += Math.sin(renderState.ageInTicks * (Math.PI * 2.0 / HOVER_FLAP_PERIOD))
                    * HOVER_BODY_BOB_AMPLITUDE;
        }

        renderState.shouldApplyFlyingYRot = false;
        renderState.setRenderData(POWERED_SPEED, speed);

        double flapRate = hovering
                ? Math.PI * 2.0 / HOVER_FLAP_PERIOD
                : 0.35D + speedFactor * 0.45D;
        float flap = hovering
                ? (float) Math.sin(renderState.ageInTicks * flapRate) * HOVER_FLAP_ANGLE
                : poweredFlight
                        ? (float) Math.sin(renderState.ageInTicks * flapRate) * POWERED_FLAP_ANGLE * speedFactor
                        : 0.0F;

        float targetOpenZRot = hovering
                ? FULL_SPEED_OPEN_Z_ROT
                : poweredFlight
                        ? OPEN_Z_ROT + (FULL_SPEED_OPEN_Z_ROT - OPEN_Z_ROT) * speedFactor
                        : OPEN_Z_ROT;
        WingAnimation animation = updateWingAnimation(avatar, renderState.ageInTicks, open, targetOpenZRot, poweredFlight);
        boolean poweredPose = poweredFlight && animation.poweredFlightTicks >= POWERED_POSE_DELAY_TICKS;
        // Brief takeoff taps enter hover on release; delay the powered pose so it does not flash first.
        renderState.isFallFlying = poweredPose;
        renderState.fallFlyingTimeInTicks = poweredPose ? 10.0F : 0.0F;
        renderState.elytraRotX = FOLDED_X_ROT + (OPEN_X_ROT - FOLDED_X_ROT) * animation.openAmount + flap;
        renderState.elytraRotY = 0.0F;
        renderState.elytraRotZ = animation.zRotation;
    }

    private static WingAnimation updateWingAnimation(
            Avatar avatar, float ageInTicks, boolean open, float targetOpenZRot, boolean poweredFlight) {
        WingAnimation animation = WING_ANIMATIONS.computeIfAbsent(avatar, ignored -> new WingAnimation(ageInTicks));
        float elapsed = Math.max(0.0F, ageInTicks - animation.lastAgeInTicks);
        animation.lastAgeInTicks = ageInTicks;
        animation.poweredFlightTicks = poweredFlight ? animation.poweredFlightTicks + elapsed : 0.0F;
        float blend = (float) (1.0D - Math.exp(-elapsed / 4.0D));
        animation.openAmount += ((open ? 1.0F : 0.0F) - animation.openAmount) * blend;
        float targetZRotation = FOLDED_Z_ROT + (targetOpenZRot - FOLDED_Z_ROT) * animation.openAmount;
        animation.zRotation += (targetZRotation - animation.zRotation) * blend;
        return animation;
    }

    private static final class WingAnimation {
        private float lastAgeInTicks;
        private float openAmount;
        private float zRotation = FOLDED_Z_ROT;
        private float poweredFlightTicks;

        private WingAnimation(float ageInTicks) {
            this.lastAgeInTicks = ageInTicks;
        }
    }

    private ModRenderers() {
    }
}
