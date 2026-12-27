package net.heuterra.entity;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;

import net.heuterra.ModEntities;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Hedgehog: spawns alone in forests, curls up when attacked, can be tamed with any mushroom
 * and then rolls through enemies of its owner.
 */
public class Hedgehog extends TamableAnimal {
	public static final int STATE_NORMAL = 0;
	/** Defensive: curled up, immobile for a few seconds after being hit. */
	public static final int STATE_CURLED = 1;
	/** Attack dash: rolling through the target. */
	public static final int STATE_ROLLING = 2;
	/** Ball without being defensive (wind-up and recovery of the roll attack). */
	public static final int STATE_BALL = 3;

	private static final EntityDataAccessor<Integer> DATA_STATE =
		SynchedEntityData.defineId(Hedgehog.class, EntityDataSerializers.INT);

	private static final int WILD_CURL_TICKS = 100;
	private static final int TAMED_CURL_TICKS = 40;
	private static final int TAME_ANIM_TICKS = 15;
	private static final float ROLL_SPIN_PER_TICK = 45.0F;

	private int curlTicks;
	private int tameAnimTicks;

	// smoothly animated values (used by the renderer, updated on client and server)
	private float curl;
	private float curlO;
	private float roll;
	private float rollO;
	private float rollSpin;
	private float rollSpinO;

