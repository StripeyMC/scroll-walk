package net.naw.scrollwalk.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.naw.scrollwalk.ScrollModes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

// Keeps slowed animals from looking like they are gliding, by making the leg swing stronger.
// This is only a visual touch-up, so the mod still works if it cannot be applied.
@Mixin(LivingEntity.class)
public class WalkAnimationMixin {
    @ModifyVariable(method = "updateWalkAnimation", at = @At("HEAD"), argsOnly = true, require = 0)
    private float scrollwalk$boostLegSwing(float movement) {
        return ScrollModes.boostWalkAnimation((Entity) (Object) this, movement);
    }
}
