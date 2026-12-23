package dev.crowd.mixin;

import dev.crowd.Visibility;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderDispatcher.class)
public class HidePlayerMixin {
    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private void crowd$hide(Entity entity, Frustum frustum, double x, double y, double z,
            CallbackInfoReturnable<Boolean> cir) {
        if (entity instanceof AbstractClientPlayer && entity != Minecraft.getInstance().player
                && Visibility.hide(entity.distanceToSqr(x, y, z), x, y, z)) {
            cir.setReturnValue(false);
        }
    }
}
