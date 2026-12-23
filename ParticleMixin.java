package dev.crowd.mixin;

import dev.crowd.Config;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Drops only distant player-type particles, so scripted effects like flames stay. */
@Mixin(ParticleEngine.class)
public class ParticleMixin {
    @Inject(method = "createParticle", at = @At("HEAD"), cancellable = true)
    private void crowd$particle(ParticleOptions options, double x, double y, double z,
            double xs, double ys, double zs, CallbackInfoReturnable<Particle> cir) {
        var type = options.getType();
        if (type != ParticleTypes.BLOCK && type != ParticleTypes.ENTITY_EFFECT
                && type != ParticleTypes.SPLASH && type != ParticleTypes.BUBBLE) return;
        var camera = Minecraft.getInstance().gameRenderer.getMainCamera().position();
        if (Config.far(camera.distanceToSqr(x, y, z), "particles")) cir.setReturnValue(null);
    }
}
