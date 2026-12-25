package net.heuterra.client;

import net.heuterra.HeuterraMod;
import net.heuterra.entity.Hedgehog;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class HedgehogRenderer extends MobRenderer<Hedgehog, HedgehogRenderState, HedgehogModel> {
	private static final Identifier TEXTURE =
		Identifier.fromNamespaceAndPath(HeuterraMod.MOD_ID, "textures/entity/hedgehog.png");

	public HedgehogRenderer(EntityRendererProvider.Context context) {
		super(context, new HedgehogModel(context.bakeLayer(HedgehogModel.LAYER)), 0.25F);
	}

	@Override
	public HedgehogRenderState createRenderState() {
		return new HedgehogRenderState();
	}

	@Override
	public void extractRenderState(Hedgehog hedgehog, HedgehogRenderState state, float partialTick) {
		super.extractRenderState(hedgehog, state, partialTick);
		state.curl = hedgehog.getCurl(partialTick);
		state.roll = hedgehog.getRoll(partialTick);
		state.rollSpin = hedgehog.getRollSpin(partialTick);
		state.tameAnim = hedgehog.getTameAnim(partialTick);
	}

	@Override
	public Identifier getTextureLocation(HedgehogRenderState state) {
		return TEXTURE;
	}
}
