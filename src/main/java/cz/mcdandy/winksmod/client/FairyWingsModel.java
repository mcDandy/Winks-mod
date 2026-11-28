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
    private static final float VERTICAL_OFFSET = -2.0F;
    private static final float REFERENCE_X_ROT = (float) (Math.PI / 9.0);
    private static final float REFERENCE_OPEN_Z_ROT = (float) (Math.PI / 2.0);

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
        float leftY = pivotCompensationY(1.0F, -REFERENCE_OPEN_Z_ROT);
        float leftZ = pivotCompensationZ(-6.0F, -REFERENCE_OPEN_Z_ROT);
        float rightY = pivotCompensationY(-1.0F, REFERENCE_OPEN_Z_ROT);
        float rightZ = pivotCompensationZ(6.0F, REFERENCE_OPEN_Z_ROT);

        root.addOrReplaceChild("left_wing", CubeListBuilder.create()
                .texOffs(0, 0)
                .addBox(-10.0F, leftY, leftZ, 10.0F, 20.0F, 2.0F, deformation),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F,
                        (float) (Math.PI / 12.0), 0.0F, (float) (-Math.PI / 12.0)));
        root.addOrReplaceChild("right_wing", CubeListBuilder.create()
                .texOffs(0, 0)
                .mirror()
                .addBox(0.0F, rightY, rightZ, 10.0F, 20.0F, 2.0F, deformation),
                PartPose.offsetAndRotation(-0.0F, 0.0F, 0.0F,
                        (float) (Math.PI / 12.0), 0.0F, (float) (Math.PI / 12.0)));
        return LayerDefinition.create(mesh, 24, 22);
    }

    private static float pivotCompensationY(float pivotDeltaX, float zRotation) {
        return -pivotDeltaX * (float) Math.sin(zRotation) * (float) Math.cos(REFERENCE_X_ROT);
    }

    private static float pivotCompensationZ(float pivotDeltaX, float zRotation) {
        return pivotDeltaX * (float) Math.sin(zRotation) * (float) Math.sin(REFERENCE_X_ROT);
    }

    @Override
    public void setupAnim(AvatarRenderState state) {
        super.setupAnim(state);
        float wingY = VERTICAL_OFFSET + (state.isCrouching ? 3.0F : 0.0F);

        leftWing.y = wingY;
        leftWing.xRot = state.elytraRotX;
        leftWing.yRot = state.elytraRotY;
        leftWing.zRot = state.elytraRotZ;

        rightWing.y = wingY;
        rightWing.xRot = state.elytraRotX;
        rightWing.yRot = -state.elytraRotY;
        rightWing.zRot = -state.elytraRotZ;
    }
}
