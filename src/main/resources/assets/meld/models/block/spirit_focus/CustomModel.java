// Made with Blockbench 5.0.7
// Exported for Minecraft version 1.17 or later with Mojang mappings
// Paste this class into your mod and generate all required imports


public class BerserkerCraw<T extends Entity> extends EntityModel<T> {
	// This layer location should be baked with EntityRendererProvider.Context in the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(new ResourceLocation("modid", "berserkercraw"), "main");
	private final ModelPart Craw;
	private final ModelPart beak;
	private final ModelPart eyesocket;

	public BerserkerCraw(ModelPart root) {
		this.Craw = root.getChild("Craw");
		this.beak = this.Craw.getChild("beak");
		this.eyesocket = this.Craw.getChild("eyesocket");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition Craw = partdefinition.addOrReplaceChild("Craw", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 24.0F, 0.0F));

		PartDefinition beak = Craw.addOrReplaceChild("beak", CubeListBuilder.create().texOffs(6, 16).addBox(-2.0F, -3.0F, -8.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition eyesocket = Craw.addOrReplaceChild("eyesocket", CubeListBuilder.create().texOffs(0, 24).addBox(-1.0F, -4.0F, 1.0F, 8.0F, 2.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(-1, 27).addBox(-1.0F, -4.0F, 0.0F, 8.0F, 0.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(-1, 26).addBox(-1.0F, -2.0F, 0.0F, 8.0F, 0.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(-3.0F, -1.0F, -4.0F));

		return LayerDefinition.create(meshdefinition, 32, 32);
	}

	@Override
	public void setupAnim(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {

	}

	@Override
	public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
		Craw.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
	}
}