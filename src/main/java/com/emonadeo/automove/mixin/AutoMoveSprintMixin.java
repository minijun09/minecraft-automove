package com.emonadeo.automove.mixin;

import com.emonadeo.automove.AutoMove;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.options.KeyBinding;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ClientPlayerEntity.class)
public class AutoMoveSprintMixin {
    @Redirect(method = "tickMovement", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/options/KeyBinding;isPressed()Z"))
    private boolean autoMoveSprint(KeyBinding key) {
        return key.isPressed() || (AutoMove.shouldSprint()
                && key == MinecraftClient.getInstance().options.keySprint);
    }
}
