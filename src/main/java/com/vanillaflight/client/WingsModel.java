package com.vanillaflight.client;

import com.vanillaflight.VanillaFlight;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

/** Two flat wings on the back, placed relative to the body. */
public final class WingsModel extends Model<WingsModel.Pose> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(Identifier.fromNamespaceAndPath(VanillaFlight.MOD_ID, "flight_wings"), "main");

    private final ModelPart leftWing;
    private final ModelPart rightWing;

    public WingsModel(ModelPart root) {
        super(root, RenderTypes::armorCutoutNoCull);
        leftWing = root.getChild("left_wing");
        rightWing = root.getChild("right_wing");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("left_wing",
                CubeListBuilder.create().texOffs(0, 0).addBox(0, -2, 0, 14, 12, 0),
                PartPose.offset(1, 2, 2.5F));
        root.addOrReplaceChild("right_wing",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-14, -2, 0, 14, 12, 0),
                PartPose.offset(-1, 2, 2.5F));
        return LayerDefinition.create(mesh, 32, 16);
    }

    @Override
    public void setupAnim(Pose pose) {
        super.setupAnim(pose);
        // Folded wings point backwards and hang down a little.
        leftWing.yRot = Mth.lerp(pose.open(), -1.2F, -0.4F + 0.3F * pose.flap());
        leftWing.zRot = Mth.lerp(pose.open(), 0.45F, -0.15F);
        rightWing.yRot = -leftWing.yRot;
        rightWing.zRot = -leftWing.zRot;
    }

    /**
     * @param open from 0 for folded to 1 for spread
     * @param flap from -1 to 1, only matters for open wings
     */
    public record Pose(float open, float flap) {}
}
