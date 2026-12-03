package com.emonadeo.automove.mixin.client;

import com.emonadeo.automove.AutoMoveMod;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.KeyBinding;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ClientPlayerEntity.class)
public class AutoMoveSprintMixin {
    @Redirect(method = "tickMovement", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/option/KeyBinding;isPressed()Z"))
    private boolean autoMoveSprint(KeyBinding key) {
        return key.isPressed() || (AutoMoveMod.shouldSprint()
                && key == MinecraftClient.getInstance().options.sprintKey);
    }
}
