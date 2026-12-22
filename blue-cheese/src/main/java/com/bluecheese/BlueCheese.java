package com.bluecheese;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.client.player.ClientPlayerBlockBreakEvents;

/**
 * Blue Cheese: client-side mining helpers.
 *
 * <ul>
 * <li>{@link OreVeinMiner}: breaking one ore block with a pickaxe mines the whole connected vein.</li>
 * <li>{@link TunnelMiner}: breaking a block with a pickaxe also breaks the 3x3 square around it.</li>
 * </ul>
 *
 * <p>Both features keep the key mapping names of the separate mods they came from, so key bindings saved in
 * {@code options.txt} carry over.
 */
public final class BlueCheese implements ClientModInitializer {
	/** Stop when the tool has this much durability left, so the pickaxe never breaks. */
	static final int MIN_DURABILITY_LEFT = 2;

	@Override
	public void onInitializeClient() {
		KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("bluecheese", "main"));
		OreVeinMiner.registerKey(category);
		TunnelMiner.registerKey(category);

		ClientPlayerBlockBreakEvents.AFTER.register(BlueCheese::onBlockBroken);
		ClientTickEvents.END_CLIENT_TICK.register(BlueCheese::onEndTick);
	}

	/** Whether blocks are currently being mined block by block; used to suppress vanilla attack handling. */
	public static boolean isMining() {
		return OreVeinMiner.isMining() || TunnelMiner.isMining();
	}

	private static void onBlockBroken(ClientLevel level, LocalPlayer player, BlockPos pos, BlockState state) {
		// Blocks broken by either feature must not start the other one (e.g. a 3x3 around every vein block).
		if (OreVeinMiner.isQueued(pos) || TunnelMiner.isQueued(pos)) return;

		OreVeinMiner.onBlockBroken(level, player, pos, state);
		TunnelMiner.onBlockBroken(level, player, pos, state);
	}

	private static void onEndTick(Minecraft client) {
		OreVeinMiner.handleKey(client);
		TunnelMiner.handleKey(client);

		// Only one feature can drive the client's block breaking at a time: finish the tunnel first, then the vein.
		if (TunnelMiner.isMining()) {
			TunnelMiner.tick(client);
		} else if (OreVeinMiner.isMining()) {
			OreVeinMiner.tick(client);
		}
	}

	static boolean isToolLow(ItemStack tool) {
		return tool.isDamageableItem() && tool.getMaxDamage() - tool.getDamageValue() <= MIN_DURABILITY_LEFT;
	}

	/** Whether the job can keep running: player alive in the same level, no screen open. */
	static boolean canContinue(Minecraft client, ClientLevel jobLevel) {
		LocalPlayer player = client.player;
		return player != null && client.level == jobLevel && client.gameMode != null && player.isAlive() && client.mouseHandler.isMouseGrabbed();
	}

	static Direction faceTowardsPlayer(LocalPlayer player, BlockPos pos) {
		Vec3 eye = player.getEyePosition();
		double dx = eye.x - (pos.getX() + 0.5);
		double dy = eye.y - (pos.getY() + 0.5);
		double dz = eye.z - (pos.getZ() + 0.5);
		double ax = Math.abs(dx);
		double ay = Math.abs(dy);
		double az = Math.abs(dz);

		if (ay >= ax && ay >= az) return dy > 0 ? Direction.UP : Direction.DOWN;
		if (ax >= az) return dx > 0 ? Direction.EAST : Direction.WEST;
		return dz > 0 ? Direction.SOUTH : Direction.NORTH;
	}
}
