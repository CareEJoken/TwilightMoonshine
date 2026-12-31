package twilightmoonshine.client.renderer;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import twilightmoonshine.TwilightMoonshine;

public class MushroomKingModel extends EntityModel<MushroomKingRenderState> {
    public static final ModelLayerLocation LAYER_LOCATION =
        new ModelLayerLocation(Identifier.fromNamespaceAndPath(TwilightMoonshine.MODID, "mushroom_king"), "main");

    private static final int TENDRIL_COUNT = 8;
    private static final float TENDRIL_RADIUS = 7.2F;

    private final ModelPart body;
    private final ModelPart cap;
    private final ModelPart crownHalo;
    private final ModelPart core;
    private final ModelPart halo;
    private final ModelPart[] tendrils = new ModelPart[TENDRIL_COUNT];
    private final ModelPart[] tendrilTips = new ModelPart[TENDRIL_COUNT];

    public MushroomKingModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.cap = this.body.getChild("cap");
        this.crownHalo = this.cap.getChild("crown_halo");
        this.core = this.body.getChild("core");
        this.halo = this.body.getChild("halo");
        for (int idx = 0; idx < TENDRIL_COUNT; idx++) {
            this.tendrils[idx] = this.body.getChild("tendril_" + idx);
            this.tendrilTips[idx] = this.tendrils[idx].getChild("tip");
        }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body",
            CubeListBuilder.create(),
            PartPose.offset(0.0F, 9.0F, 0.0F));

        PartDefinition cap = body.addOrReplaceChild("cap",
            CubeListBuilder.create()
                .texOffs(0, 0)
                .addBox(-10.0F, -3.0F, -10.0F, 20.0F, 3.0F, 20.0F, CubeDeformation.NONE)
                .texOffs(0, 23)
                .addBox(-8.0F, -7.0F, -8.0F, 16.0F, 4.0F, 16.0F, CubeDeformation.NONE)
                .texOffs(0, 60)
                .addBox(-8.0F, -0.5F, -8.0F, 16.0F, 2.0F, 16.0F, CubeDeformation.NONE),
            PartPose.offset(0.0F, -4.6F, 0.0F));

        PartDefinition spireMid = cap.addOrReplaceChild("spire_mid",
            CubeListBuilder.create()
                .texOffs(0, 43)
                .addBox(-6.0F, -4.0F, -6.0F, 12.0F, 4.0F, 12.0F, CubeDeformation.NONE),
            PartPose.offsetAndRotation(0.0F, -7.0F, 0.0F, 0.04F, 0.0F, 0.06F));

        PartDefinition spireUpper = spireMid.addOrReplaceChild("spire_upper",
            CubeListBuilder.create()
                .texOffs(48, 43)
                .addBox(-4.0F, -3.0F, -4.0F, 8.0F, 3.0F, 8.0F, CubeDeformation.NONE),
            PartPose.offsetAndRotation(0.2F, -3.9F, 0.0F, 0.06F, 0.0F, 0.08F));

        PartDefinition spireNeck = spireUpper.addOrReplaceChild("spire_neck",
            CubeListBuilder.create()
                .texOffs(64, 23)
                .addBox(-2.5F, -3.0F, -2.5F, 5.0F, 3.0F, 5.0F, CubeDeformation.NONE),
            PartPose.offsetAndRotation(0.2F, -2.8F, 0.0F, 0.06F, 0.0F, 0.10F));

        spireNeck.addOrReplaceChild("spire_tip",
            CubeListBuilder.create()
                .texOffs(64, 31)
                .addBox(-1.5F, -2.0F, -1.5F, 3.0F, 2.0F, 3.0F, CubeDeformation.NONE),
            PartPose.offsetAndRotation(0.15F, -2.6F, 0.0F, 0.06F, 0.0F, 0.10F));

        cap.addOrReplaceChild("crown_halo",
            CubeListBuilder.create()
                .texOffs(80, 14)
                .addBox(-5.5F, -0.5F, 5.0F, 11.0F, 1.0F, 1.0F, CubeDeformation.NONE)
                .texOffs(80, 14)
                .addBox(-5.5F, -0.5F, -6.0F, 11.0F, 1.0F, 1.0F, CubeDeformation.NONE)
                .texOffs(104, 0)
                .addBox(5.0F, -0.5F, -5.5F, 1.0F, 1.0F, 11.0F, CubeDeformation.NONE)
                .texOffs(104, 0)
                .addBox(-6.0F, -0.5F, -5.5F, 1.0F, 1.0F, 11.0F, CubeDeformation.NONE)
                .texOffs(104, 14)
                .addBox(-6.5F, -1.8F, -6.5F, 2.0F, 2.0F, 2.0F, CubeDeformation.NONE)
                .texOffs(104, 14)
                .addBox(4.5F, -1.8F, -6.5F, 2.0F, 2.0F, 2.0F, CubeDeformation.NONE)
                .texOffs(104, 14)
                .addBox(-6.5F, -1.8F, 4.5F, 2.0F, 2.0F, 2.0F, CubeDeformation.NONE)
                .texOffs(104, 14)
                .addBox(4.5F, -1.8F, 4.5F, 2.0F, 2.0F, 2.0F, CubeDeformation.NONE),
            PartPose.offsetAndRotation(0.4F, -12.8F, 0.0F, 0.20F, 0.32F, 0.24F));

        body.addOrReplaceChild("core",
            CubeListBuilder.create()
                .texOffs(80, 0)
                .addBox(-3.0F, -3.5F, -3.0F, 6.0F, 7.0F, 6.0F, CubeDeformation.NONE),
            PartPose.offset(0.0F, 0.0F, 0.0F));

        body.addOrReplaceChild("halo",
            CubeListBuilder.create()
                .texOffs(84, 20)
                .addBox(-5.0F, -0.5F, 4.5F, 10.0F, 1.0F, 1.0F, CubeDeformation.NONE)
                .texOffs(84, 20)
                .addBox(-5.0F, -0.5F, -5.5F, 10.0F, 1.0F, 1.0F, CubeDeformation.NONE)
                .texOffs(84, 23)
                .addBox(4.5F, -0.5F, -5.0F, 1.0F, 1.0F, 10.0F, CubeDeformation.NONE)
                .texOffs(84, 23)
                .addBox(-5.5F, -0.5F, -5.0F, 1.0F, 1.0F, 10.0F, CubeDeformation.NONE),
            PartPose.offsetAndRotation(0.0F, 0.5F, 0.0F, 0.22F, 0.35F, 0.12F));

        for (int idx = 0; idx < TENDRIL_COUNT; idx++) {
            float angle = (idx / (float) TENDRIL_COUNT) * Mth.TWO_PI + 0.18F;
            float tx = Mth.cos(angle) * TENDRIL_RADIUS;
            float tz = Mth.sin(angle) * TENDRIL_RADIUS;
            PartDefinition tendril = body.addOrReplaceChild("tendril_" + idx,
                CubeListBuilder.create()
                    .texOffs(66, 60)
                    .addBox(-1.0F, 0.0F, -1.0F, 2.0F, 6.0F, 2.0F, CubeDeformation.NONE),
                PartPose.offset(tx, -4.0F, tz));
            tendril.addOrReplaceChild("tip",
                CubeListBuilder.create()
                    .texOffs(76, 60)
                    .addBox(-1.0F, 0.0F, -1.0F, 2.0F, 7.0F, 2.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, 6.0F, 0.0F));
        }

        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(MushroomKingRenderState state) {
        super.setupAnim(state);
        float age = state.ageInTicks;
        float walkSpeed = state.walkAnimationSpeed;
        float sporePulse = Mth.sin(state.sporeProgress * Mth.PI);
        float attackPulse = Mth.sin(state.attackProgress * Mth.PI);
        float rageMul = state.enraged ? 1.45F : 1.0F;

        float hover = Mth.sin(age * 0.09F * rageMul) * 1.4F;
        this.body.y = 9.0F + hover - sporePulse * 2.4F;
        this.body.xRot = walkSpeed * 0.18F - attackPulse * 0.24F;
        this.body.zRot = Mth.sin(age * 0.06F) * 0.045F;

        this.cap.y = -4.6F - sporePulse * 1.2F + Mth.sin(age * 0.12F) * 0.25F;
        this.cap.yRot = state.yRot * Mth.DEG_TO_RAD * 0.28F;
        this.cap.xRot = state.xRot * Mth.DEG_TO_RAD * 0.16F;

        this.crownHalo.y = -12.8F + Mth.sin(age * 0.11F) * 0.55F - sporePulse * 1.4F;
        this.crownHalo.yRot = age * 0.045F * rageMul;
        this.crownHalo.xRot = 0.20F + Mth.sin(age * 0.08F) * 0.08F;
        this.crownHalo.zRot = 0.24F + Mth.cos(age * 0.08F) * 0.08F;

        this.core.yRot = age * 0.055F * rageMul + sporePulse * 1.6F;
        this.core.y = Mth.sin(age * 0.14F) * 0.45F + attackPulse * 0.9F;

        this.halo.yRot = -age * 0.08F * rageMul;
        this.halo.xRot = 0.24F + Mth.sin(age * 0.07F) * 0.14F + sporePulse * 0.35F;
        this.halo.zRot = 0.12F + Mth.cos(age * 0.07F) * 0.14F;

        for (int idx = 0; idx < TENDRIL_COUNT; idx++) {
            float angle = (idx / (float) TENDRIL_COUNT) * Mth.TWO_PI + 0.18F;
            float wave = Mth.sin(age * 0.14F * rageMul + idx * 0.85F);
            float flare = 0.20F + wave * 0.14F + walkSpeed * 0.18F + sporePulse * 0.58F + attackPulse * 0.30F;
            this.tendrils[idx].xRot = Mth.sin(angle) * flare;
            this.tendrils[idx].zRot = -Mth.cos(angle) * flare;

            float curl = -0.18F + Mth.sin(age * 0.14F * rageMul + idx * 0.85F - 1.1F) * 0.18F - sporePulse * 0.25F;
            this.tendrilTips[idx].xRot = Mth.sin(angle) * curl;
            this.tendrilTips[idx].zRot = -Mth.cos(angle) * curl;
        }
    }
}
