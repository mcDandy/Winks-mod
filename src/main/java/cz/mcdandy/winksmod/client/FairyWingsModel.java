package cz.mcdandy.winksmod.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;

public final class FairyWingsModel extends EntityModel<AvatarRenderState> {
    private static final float LEFT_PIVOT_X = 2.0F;
    private static final float RIGHT_PIVOT_X = -2.0F;

    private final ModelPart leftWing;
    private final ModelPart rightWing;

    public FairyWingsModel(ModelPart root) {
        super(root);
        this.leftWing = root.getChild("left_wing");
        this.rightWing = root.getChild("right_wing");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        CubeDeformation deformation = new CubeDeformation(1.0F);

        root.addOrReplaceChild("left_wing", CubeListBuilder.create()
                .texOffs(0, 0)
                .addBox(-5.0F, 0.0F, 0.0F, 10.0F, 20.0F, 2.0F, deformation),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F,
                        (float) (Math.PI / 12.0), 0.0F, (float) (-Math.PI / 12.0)));
        root.addOrReplaceChild("right_wing", CubeListBuilder.create()
                .texOffs(0, 0)
                .mirror()
                .addBox(-5.0F, 0.0F, 0.0F, 10.0F, 20.0F, 2.0F, deformation),
                PartPose.offsetAndRotation(-0.0F, 0.0F, 0.0F,
                        (float) (Math.PI / 12.0), 0.0F, (float) (Math.PI / 12.0)));
        return LayerDefinition.create(mesh, 24, 22);
    }

    @Override
    public void setupAnim(AvatarRenderState state) {
        super.setupAnim(state);
        float crouchOffset = state.isCrouching ? 3.0F : 0.0F;

        leftWing.x = LEFT_PIVOT_X;
        leftWing.y = crouchOffset;
        leftWing.z = 2.0F;
        leftWing.xRot = state.elytraRotX;
        leftWing.yRot = state.elytraRotY;
        leftWing.zRot = state.elytraRotZ;

        rightWing.x = RIGHT_PIVOT_X;
        rightWing.y = crouchOffset;
        rightWing.z = 2.0F;
        rightWing.xRot = state.elytraRotX;
        rightWing.yRot = -state.elytraRotY;
        rightWing.zRot = -state.elytraRotZ;
    }
}
