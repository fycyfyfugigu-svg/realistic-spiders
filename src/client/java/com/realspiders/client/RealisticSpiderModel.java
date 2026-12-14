package com.realspiders.client;

import com.realspiders.RealisticSpiders;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

/**
 * Anatomically structured spider:
 *  - cephalothorax (carapace) + separate head region with eyes
 *  - big abdomen, tilted slightly upward
 *  - chelicerae (fangs) and pedipalps (feeler "mini-legs") that move
 *  - 8 legs, each with TWO segments (femur + tibia/tarsus) and a knee joint
 *
 * Texture layout (64x64) is documented in tools/generate_textures.py.
 */
public class RealisticSpiderModel extends EntityModel<LivingEntityRenderState> {
	public static final EntityModelLayer LAYER =
		new EntityModelLayer(Identifier.of(RealisticSpiders.MOD_ID, "realistic_spider"), "main");

	// Base pose of the legs, from front (0) to back (3). Right side values; the left side is mirrored.
	private static final float[] LEG_YAW = {-0.80f, -0.32f, 0.28f, 0.75f};
	private static final float[] LEG_Z = {-3.5f, -2.0f, -0.5f, 1.0f};
	private static final float UPPER_ROLL = 0.9f;   // femur raised above the body
	private static final float LOWER_ROLL = -2.15f; // knee bends the tibia down to the ground

	private final ModelPart head;
	private final ModelPart abdomen;
	private final ModelPart palpRight;
	private final ModelPart palpLeft;
	/** index 0..3 = right legs front->back, 4..7 = left legs front->back */
	private final ModelPart[] upper = new ModelPart[8];
	private final ModelPart[] lower = new ModelPart[8];

	public RealisticSpiderModel(ModelPart root) {
		super(root);
		this.head = root.getChild("head");
		this.abdomen = root.getChild("abdomen");
		this.palpRight = this.head.getChild("palp_right");
		this.palpLeft = this.head.getChild("palp_left");
		for (int i = 0; i < 8; i++) {
			this.upper[i] = root.getChild("leg_" + i);
			this.lower[i] = this.upper[i].getChild("lower");
		}
	}

	public static TexturedModelData getTexturedModelData() {
		ModelData data = new ModelData();
		ModelPartData root = data.getRoot();

		// Cephalothorax: uv (0,0), size 6x4x7
		root.addChild("thorax",
			ModelPartBuilder.create().uv(0, 0).cuboid(-3, -2, -4, 6, 4, 7),
			ModelTransform.pivot(0, 16, -1));

		// Head region with eyes: uv (0,12), size 4x3x3
		ModelPartData head = root.addChild("head",
			ModelPartBuilder.create().uv(0, 12).cuboid(-2, -1.5f, -3, 4, 3, 3),
			ModelTransform.pivot(0, 16.5f, -5));

		// Chelicerae (fangs): uv (30,12), size 1x2x1
		head.addChild("fang_right",
			ModelPartBuilder.create().uv(30, 12).cuboid(-0.5f, 0, -0.5f, 1, 2, 1),
			ModelTransform.pivot(-1, 0.5f, -3.5f));
		head.addChild("fang_left",
			ModelPartBuilder.create().uv(30, 12).mirrored().cuboid(-0.5f, 0, -0.5f, 1, 2, 1),
			ModelTransform.pivot(1, 0.5f, -3.5f));

		// Pedipalps: uv (40,12), size 1x1x4
		head.addChild("palp_right",
			ModelPartBuilder.create().uv(40, 12).cuboid(-0.5f, -0.5f, -4, 1, 1, 4),
			ModelTransform.of(-1.6f, 1.0f, -3.0f, 0.35f, 0.15f, 0));
		head.addChild("palp_left",
			ModelPartBuilder.create().uv(40, 12).mirrored().cuboid(-0.5f, -0.5f, -4, 1, 1, 4),
			ModelTransform.of(1.6f, 1.0f, -3.0f, 0.35f, -0.15f, 0));

		// Abdomen: uv (0,20), size 8x7x11, raised at the back
		root.addChild("abdomen",
			ModelPartBuilder.create().uv(0, 20).cuboid(-4, -4, 0, 8, 7, 11),
			ModelTransform.of(0, 16, 2, 0.25f, 0, 0));

		// Legs
		for (int i = 0; i < 4; i++) {
			// right side (-x)
			ModelPartData right = root.addChild("leg_" + i,
				ModelPartBuilder.create().uv(0, 40).cuboid(-7, -1, -1, 7, 2, 2),
				ModelTransform.of(-3, 17, LEG_Z[i], 0, LEG_YAW[i], UPPER_ROLL));
			right.addChild("lower",
				ModelPartBuilder.create().uv(20, 40).cuboid(-13, -0.5f, -0.5f, 13, 1, 1),
				ModelTransform.of(-7, 0, 0, 0, 0, LOWER_ROLL));

			// left side (+x), mirrored
			ModelPartData left = root.addChild("leg_" + (i + 4),
				ModelPartBuilder.create().uv(0, 40).mirrored().cuboid(0, -1, -1, 7, 2, 2),
				ModelTransform.of(3, 17, LEG_Z[i], 0, -LEG_YAW[i], -UPPER_ROLL));
			left.addChild("lower",
				ModelPartBuilder.create().uv(20, 40).mirrored().cuboid(0, -0.5f, -0.5f, 13, 1, 1),
				ModelTransform.of(7, 0, 0, 0, 0, -LOWER_ROLL));
		}

		return TexturedModelData.of(data, 64, 64);
	}

