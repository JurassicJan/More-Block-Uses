package net.heuterra;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Shears cut the red band off hay bales; red ribbons can be put on any block.
 * Ribbons are block_display entities (tag "heuterra_ribbon") placed on the block's shape.
 */
public final class RibbonHandler {
	private static final String TAG = "heuterra_ribbon";

	private RibbonHandler() {}

	public static void register() {
		UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
			ItemStack stack = player.getItemInHand(hand);
			boolean shears = stack.is(Items.SHEARS);
			boolean ribbon = stack.is(ModItems.RED_RIBBON);
			if (!shears && !ribbon) {
				return InteractionResult.PASS;
			}
			BlockPos pos = hit.getBlockPos();
			BlockState state = level.getBlockState(pos);

			if (shears) {
				boolean hasRibbon = !level.isClientSide() && findRibbon(level, pos) != null;
				boolean hay = state.is(Blocks.HAY_BLOCK);
				if (level.isClientSide()) {
					return hay ? InteractionResult.SUCCESS : InteractionResult.PASS;
				}
				if (hasRibbon) {
					removeRibbon((ServerLevel) level, pos);
					Block.popResource(level, pos, new ItemStack(ModItems.RED_RIBBON, 1));
				} else if (hay) {
					level.setBlockAndUpdate(pos, ModBlocks.BANDLESS_HAY_BLOCK.defaultBlockState());
					Block.popResource(level, pos, new ItemStack(ModItems.RED_RIBBON, 2));
				} else {
					return InteractionResult.PASS;
				}
				level.playSound(null, pos, SoundEvents.SHEEP_SHEAR, SoundSource.BLOCKS, 1.0F, 1.0F);
				stack.hurtAndBreak(1, player, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
				return InteractionResult.SUCCESS;
			}

			// ribbon in hand
			if (level.isClientSide()) {
				return InteractionResult.SUCCESS;
			}
			if (addRibbon((ServerLevel) level, pos)) {
				level.playSound(null, pos, SoundEvents.SHEEP_SHEAR, SoundSource.BLOCKS, 0.6F, 1.6F);
				if (!player.hasInfiniteMaterials()) {
					stack.shrink(1);
				}
				return InteractionResult.SUCCESS;
			}
			return InteractionResult.FAIL;
		});

		// If the block under a ribbon disappears, drop the ribbon item and remove the entity.
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (server.getTickCount() % 40 != 0) {
				return;
			}
			for (ServerLevel sl : server.getAllLevels()) {
				List<? extends Display.BlockDisplay> ribbons = sl.getEntities(
					EntityTypeTest.forClass(Display.BlockDisplay.class),
					d -> d.getBlockState().is(ModBlocks.RIBBON_BAND));
				for (Display.BlockDisplay d : ribbons) {
					BlockPos p = d.blockPosition();
					if (!sl.isLoaded(p)) {
						continue;
					}
					BlockState s = sl.getBlockState(p);
					if (s.isAir() || s.getShape(sl, p).isEmpty()) {
						Block.popResource(sl, p, new ItemStack(ModItems.RED_RIBBON, 1));
						d.discard();
					}
				}
			}
		});
	}

	private static Display.BlockDisplay findRibbon(net.minecraft.world.level.Level level, BlockPos pos) {
		List<Display.BlockDisplay> found = level.getEntitiesOfClass(Display.BlockDisplay.class,
			new AABB(pos).inflate(0.5),
			e -> e.getBlockState().is(ModBlocks.RIBBON_BAND) && e.blockPosition().equals(pos));
		return found.isEmpty() ? null : found.get(0);
	}

	private static void removeRibbon(ServerLevel level, BlockPos pos) {
		Display.BlockDisplay d = findRibbon(level, pos);
		if (d != null) {
			d.discard();
		}
	}

	private static boolean addRibbon(ServerLevel level, BlockPos pos) {
		if (findRibbon(level, pos) != null) {
			return false;
		}
		BlockState state = level.getBlockState(pos);
		VoxelShape shape = state.getShape(level, pos);
		if (state.isAir() || shape.isEmpty()) {
			return false;
		}
		AABB b = shape.bounds();
		double e = 0.002;
		String cmd = String.format(Locale.ROOT,
			"summon minecraft:block_display %d.0 %d.0 %d.0 {Tags:[\"%s\"],block_state:{Name:\"%s:ribbon_band\"},"
				+ "transformation:{left_rotation:[0f,0f,0f,1f],right_rotation:[0f,0f,0f,1f],"
				+ "translation:[%.4ff,%.4ff,%.4ff],scale:[%.4ff,%.4ff,%.4ff]}}",
			pos.getX(), pos.getY(), pos.getZ(), TAG, HeuterraMod.MOD_ID,
			b.minX - e / 2, b.minY - e / 2, b.minZ - e / 2,
			b.getXsize() + e, b.getYsize() + e, b.getZsize() + e);
		var server = level.getServer();
		server.getCommands().performPrefixedCommand(
			server.createCommandSourceStack().withLevel(level).withSuppressedOutput(), cmd);
		return findRibbon(level, pos) != null;
	}
}
