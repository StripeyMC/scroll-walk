package net.naw.scrollwalk.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.naw.scrollwalk.ScrollModes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

// Slows the vehicle you are steering by scaling how far it moves each tick
@Mixin(Entity.class)
public class EntityMixin {
    @ModifyVariable(method = "move", at = @At("HEAD"), argsOnly = true)
    private Vec3 scrollwalk$scaleVehicleMovement(Vec3 movement) {
        return ScrollModes.scaleMovement((Entity) (Object) this, movement);
    }
}
