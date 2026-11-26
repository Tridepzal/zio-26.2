/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Zio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.zio.mixin;

import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.zio.client.render.compat.FeatureRendering;
import net.minecraft.client.renderer.feature.RenderTypeFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RenderTypeFeatureRenderer.class)
public abstract class RenderTypeFeatureRendererMixin {
   @Inject(method = "getVertexBuilder", at = @At("HEAD"), cancellable = true)
   private void zio$redirectVertexBuilder(RenderType renderType, CallbackInfoReturnable<VertexConsumer> callback) {
      VertexConsumer redirected = FeatureRendering.redirect(renderType);
      if (redirected != null) {
         callback.setReturnValue(redirected);
      }
   }
}
