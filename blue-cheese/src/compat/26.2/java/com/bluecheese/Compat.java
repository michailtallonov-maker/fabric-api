package com.bluecheese;

import com.mojang.blaze3d.platform.InputConstants;
import org.lwjgl.glfw.GLFW;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;

/** Code that differs between Minecraft versions (this copy: 26.2). */
final class Compat {
	static final int KEY_V = GLFW.GLFW_KEY_V;
	static final int KEY_B = GLFW.GLFW_KEY_B;

	private Compat() {
	}

	static KeyMapping toggleKey(String name, int key, KeyMapping.Category category) {
		return new KeyMapping(name, InputConstants.Type.KEYSYM, key, category);
	}

	static void swingMainHand(LocalPlayer player) {
		player.swing(InteractionHand.MAIN_HAND);
	}
}
