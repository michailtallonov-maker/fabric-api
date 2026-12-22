package com.bluecheese;

import com.mojang.blaze3d.platform.InputConstants;
import org.lwjgl.sdl.SDLScancode;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.component.SwingAnimation;

/** Code that differs between Minecraft versions (this copy: 26.3). */
final class Compat {
	static final int KEY_V = SDLScancode.SDL_SCANCODE_V;
	static final int KEY_B = SDLScancode.SDL_SCANCODE_B;

	private Compat() {
	}

	static KeyMapping toggleKey(String name, int key, KeyMapping.Category category) {
		return new KeyMapping(name, InputConstants.Type.KEYBOARD, key, category);
	}

	static void swingMainHand(LocalPlayer player) {
		player.swing(InteractionHand.MAIN_HAND, SwingAnimation.DEFAULT, false);
	}
}
