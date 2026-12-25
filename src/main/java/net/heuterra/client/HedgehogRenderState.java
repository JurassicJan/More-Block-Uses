package net.heuterra.client;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class HedgehogRenderState extends LivingEntityRenderState {
	/** 0 = walking, 1 = curled up into a ball. */
	public float curl;
	/** 0 = ball/walking, 1 = rolling. */
	public float roll;
	/** Spin of the rolling body in degrees. */
	public float rollSpin;
	/** 0 = off, otherwise progress 0..1 of the tame wiggle. */
	public float tameAnim;
}
