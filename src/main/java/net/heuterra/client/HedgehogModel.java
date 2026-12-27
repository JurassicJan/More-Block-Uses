package net.heuterra.client;

import net.heuterra.HeuterraMod;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

/**
 * Hedgehog model, converted from Igel.bbmodel (Blockbench).
 * The Blockbench model faces south, so everything hangs under a "flip" part that is turned by 180 degrees.
 * Animation values below are given in Blockbench units (degrees / pixels) and converted when applied.
 */
public class HedgehogModel extends EntityModel<HedgehogRenderState> {
	public static final ModelLayerLocation LAYER =
		new ModelLayerLocation(Identifier.fromNamespaceAndPath(HeuterraMod.MOD_ID, "hedgehog"), "main");

	// --- tweakable animation values ---
	private static final float LEG_SWING_DEG = 22.0F;   // walk: leg swing (bbmodel: 7.5)
	private static final float SWAY_DEG = 4.0F;         // walk: head/body sway (bbmodel: 2.5)

	private record Pose(float x, float y, float z, float rx, float ry, float rz) {
		static final Pose ZERO = new Pose(0, 0, 0, 0, 0, 0);

		Pose lerp(Pose o, float t) {
			return new Pose(Mth.lerp(t, x, o.x), Mth.lerp(t, y, o.y), Mth.lerp(t, z, o.z),
				Mth.lerp(t, rx, o.rx), Mth.lerp(t, ry, o.ry), Mth.lerp(t, rz, o.rz));
		}
	}

	// "Ball Mode" end pose (curled up)
	private static final Pose BALL_HEAD = new Pose(0, 0.33F, -0.48F, 195, 0, 0);
	private static final Pose BALL_BODY = new Pose(0, -1, 0, 0, 0, 0);
	private static final Pose BALL_LEG3 = new Pose(0, -1, 0, -90, 0, 0);
	private static final Pose BALL_LEG4 = new Pose(0, -1, 0, -90, 0, 0);
	private static final Pose BALL_LEG5 = new Pose(0, 1, 0, 87.5F, 0, 0);
	private static final Pose BALL_LEG6 = new Pose(0, -1, 0, 90, 0, 0);

	// "Roll" pose (body spin is added on top)
	private static final Pose ROLL_HEAD = new Pose(0, 0, -3, 0, 0, 0);
	private static final Pose ROLL_BODY = new Pose(0, -1, 0, 0, 0, 0);
	private static final Pose ROLL_LEG3 = new Pose(1, 0, 2, 0, 0, 0);
	private static final Pose ROLL_LEG4 = new Pose(-1, 0, 2, 0, 0, 0);
	private static final Pose ROLL_LEG5 = new Pose(-1, 0, -2, 0, 0, 0);
	private static final Pose ROLL_LEG6 = new Pose(1, 0, -2, 0, 0, 0);

	private final ModelPart head;
	private final ModelPart body;
	private final ModelPart leg3;
	private final ModelPart leg4;
	private final ModelPart leg5;
	private final ModelPart leg6;

