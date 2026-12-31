package net.naw.scrollwalk.mixin;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.level.Level;
import net.naw.scrollwalk.ScrollModes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;

// Slows the boat's paddles, and their sound, down along with the boat.
// These are only visual and audio touch-ups, so the mod still works if one cannot be applied.
@Mixin(AbstractBoat.class)
public class BoatMixin {
    // Pi / 8: how far each paddle turns per tick in the original game
    @ModifyConstant(method = "tick", constant = @Constant(floatValue = 0.3926991F), require = 0)
    private float scrollwalk$slowPaddles(float original) {
        return original * ScrollModes.paddleSpeedFactor((Entity) (Object) this);
    }

    // The same value is used to smooth the paddle between ticks. It has to match the line above,
    // or the paddles jump back and forth (stutter) when they are slowed down.
    @ModifyConstant(method = "getRowingTime", constant = @Constant(floatValue = 0.3926991F), require = 0)
    private float scrollwalk$slowPaddleSmoothing(float original) {
        return original * ScrollModes.paddleSpeedFactor((Entity) (Object) this);
    }

    // The game asks for the paddle sound with no player, which the client ignores, because the real
    // sound normally comes from the server at the normal pace. While the boat is slowed, play the
    // sound here instead: this code already runs at the slowed pace.
    @Redirect(method = "tick",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;playSound(Lnet/minecraft/world/entity/Entity;DDDLnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FF)V"),
            require = 0)
    private void scrollwalk$playPaddleSoundHere(Level level, Entity entity, double x, double y, double z,
                                                SoundEvent sound, SoundSource source, float volume, float pitch) {
        if (level.isClientSide() && ScrollModes.paddleSpeedFactor((Entity) (Object) this) < 0.9999f) {
            level.playLocalSound(x, y, z, sound, source, volume, pitch, false);
            ScrollModes.localPaddleSoundPlayed = true;
        } else {
            level.playSound(entity, x, y, z, sound, source, volume, pitch);
        }
    }
}
