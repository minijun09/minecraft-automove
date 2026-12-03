package com.emonadeo.automove.mixin;

import com.emonadeo.automove.AutoMove;
import com.emonadeo.automove.MovementDirection;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.input.KeyboardInput;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Environment(EnvType.CLIENT)
@Mixin(KeyboardInput.class)
public class AutoMoveMixin {

    @Redirect(method = "tick", at = @At(
            value = "FIELD",
            target = "net/minecraft/client/input/KeyboardInput.pressingForward:Z",
            opcode = Opcodes.GETFIELD,
            ordinal = 0))
    private boolean onPressingForward(KeyboardInput input) {
        input.pressingForward = input.pressingForward || AutoMove.getToggled().contains(MovementDirection.FORWARD);
        return input.pressingForward;
    }

    @Redirect(method = "tick", at = @At(
            value = "FIELD",
            target = "net/minecraft/client/input/KeyboardInput.pressingBack:Z",
            opcode = Opcodes.GETFIELD,
            ordinal = 0))
    private boolean onPressingBack(KeyboardInput input) {
        input.pressingBack = input.pressingBack || AutoMove.getToggled().contains(MovementDirection.BACK);
        return input.pressingBack;
    }

    @Redirect(method = "tick", at = @At(
            value = "FIELD",
            target = "net/minecraft/client/input/KeyboardInput.pressingLeft:Z",
            opcode = Opcodes.GETFIELD,
            ordinal = 0))
    private boolean onPressingLeft(KeyboardInput input) {
        input.pressingLeft = input.pressingLeft || AutoMove.getToggled().contains(MovementDirection.LEFT);
        return input.pressingLeft;
    }

    @Redirect(method = "tick", at = @At(
            value = "FIELD",
            target = "net/minecraft/client/input/KeyboardInput.pressingRight:Z",
            opcode = Opcodes.GETFIELD,
            ordinal = 0))
    private boolean onPressingRight(KeyboardInput input) {
        input.pressingRight = input.pressingRight || AutoMove.getToggled().contains(MovementDirection.RIGHT);
        return input.pressingRight;
    }
}