	public HedgehogModel(ModelPart root) {
		super(root);
		ModelPart flip = root.getChild("flip");
		this.head = flip.getChild("bone");
		this.body = flip.getChild("bone2");
		this.leg3 = flip.getChild("bone3");
		this.leg4 = flip.getChild("bone4");
		this.leg5 = flip.getChild("bone5");
		this.leg6 = flip.getChild("bone6");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition flip = root.addOrReplaceChild("flip", CubeListBuilder.create(),
			PartPose.offsetAndRotation(0.0F, 24.0F, 0.0F, 0.0F, (float) Math.PI, 0.0F));
		PartDefinition bone = flip.addOrReplaceChild("bone", CubeListBuilder.create().texOffs(0, 10).addBox(-1.0F, -1.82635F, -0.98481F, 2.0F, 2.0F, 2.0F).texOffs(18, 19).addBox(-0.5F, -0.82635F, 1.01519F, 1.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(0.0F, -1.17365F, 2.01519F, -0.17453F, 0.0F, 0.0F));
		PartDefinition bone2 = flip.addOrReplaceChild("bone2", CubeListBuilder.create().texOffs(0, 0).addBox(-2.0F, -2.0F, -3.0F, 4.0F, 4.0F, 6.0F), PartPose.offsetAndRotation(0.0F, -3.0F, -1.0F, 0.0F, 0.0F, 0.0F));
		bone2.addOrReplaceChild("bone2_cube1", CubeListBuilder.create().texOffs(8, 10).addBox(-2.0F, 0.0F, -1.0F, 4.0F, 0.0F, 1.0F), PartPose.offsetAndRotation(0.0F, -2.0F, 1.0F, -0.3927F, 0.0F, 0.0F));
		bone2.addOrReplaceChild("bone2_cube2", CubeListBuilder.create().texOffs(8, 12).addBox(-2.0F, 0.0F, -1.0F, 4.0F, 0.0F, 1.0F), PartPose.offsetAndRotation(0.0F, -2.0F, 0.0F, -0.3927F, 0.0F, 0.0F));
		bone2.addOrReplaceChild("bone2_cube3", CubeListBuilder.create().texOffs(8, 13).addBox(-2.0F, 0.0F, -1.0F, 4.0F, 0.0F, 1.0F), PartPose.offsetAndRotation(0.0F, -2.0F, -1.0F, -0.3927F, 0.0F, 0.0F));
		bone2.addOrReplaceChild("bone2_cube4", CubeListBuilder.create().texOffs(0, 14).addBox(-2.0F, 0.0F, -1.0F, 4.0F, 0.0F, 1.0F), PartPose.offsetAndRotation(0.0F, -2.0F, -2.0F, -0.3927F, 0.0F, 0.0F));
		bone2.addOrReplaceChild("bone2_cube5", CubeListBuilder.create().texOffs(8, 11).addBox(-2.0F, 0.0F, -1.0F, 4.0F, 0.0F, 1.0F), PartPose.offsetAndRotation(0.0F, -2.0F, 2.0F, -0.3927F, 0.0F, 0.0F));
		bone2.addOrReplaceChild("bone2_cube6", CubeListBuilder.create().texOffs(12, 14).addBox(0.0F, -2.0F, -1.0F, 0.0F, 4.0F, 1.0F), PartPose.offsetAndRotation(-2.0F, 0.0F, 2.0F, 0.0F, 0.34907F, 0.0F));
		bone2.addOrReplaceChild("bone2_cube7", CubeListBuilder.create().texOffs(14, 14).addBox(0.0F, -2.0F, -1.0F, 0.0F, 4.0F, 1.0F), PartPose.offsetAndRotation(-2.0F, 0.0F, 1.0F, 0.0F, 0.34907F, 0.0F));
		bone2.addOrReplaceChild("bone2_cube8", CubeListBuilder.create().texOffs(0, 15).addBox(0.0F, -2.0F, -1.0F, 0.0F, 4.0F, 1.0F), PartPose.offsetAndRotation(-2.0F, 0.0F, 0.0F, 0.0F, 0.34907F, 0.0F));
		bone2.addOrReplaceChild("bone2_cube9", CubeListBuilder.create().texOffs(2, 15).addBox(0.0F, -2.0F, -1.0F, 0.0F, 4.0F, 1.0F), PartPose.offsetAndRotation(-2.0F, 0.0F, -1.0F, 0.0F, 0.34907F, 0.0F));
		bone2.addOrReplaceChild("bone2_cube10", CubeListBuilder.create().texOffs(4, 15).addBox(0.0F, -2.0F, -1.0F, 0.0F, 4.0F, 1.0F), PartPose.offsetAndRotation(-2.0F, 0.0F, -2.0F, 0.0F, 0.34907F, 0.0F));
		bone2.addOrReplaceChild("bone2_cube11", CubeListBuilder.create().texOffs(10, 14).addBox(0.0F, -2.0F, -1.0F, 0.0F, 4.0F, 1.0F), PartPose.offsetAndRotation(2.0F, 0.0F, 2.0F, 0.0F, -0.3927F, 0.0F));
		bone2.addOrReplaceChild("bone2_cube12", CubeListBuilder.create().texOffs(6, 15).addBox(0.0F, -2.0F, -1.0F, 0.0F, 4.0F, 1.0F), PartPose.offsetAndRotation(2.0F, 0.0F, 1.0F, 0.0F, -0.3927F, 0.0F));
		bone2.addOrReplaceChild("bone2_cube13", CubeListBuilder.create().texOffs(8, 15).addBox(0.0F, -2.0F, -1.0F, 0.0F, 4.0F, 1.0F), PartPose.offsetAndRotation(2.0F, 0.0F, 0.0F, 0.0F, -0.3927F, 0.0F));
		bone2.addOrReplaceChild("bone2_cube14", CubeListBuilder.create().texOffs(16, 14).addBox(0.0F, -2.0F, -1.0F, 0.0F, 4.0F, 1.0F), PartPose.offsetAndRotation(2.0F, 0.0F, -2.0F, 0.0F, -0.3927F, 0.0F));
		bone2.addOrReplaceChild("bone2_cube15", CubeListBuilder.create().texOffs(18, 10).addBox(0.0F, -2.0F, -1.0F, 0.0F, 4.0F, 1.0F), PartPose.offsetAndRotation(2.0F, 0.0F, -1.0F, 0.0F, -0.3927F, 0.0F));
		PartDefinition bone3 = flip.addOrReplaceChild("bone3", CubeListBuilder.create().texOffs(18, 15).addBox(0.0F, 0.0F, -0.5F, 1.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(1.0F, -1.0F, -3.5F, 0.0F, 0.0F, 0.0F));
		PartDefinition bone4 = flip.addOrReplaceChild("bone4", CubeListBuilder.create().texOffs(18, 17).addBox(-1.0F, 0.0F, -0.5F, 1.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(-1.0F, -1.0F, -3.5F, 0.0F, 0.0F, 0.0F));
		PartDefinition bone5 = flip.addOrReplaceChild("bone5", CubeListBuilder.create().texOffs(10, 19).addBox(-1.0F, 0.0F, -0.5F, 1.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(-1.0F, -1.0F, 1.5F, 0.0F, 0.0F, 0.0F));
		PartDefinition bone6 = flip.addOrReplaceChild("bone6", CubeListBuilder.create().texOffs(14, 19).addBox(0.0F, 0.0F, -0.5F, 1.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(1.0F, -1.0F, 1.5F, 0.0F, 0.0F, 0.0F));
		return LayerDefinition.create(mesh, 32, 32);
	}

	@Override
	public void setupAnim(HedgehogRenderState state) {
		super.setupAnim(state);
		this.resetPose();

		float curl = state.curl;
		float roll = state.roll;
		float walk = Math.clamp(state.walkAnimationSpeed * 2.0F, 0.0F, 1.0F) * (1.0F - curl);
		float phase = state.walkAnimationPos * 0.6662F;
		float s = Mth.sin(phase);

		// walk: diagonal legs swing together, head and body sway against each other
		Pose walkHead = new Pose(0, 0, 0, 0, 0, SWAY_DEG * s * walk);
		Pose walkBody = new Pose(0, 0, 0, 0, 0, -SWAY_DEG * s * walk);
		Pose walkLeg3 = new Pose(0, 0, 0, -LEG_SWING_DEG * s * walk, 0, 0);
		Pose walkLeg4 = new Pose(0, 0, 0, LEG_SWING_DEG * s * walk, 0, 0);
		Pose walkLeg5 = new Pose(0, 0, 0, -LEG_SWING_DEG * s * walk, 0, 0);
		Pose walkLeg6 = new Pose(0, 0, 0, LEG_SWING_DEG * s * walk, 0, 0);

		// "Tame" animation: head wiggle
		float tameWiggle = state.tameAnim > 0.0F ? -12.5F * Mth.sin(state.tameAnim * Mth.TWO_PI) : 0.0F;
		walkHead = new Pose(walkHead.x(), walkHead.y(), walkHead.z(), walkHead.rx(), walkHead.ry(), walkHead.rz() + tameWiggle);

		apply(this.head, walkHead.lerp(BALL_HEAD, curl).lerp(ROLL_HEAD, roll));
		Pose bodyPose = walkBody.lerp(BALL_BODY, curl).lerp(ROLL_BODY, roll);
		bodyPose = new Pose(bodyPose.x(), bodyPose.y(), bodyPose.z(), bodyPose.rx() + state.rollSpin * roll,
			bodyPose.ry(), bodyPose.rz());
		apply(this.body, bodyPose);
		apply(this.leg3, walkLeg3.lerp(BALL_LEG3, curl).lerp(ROLL_LEG3, roll));
		apply(this.leg4, walkLeg4.lerp(BALL_LEG4, curl).lerp(ROLL_LEG4, roll));
		apply(this.leg5, walkLeg5.lerp(BALL_LEG5, curl).lerp(ROLL_LEG5, roll));
		apply(this.leg6, walkLeg6.lerp(BALL_LEG6, curl).lerp(ROLL_LEG6, roll));
	}

	/** Adds a Blockbench-space pose offset to a part (the model frame has x and y mirrored). */
	private static void apply(ModelPart part, Pose p) {
		part.x += -p.x();
		part.y += -p.y();
		part.z += p.z();
		part.xRot += -p.rx() * Mth.DEG_TO_RAD;
		part.yRot += -p.ry() * Mth.DEG_TO_RAD;
		part.zRot += p.rz() * Mth.DEG_TO_RAD;
	}
}
