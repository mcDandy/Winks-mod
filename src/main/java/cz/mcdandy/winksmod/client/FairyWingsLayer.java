package cz.mcdandy.winksmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import cz.mcdandy.winksmod.WinksMod;
import cz.mcdandy.winksmod.attachment.FlightMode;
import cz.mcdandy.winksmod.attachment.Transformation;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.resources.Identifier;

/**
 * Renders the fairy wings on every player wearing the fairy form.
 *
 * <p>Nothing is equipped for this — the wings are not an item, so the armour slots stay free — and the pose comes
 * from {@link ModRenderers#TRANSFORMATION} which the render state modifier fills from the synced attachment.</p>
 */
public class FairyWingsLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    private static final Identifier WINGS_TEXTURE =
            Identifier.fromNamespaceAndPath(WinksMod.MODID, "textures/entity/fairy_wings.png");
    private static final float POWERED_BOB_AMPLITUDE = 0.006F;

    private final FairyWingsModel model;

    public FairyWingsLayer(RenderLayerParent<AvatarRenderState, PlayerModel> renderer, EntityModelSet models) {
        super(renderer);
        this.model = new FairyWingsModel(models.bakeLayer(ModRenderers.FAIRY_WINGS));
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, AvatarRenderState state, float yRot, float xRot) {
        Transformation transformation = state.getRenderDataOrDefault(ModRenderers.TRANSFORMATION, Transformation.DEFAULT);
        if (!transformation.isFairy() || !transformation.isTransformed()) {
            return;
        }

        poseStack.pushPose();
        // Same nudge the vanilla wings layer uses to clear the back of the head.
        float bob = 0.0F;
        if (transformation.flight() == FlightMode.POWERED) {
            double speed = state.getRenderDataOrDefault(ModRenderers.POWERED_SPEED, 0.0D);
            float speedFactor = (float) Math.clamp(speed / ModRenderers.MAX_FLIGHT_SPEED, 0.0D, 1.0D);
            double phase = state.ageInTicks * (0.35D + speedFactor * 0.45D);
            bob = (float) Math.sin(phase) * POWERED_BOB_AMPLITUDE * speedFactor;
        }
        poseStack.translate(0.0F, bob, 0.125F);
        submitNodeCollector.order(1).submitModel(
                this.model,
                state,
                poseStack,
                RenderTypes.entityTranslucent(WINGS_TEXTURE),
                lightCoords,
                LivingEntityRenderer.getOverlayCoords(state, 0.0F),
                state.outlineColor
        );
        poseStack.popPose();
    }
}