	@Override
	public void setAngles(LivingEntityRenderState state) {
		super.setAngles(state);

		float age = state.age;
		float amp = Math.min(1.0f, state.limbAmplitudeMultiplier * 1.6f);
		float t = state.limbFrequency * 0.6662f * 2.0f;

		// The spider watches what it looks at (jumping spiders especially).
		this.head.yaw = MathHelper.clamp(state.yawDegrees, -50.0f, 50.0f) * ((float) Math.PI / 180f) * 0.8f;
		this.head.pitch = MathHelper.clamp(state.pitch, -30.0f, 30.0f) * ((float) Math.PI / 180f) * 0.6f;

		// Breathing abdomen
		this.abdomen.pitch = 0.25f + MathHelper.sin(age * 0.08f) * 0.015f;

		// Pedipalps constantly "taste" the air
		this.palpRight.pitch = 0.35f + MathHelper.sin(age * 0.25f) * 0.12f;
		this.palpLeft.pitch = 0.35f + MathHelper.sin(age * 0.25f + 1.7f) * 0.12f;

		for (int i = 0; i < 4; i++) {
			// Alternating tetrapod gait: neighbouring legs, and opposite sides, are half a cycle apart.
			float phaseR = (i % 2 == 0) ? 0.0f : (float) Math.PI;
			float phaseL = phaseR + (float) Math.PI;

			float yawR = -(MathHelper.cos(t + phaseR) * 0.4f) * amp;
			float liftR = Math.max(0.0f, MathHelper.sin(t + phaseR)) * 0.55f * amp;
			float yawL = -(MathHelper.cos(t + phaseL) * 0.4f) * amp;
			float liftL = Math.max(0.0f, MathHelper.sin(t + phaseL)) * 0.55f * amp;

			// Tiny idle twitches so a standing spider never looks frozen
			float twitchR = MathHelper.sin(age * 0.11f + i * 1.3f) * 0.03f;
			float twitchL = MathHelper.sin(age * 0.11f + i * 1.3f + 2.0f) * 0.03f;

			this.upper[i].yaw = LEG_YAW[i] + yawR;
			this.upper[i].roll = UPPER_ROLL + liftR + twitchR;
			this.lower[i].roll = LOWER_ROLL;

			this.upper[i + 4].yaw = -LEG_YAW[i] - yawL;
			this.upper[i + 4].roll = -(UPPER_ROLL + liftL + twitchL);
			this.lower[i + 4].roll = -LOWER_ROLL;
		}
	}
}