	public Hedgehog(EntityType<? extends Hedgehog> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Animal.createAnimalAttributes()
			.add(Attributes.MAX_HEALTH, 10.0D)
			.add(Attributes.MOVEMENT_SPEED, 0.22D)
			.add(Attributes.ATTACK_DAMAGE, 3.0D);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(DATA_STATE, STATE_NORMAL);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new CurledGoal(this));
		this.goalSelector.addGoal(2, new SitWhenOrderedToGoal(this));
		this.goalSelector.addGoal(3, new RollAttackGoal(this));
		this.goalSelector.addGoal(4, new FollowOwnerGoal(this, 1.1D, 8.0F, 2.0F));
		this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8D));
		this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 6.0F));
		this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));

		this.targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
	}

	// ---------------------------------------------------------------- state

	public int getState() {
		return this.entityData.get(DATA_STATE);
	}

	public void setState(int state) {
		this.entityData.set(DATA_STATE, state);
	}

	private void curlUp(int ticks) {
		this.curlTicks = ticks;
		if (getState() != STATE_CURLED) {
			setState(STATE_CURLED);
			getNavigation().stop();
			setTarget(null);
		}
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		boolean hurt = super.hurtServer(level, source, amount);
		if (hurt && source.getEntity() != null && !isDeadOrDying()) {
			int state = getState();
			// do not interrupt an attack roll of a tamed hedgehog
			if (state == STATE_NORMAL || state == STATE_CURLED) {
				curlUp(isTame() ? TAMED_CURL_TICKS : WILD_CURL_TICKS);
			}
		}
		return hurt;
	}

	@Override
	public void aiStep() {
		super.aiStep();

		int state = getState();
		if (!level().isClientSide() && state == STATE_CURLED && --this.curlTicks <= 0) {
			setState(STATE_NORMAL);
		}

		this.curlO = this.curl;
		this.rollO = this.roll;
		this.rollSpinO = this.rollSpin;

		boolean ball = state != STATE_NORMAL || isInSittingPose();
		this.curl += Math.clamp((ball ? 1.0F : 0.0F) - this.curl, -0.15F, 0.15F);
		this.roll += Math.clamp((state == STATE_ROLLING ? 1.0F : 0.0F) - this.roll, -0.25F, 0.25F);
		if (state == STATE_ROLLING) {
			this.rollSpin += ROLL_SPIN_PER_TICK;
		} else if (this.roll <= 0.0F) {
			this.rollSpin = 0.0F;
			this.rollSpinO = 0.0F;
		}
		if (this.tameAnimTicks > 0) {
			this.tameAnimTicks--;
		}
	}

	@Override
	public void handleEntityEvent(byte id) {
		if (id == 7) {
			this.tameAnimTicks = TAME_ANIM_TICKS;
		}
		super.handleEntityEvent(id);
	}

	// values for the renderer
	public float getCurl(float partialTick) {
		return Mth.lerp(partialTick, this.curlO, this.curl);
	}

	public float getRoll(float partialTick) {
		return Mth.lerp(partialTick, this.rollO, this.roll);
	}

	public float getRollSpin(float partialTick) {
		return Mth.lerp(partialTick, this.rollSpinO, this.rollSpin);
	}

	/** 0 when not playing, otherwise progress 0..1 of the tame animation. */
	public float getTameAnim(float partialTick) {
		if (this.tameAnimTicks <= 0) {
			return 0.0F;
		}
		float t = (TAME_ANIM_TICKS - (this.tameAnimTicks - partialTick)) / (float) TAME_ANIM_TICKS;
		return Math.clamp(t, 0.001F, 1.0F);
	}

	// ---------------------------------------------------------------- taming

	private static boolean isMushroom(ItemStack stack) {
		return stack.is(Items.BROWN_MUSHROOM)
			|| stack.is(Items.RED_MUSHROOM)
			|| stack.is(Items.SHELF_MUSHROOM)
			|| stack.is(Items.CRIMSON_FUNGUS)
			|| stack.is(Items.WARPED_FUNGUS);
	}

	@Override
	public InteractionResult mobInteract(Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (isMushroom(stack)) {
			if (!isTame()) {
				if (!level().isClientSide()) {
					stack.consume(1, player);
					if (this.random.nextInt(3) == 0) {
						tame(player);
						getNavigation().stop();
						setTarget(null);
						setOrderedToSit(false);
						level().broadcastEntityEvent(this, (byte) 7);
					} else {
						level().broadcastEntityEvent(this, (byte) 6);
					}
				}
				return InteractionResult.SUCCESS;
			}
			if (getHealth() < getMaxHealth()) {
				if (!level().isClientSide()) {
					stack.consume(1, player);
					heal(4.0F);
				}
				return InteractionResult.SUCCESS;
			}
		}

		InteractionResult result = super.mobInteract(player, hand);
		if (!result.consumesAction() && isTame() && isOwnedBy(player)) {
			if (!level().isClientSide()) {
				setOrderedToSit(!isOrderedToSit());
				getNavigation().stop();
				setTarget(null);
			}
			return InteractionResult.SUCCESS;
		}
		return result;
	}

	/** Tamed hedgehogs can be bred with leaves (any leaf block). */
	@Override
	public boolean isFood(ItemStack stack) {
		return isTame() && stack.is(ItemTags.LEAVES);
	}

	@Override
	public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
		Hedgehog baby = ModEntities.HEDGEHOG.create(level, EntitySpawnReason.BREEDING);
		if (baby != null && getOwnerReference() != null) {
			baby.setOwnerReference(getOwnerReference());
			baby.setTame(true, true);
		}
		return baby;
	}

	// ---------------------------------------------------------------- sounds

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.RABBIT_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.RABBIT_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.RABBIT_DEATH;
	}

	// ---------------------------------------------------------------- goals

	/** Keeps the hedgehog still while it is curled up. */
	private static final class CurledGoal extends Goal {
		private final Hedgehog hedgehog;

		CurledGoal(Hedgehog hedgehog) {
			this.hedgehog = hedgehog;
			setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.JUMP, Goal.Flag.LOOK));
		}

		@Override
		public boolean canUse() {
			return this.hedgehog.getState() == STATE_CURLED;
		}

		@Override
		public boolean canContinueToUse() {
			return this.hedgehog.getState() == STATE_CURLED;
		}

		@Override
		public void start() {
			this.hedgehog.getNavigation().stop();
		}

		@Override
		public boolean requiresUpdateEveryTick() {
			return true;
		}

		@Override
		public void tick() {
			this.hedgehog.getNavigation().stop();
		}
	}

	/** Tamed hedgehog: curls into a ball, then rolls straight through its target. */
	private static final class RollAttackGoal extends Goal {
		private static final int WINDUP_TICKS = 12;
		private static final int RECOVER_TICKS = 20;
		private static final int COOLDOWN_TICKS = 25;
		private static final double SPEED = 0.4D;
		private static final double MAX_DISTANCE_SQR = 16.0D * 16.0D;

		private final Hedgehog hedgehog;
		private final Set<Integer> hit = new HashSet<>();
		private int phase; // 0 wind-up, 1 dash, 2 recover, 3 done
		private int ticks;
		private int dashTicks;
		private Vec3 dir = Vec3.ZERO;
		private int nextAllowedTick;

		RollAttackGoal(Hedgehog hedgehog) {
			this.hedgehog = hedgehog;
			setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.JUMP, Goal.Flag.LOOK));
		}

		@Override
		public boolean canUse() {
			LivingEntity target = this.hedgehog.getTarget();
			return target != null
				&& target.isAlive()
				&& this.hedgehog.tickCount >= this.nextAllowedTick
				&& this.hedgehog.getState() != STATE_CURLED
				&& !this.hedgehog.isOrderedToSit()
				&& this.hedgehog.onGround()
				&& this.hedgehog.distanceToSqr(target) < MAX_DISTANCE_SQR;
		}

		@Override
		public boolean canContinueToUse() {
			return this.phase < 3
				&& this.hedgehog.getState() != STATE_CURLED
				&& !this.hedgehog.isDeadOrDying();
		}

		@Override
		public boolean requiresUpdateEveryTick() {
			return true;
		}

		@Override
		public void start() {
			this.phase = 0;
			this.ticks = 0;
			this.hit.clear();
			this.hedgehog.getNavigation().stop();
			this.hedgehog.setState(STATE_BALL);
		}

		@Override
		public void stop() {
			if (this.hedgehog.getState() != STATE_CURLED) {
				this.hedgehog.setState(STATE_NORMAL);
			}
			this.hedgehog.getNavigation().stop();
			this.nextAllowedTick = this.hedgehog.tickCount + COOLDOWN_TICKS;
		}

		@Override
		public void tick() {
			LivingEntity target = this.hedgehog.getTarget();
			this.ticks++;

			if (this.phase == 0) {
				if (target == null || !target.isAlive()) {
					this.phase = 3;
					return;
				}
				this.hedgehog.getLookControl().setLookAt(target, 40.0F, 40.0F);
				if (this.ticks >= WINDUP_TICKS) {
					startDash(target);
				}
			} else if (this.phase == 1) {
				dash(target);
			} else if (this.phase == 2) {
				if (this.ticks >= RECOVER_TICKS) {
					this.phase = 3;
				}
			}
		}

		private void startDash(LivingEntity target) {
			Vec3 delta = target.position().subtract(this.hedgehog.position());
			Vec3 flat = new Vec3(delta.x, 0.0D, delta.z);
			double dist = flat.length();
			this.dir = dist < 1.0E-3D ? Vec3.directionFromRotation(0.0F, this.hedgehog.getYRot()).multiply(1, 0, 1).normalize()
				: flat.scale(1.0D / dist);
			this.dashTicks = Math.clamp((int) Math.ceil((dist + 2.5D) / SPEED), 6, 45);
			this.phase = 1;
			this.ticks = 0;
			this.hedgehog.setState(STATE_ROLLING);
			this.hedgehog.playSound(SoundEvents.RABBIT_ATTACK, 1.0F, 1.4F);
		}

		private void dash(LivingEntity target) {
			Vec3 motion = this.hedgehog.getDeltaMovement();
			this.hedgehog.setDeltaMovement(this.dir.x * SPEED, motion.y, this.dir.z * SPEED);
			float yaw = (float) (Mth.atan2(this.dir.z, this.dir.x) * Mth.RAD_TO_DEG) - 90.0F;
			this.hedgehog.setYRot(yaw);
			this.hedgehog.yBodyRot = yaw;
			this.hedgehog.yHeadRot = yaw;

			if (target != null && this.hedgehog.level() instanceof ServerLevel serverLevel) {
				AABB box = this.hedgehog.getBoundingBox().inflate(0.35D, 0.2D, 0.35D);
				if (target.isAlive() && !this.hit.contains(target.getId()) && box.intersects(target.getBoundingBox())) {
					this.hit.add(target.getId());
					this.hedgehog.doHurtTarget(serverLevel, target);
				}
			}

			boolean blocked = this.hedgehog.horizontalCollision && this.ticks > 3;
			if (this.ticks >= this.dashTicks || blocked) {
				this.phase = 2;
				this.ticks = 0;
				this.hedgehog.setState(STATE_BALL);
			}
		}
	}
}
