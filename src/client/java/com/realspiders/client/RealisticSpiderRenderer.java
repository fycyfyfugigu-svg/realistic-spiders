package com.realspiders.client;

import com.realspiders.RealisticSpiders;
import com.realspiders.SpiderSpecies;
import com.realspiders.entity.RealisticSpiderEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

public class RealisticSpiderRenderer
	extends MobEntityRenderer<RealisticSpiderEntity, LivingEntityRenderState, RealisticSpiderModel> {

	private final SpiderSpecies species;
	private final Identifier texture;

	public RealisticSpiderRenderer(EntityRendererFactory.Context context, SpiderSpecies species) {
		super(context, new RealisticSpiderModel(context.getPart(RealisticSpiderModel.LAYER)), 0.55f * species.scaleXZ);
		this.species = species;
		this.texture = Identifier.of(RealisticSpiders.MOD_ID, "textures/entity/" + species.id + ".png");
	}

	@Override
	public Identifier getTexture(LivingEntityRenderState state) {
		return this.texture;
	}

	@Override
	public LivingEntityRenderState createRenderState() {
		return new LivingEntityRenderState();
	}

	@Override
	protected void scale(LivingEntityRenderState state, MatrixStack matrices) {
		matrices.scale(species.scaleXZ, species.scaleY, species.scaleXZ);
	}
}
