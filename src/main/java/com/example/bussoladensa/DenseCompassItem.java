package com.example.bussoladensa;

import java.util.Locale;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public class DenseCompassItem extends Item {
	public DenseCompassItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		// ItemCooldowns é o nome oficial (Mojang) do ItemCooldownManager.
		player.getCooldowns().addCooldown(stack, Config.COOLDOWN_TICKS);

		// O escaneamento roda só no servidor; o componente é sincronizado com o cliente.
		if (!level.isClientSide()) {
			scan(level, player, stack);
		}
		return InteractionResult.SUCCESS;
	}

	private void scan(Level level, Player player, ItemStack stack) {
		Vec3 center = player.getBoundingBox().getCenter();
		int startX = CompassMath.scanStart(center.x, Config.SCAN_SIZE);
		int startY = CompassMath.scanStart(center.y, Config.SCAN_SIZE);
		int startZ = CompassMath.scanStart(center.z, Config.SCAN_SIZE);

		BlockPos nearest = null;
		double nearestDistanceSqr = Double.MAX_VALUE;
		BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

		for (int x = startX; x < startX + Config.SCAN_SIZE; x++) {
			for (int y = startY; y < startY + Config.SCAN_SIZE; y++) {
				for (int z = startZ; z < startZ + Config.SCAN_SIZE; z++) {
					cursor.set(x, y, z);
					if (!level.isLoaded(cursor) || !isDiamondOre(level.getBlockState(cursor))) {
						continue;
					}
					double distanceSqr = center.distanceToSqr(x + 0.5, y + 0.5, z + 0.5);
					if (distanceSqr < nearestDistanceSqr) {
						nearestDistanceSqr = distanceSqr;
						nearest = cursor.immutable();
					}
				}
			}
		}

		if (nearest == null) {
			stack.remove(ModComponents.TARGET);
			player.sendOverlayMessage(Component.translatable("message.bussola_densa.not_found"));
			playSound(level, player, 0.6F);
		} else {
			stack.set(ModComponents.TARGET, GlobalPos.of(level.dimension(), nearest));
			String distance = String.format(Locale.ROOT, "%.1f", Math.sqrt(nearestDistanceSqr));
			player.sendOverlayMessage(Component.translatable("message.bussola_densa.found", distance));
			playSound(level, player, 1.4F);
		}
	}

	private static void playSound(Level level, Player player, float pitch) {
		level.playSound(null, player.getX(), player.getY(), player.getZ(),
				SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.4F, pitch);
	}

	/** Roda no servidor a cada tick enquanto a bússola estiver no inventário. */
	@Override
	public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, @Nullable EquipmentSlot slot) {
		GlobalPos target = stack.get(ModComponents.TARGET);
		// Só confere o bloco na mesma dimensão e com o chunk carregado,
		// para não apagar o alvo por engano quando o jogador está longe.
		if (target == null || !target.dimension().equals(level.dimension()) || !level.isLoaded(target.pos())) {
			return;
		}
		if (!isDiamondOre(level.getBlockState(target.pos()))) {
			stack.remove(ModComponents.TARGET);
			if (entity instanceof Player player) {
				player.sendOverlayMessage(Component.translatable("message.bussola_densa.target_lost"));
			}
		}
	}

	private static boolean isDiamondOre(BlockState state) {
		return state.is(Blocks.DIAMOND_ORE) || state.is(Blocks.DEEPSLATE_DIAMOND_ORE);
	}
}
