package com.bluecheese.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.Minecraft;

import com.bluecheese.BlueCheese;

@Mixin(Minecraft.class)
public class MinecraftMixin {
	/**
	 * Vanilla calls {@code stopDestroyBlock()} every tick the attack key is not held, which would reset the
	 * progress on the block being mined. Skip vanilla attack handling while Blue Cheese is mining blocks.
	 */
	@Inject(method = "continueAttack", at = @At("HEAD"), cancellable = true)
	private void bluecheese$pauseVanillaAttack(boolean leftClick, CallbackInfo ci) {
		if (BlueCheese.isMining()) {
			ci.cancel();
		}
	}
}
