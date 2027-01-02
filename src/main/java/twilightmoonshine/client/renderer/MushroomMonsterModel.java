package twilightmoonshine.client.renderer;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import twilightmoonshine.TwilightMoonshine;
import twilightmoonshine.entity.MushroomMonster;

public class MushroomMonsterModel extends HierarchicalModel<MushroomMonster> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
        ResourceLocation.fromNamespaceAndPath(TwilightMoonshine.MODID, "mushroom_monster"), "main");

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart cap;
    private final ModelPart miniShroom;
    private final ModelPart leftArm;
    private final ModelPart rightArm;
    private final ModelPart leftLeg;
    private final ModelPart rightLeg;

    public MushroomMonsterModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.cap = this.body.getChild("cap");
        this.miniShroom = this.cap.getChild("mini_shroom");
        this.leftArm = this.body.getChild("left_arm");
        this.rightArm = this.body.getChild("right_arm");
        this.leftLeg = root.getChild("left_leg");
        this.rightLeg = root.getChild("right_leg");
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        root.addOrReplaceChild("left_leg",
            CubeListBuilder.create()
                .texOffs(64, 40)
                .addBox(-1.5F, 0.0F, -1.5F, 3.0F, 5.0F, 3.0F, new CubeDeformation(0.0F)),
            PartPose.offset(2.5F, 19.0F, 0.0F));

        root.addOrReplaceChild("right_leg",
            CubeListBuilder.create()
                .texOffs(76, 40)
                .addBox(-1.5F, 0.0F, -1.5F, 3.0F, 5.0F, 3.0F, new CubeDeformation(0.0F)),
            PartPose.offset(-2.5F, 19.0F, 0.0F));

        PartDefinition body = root.addOrReplaceChild("body",
            CubeListBuilder.create()
                .texOffs(64, 0)
                .addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.0F))
                .texOffs(64, 16)
                .addBox(-5.0F, -8.2F, -5.0F, 10.0F, 2.0F, 10.0F, new CubeDeformation(-0.15F)),
            PartPose.offset(0.0F, 19.0F, 0.0F));

        body.addOrReplaceChild("left_arm",
            CubeListBuilder.create()
                .texOffs(64, 28)
                .addBox(0.0F, 0.0F, -1.5F, 3.0F, 7.0F, 3.0F, new CubeDeformation(0.0F))
                .texOffs(88, 28)
                .addBox(-0.5F, -1.5F, -2.0F, 4.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)),
            PartPose.offset(4.0F, -6.5F, 0.0F));

        body.addOrReplaceChild("right_arm",
            CubeListBuilder.create()
                .texOffs(76, 28)
                .addBox(-3.0F, 0.0F, -1.5F, 3.0F, 7.0F, 3.0F, new CubeDeformation(0.0F))
                .texOffs(88, 28).mirror()
                .addBox(-3.5F, -1.5F, -2.0F, 4.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false),
            PartPose.offset(-4.0F, -6.5F, 0.0F));

        PartDefinition cap = body.addOrReplaceChild("cap",
            CubeListBuilder.create()
                .texOffs(0, 0)
                .addBox(-8.0F, -3.0F, -8.0F, 16.0F, 3.0F, 16.0F, new CubeDeformation(0.0F))
                .texOffs(0, 19)
                .addBox(-7.0F, -6.5F, -7.0F, 14.0F, 4.0F, 14.0F, new CubeDeformation(0.0F))
                .texOffs(0, 37)
                .addBox(-5.0F, -8.0F, -5.0F, 10.0F, 2.0F, 10.0F, new CubeDeformation(0.0F)),
            PartPose.offset(0.0F, -8.0F, 0.0F));

        cap.addOrReplaceChild("mini_shroom",
            CubeListBuilder.create()
                .texOffs(88, 40)
                .addBox(-1.0F, -3.0F, -1.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(96, 40)
                .addBox(-2.0F, -4.5F, -2.0F, 4.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)),
            PartPose.offsetAndRotation(3.5F, -7.0F, -1.0F, 0.08F, 0.25F, 0.24F));

        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(MushroomMonster entity, float walkPos, float walkSpeed, float age, float netHeadYaw, float headPitch) {
        this.root.getAllParts().forEach(ModelPart::resetPose);

        float partialTick = age - entity.tickCount;
        float attackProgress = entity.getAttackProgress(partialTick);
        float sporeProgress = entity.getSporeProgress(partialTick);

        // Gentle idle breathing and cap sway
        float breathe = Mth.sin(age * 0.12F) * 0.05F;
        this.cap.y = -8.0F + breathe * 6.0F;
        this.cap.zRot = Mth.sin(age * 0.09F) * 0.05F;
        this.cap.xRot = headPitch * Mth.DEG_TO_RAD * 0.35F;
        this.cap.yRot = netHeadYaw * Mth.DEG_TO_RAD * 0.45F;
        this.miniShroom.zRot = 0.24F + Mth.sin(age * 0.18F) * 0.08F;

        // Waddling stomp walk
        float legSwing = Mth.cos(walkPos * 0.75F) * 0.85F * walkSpeed;
        this.leftLeg.xRot = legSwing;
        this.rightLeg.xRot = -legSwing;

        this.body.zRot = Mth.sin(walkPos * 0.75F) * 0.09F * walkSpeed;
        this.body.y = 19.0F + Math.abs(Mth.sin(walkPos * 0.75F)) * 0.9F * walkSpeed;
        this.cap.zRot += -Mth.sin(walkPos * 0.75F) * 0.12F * walkSpeed;

        this.leftArm.xRot = -legSwing * 0.8F;
        this.rightArm.xRot = legSwing * 0.8F;
        this.leftArm.zRot = -0.08F - Mth.sin(age * 0.12F) * 0.04F;
        this.rightArm.zRot = 0.08F + Mth.sin(age * 0.12F) * 0.04F;

        // Melee slam animation
        if (attackProgress > 0.0F) {
            float slam = Mth.sin(attackProgress * Mth.PI);
            this.leftArm.xRot = -1.65F * slam;
            this.rightArm.xRot = -1.65F * slam;
            this.body.xRot = 0.22F * slam;
            this.cap.xRot -= 0.18F * slam;
        }

        // Spore puff squash & cap shake
        if (sporeProgress > 0.0F) {
            float puff = Mth.sin(sporeProgress * Mth.PI);
            float shake = Mth.sin(sporeProgress * Mth.PI * 6.0F) * 0.18F * puff;
            this.body.y += puff * 1.6F;
            this.cap.y += puff * 1.2F;
            this.cap.zRot += shake;
            this.leftArm.zRot -= 0.45F * puff;
            this.rightArm.zRot += 0.45F * puff;
        }
    }
}
