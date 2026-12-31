package net.naw.scrollwalk.mixin;

import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.naw.scrollwalk.ScrollModes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// While your boat is slowed, the server's paddle sounds still arrive at the normal pace.
// This skips them, because the boat plays its own at the slowed pace (see BoatMixin).
// It is only an audio touch-up, so the mod still works if it cannot be applied.
@Mixin(ClientPacketListener.class)
public class ClientPacketListenerMixin {
    @Inject(method = "handleSoundEvent", at = @At("HEAD"), cancellable = true, require = 0)
    private void scrollwalk$muteServerPaddleSound(ClientboundSoundPacket packet, CallbackInfo ci) {
        if (ScrollModes.shouldMuteServerPaddleSound(packet.getX(), packet.getY(), packet.getZ(), packet.getSound().value())) {
            ci.cancel();
        }
    }
}
