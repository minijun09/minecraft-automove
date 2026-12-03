package com.emonadeo.autorun.mixin;

import com.emonadeo.autorun.AutoRun;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.options.KeyBinding;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ClientPlayerEntity.class)
public class AutoRunSprintMixin {
    @Redirect(method = "tickMovement", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/options/KeyBinding;isPressed()Z"))
    private boolean autoRunSprint(KeyBinding key) {
        return key.isPressed() || (AutoRun.shouldSprint()
                && key == MinecraftClient.getInstance().options.keySprint);
    }
}
