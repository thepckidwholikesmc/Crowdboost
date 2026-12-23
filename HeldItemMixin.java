package dev.crowd.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.crowd.Config;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandLayer.class)
public class HeldItemMixin {
    @Inject(method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/ArmedEntityRenderState;FF)V", at = @At("HEAD"), cancellable = true)
    private void crowd$skip(PoseStack pose, SubmitNodeCollector nodes, int light, ArmedEntityRenderState state, float yRot, float xRot, CallbackInfo ci) {
        if (Config.farPlayer(state, "heldItem")) ci.cancel();
    }
}
