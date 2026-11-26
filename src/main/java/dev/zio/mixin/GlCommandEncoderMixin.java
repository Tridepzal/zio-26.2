/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Zio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.zio.mixin;

import dev.zio.client.managers.RenderStateManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// GlCommandEncoder and its parameter types are package-private since 26.1, so the target is named
// by string and the handlers take no method arguments.
@Mixin(targets = "com.mojang.blaze3d.opengl.GlCommandEncoder")
public class GlCommandEncoderMixin {
   @Inject(method = "drawFromBuffers", at = @At("HEAD"))
   private void applyRenderStateBeforeDraw(CallbackInfo callback) {
      RenderStateManager.applyRegistered(true);
   }

   @Inject(method = "drawFromBuffers", at = @At("TAIL"))
   private void restoreRenderStateAfterDraw(CallbackInfo callback) {
      RenderStateManager.applyRegistered(false);
   }
}
