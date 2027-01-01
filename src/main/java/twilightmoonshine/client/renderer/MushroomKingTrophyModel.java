package twilightmoonshine.client.renderer;

import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import twilightmoonshine.TwilightMoonshine;

public class MushroomKingTrophyModel extends Model<Void> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
        Identifier.fromNamespaceAndPath(TwilightMoonshine.MODID, "mushroom_king_trophy"), "main");

    private final ModelPart trophy;

    public MushroomKingTrophyModel(ModelPart root) {
        super(root, RenderTypes::entityCutout);
        this.trophy = root.getChild("trophy");
    }

    public ModelPart trophy() {
        return this.trophy;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition trophy = root.addOrReplaceChild("trophy",
            CubeListBuilder.create(),
            PartPose.offset(0.0F, 0.0F, 0.0F));

        trophy.addOrReplaceChild("core",
            CubeListBuilder.create()
                .texOffs(80, 0)
                .addBox(-3.0F, -7.0F, -3.0F, 6.0F, 7.0F, 6.0F, CubeDeformation.NONE),
            PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.42F, 0.0F));

        PartDefinition cap = trophy.addOrReplaceChild("cap",
            CubeListBuilder.create()
                .texOffs(0, 0)
                .addBox(-10.0F, -3.0F, -10.0F, 20.0F, 3.0F, 20.0F, CubeDeformation.NONE)
                .texOffs(0, 23)
                .addBox(-8.0F, -7.0F, -8.0F, 16.0F, 4.0F, 16.0F, CubeDeformation.NONE)
                .texOffs(0, 60)
                .addBox(-8.0F, -0.5F, -8.0F, 16.0F, 2.0F, 16.0F, CubeDeformation.NONE),
            PartPose.offset(0.0F, -8.1F, 0.0F));

        PartDefinition spireMid = cap.addOrReplaceChild("spire_mid",
            CubeListBuilder.create()
                .texOffs(0, 43)
                .addBox(-6.0F, -4.0F, -6.0F, 12.0F, 4.0F, 12.0F, CubeDeformation.NONE),
            PartPose.offset(0.0F, -7.0F, 0.0F));

        PartDefinition spireUpper = spireMid.addOrReplaceChild("spire_upper",
            CubeListBuilder.create()
                .texOffs(48, 43)
                .addBox(-4.0F, -3.0F, -4.0F, 8.0F, 3.0F, 8.0F, CubeDeformation.NONE),
            PartPose.offset(0.0F, -4.0F, 0.0F));

        PartDefinition spireNeck = spireUpper.addOrReplaceChild("spire_neck",
            CubeListBuilder.create()
                .texOffs(64, 23)
                .addBox(-2.5F, -3.0F, -2.5F, 5.0F, 3.0F, 5.0F, CubeDeformation.NONE),
            PartPose.offset(0.0F, -3.0F, 0.0F));

        spireNeck.addOrReplaceChild("spire_tip",
            CubeListBuilder.create()
                .texOffs(64, 31)
                .addBox(-1.5F, -2.0F, -1.5F, 3.0F, 2.0F, 3.0F, CubeDeformation.NONE),
            PartPose.offset(0.0F, -3.0F, 0.0F));

        return LayerDefinition.create(mesh, 128, 128);
    }
}
