package com.emonadeo.automove.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.emonadeo.automove.AutoMoveMod;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.entity.player.Input;

@Environment(EnvType.CLIENT)
@Mixin(Input.class)
public class InputClientMixin {

	@ModifyReturnValue(method = "forward", at = @At("TAIL"))
	public boolean forward(boolean original) {
		return original || AutoMoveMod.overrideForward;
	}

	@ModifyReturnValue(method = "backward", at = @At("TAIL"))
	public boolean backward(boolean original) {
		return original || AutoMoveMod.overrideBackward;
	}

	@ModifyReturnValue(method = "right", at = @At("TAIL"))
	public boolean right(boolean original) {
		return original || AutoMoveMod.overrideRight;
	}

	@ModifyReturnValue(method = "left", at = @At("TAIL"))
	public boolean left(boolean original) {
		return original || AutoMoveMod.overrideLeft;
	}
}
