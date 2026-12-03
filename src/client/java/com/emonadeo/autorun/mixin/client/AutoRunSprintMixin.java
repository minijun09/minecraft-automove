package com.emonadeo.autorun.mixin.client;

import com.emonadeo.autorun.AutoRunMod;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.KeyBinding;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ClientPlayerEntity.class)
public class AutoRunSprintMixin {
    @Redirect(method = "tickMovement", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/option/KeyBinding;isPressed()Z"))
    private boolean autoRunSprint(KeyBinding key) {
        return key.isPressed() || (AutoRunMod.shouldSprint()
                && key == MinecraftClient.getInstance().options.sprintKey);
    }
}
