/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Zio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.zio.mixin;

import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderPassBackend;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 26.2 rejects scissor rectangles that reach outside the render area, which OpenGL used to clip
 * silently. Zio's GUI relies on that clipping (panels partly off screen), so the rectangle is
 * clamped here instead.
 */
@Mixin(RenderPass.class)
public class RenderPassMixin {
   @Shadow
   @Final
   private RenderPassBackend backend;
   @Shadow
   @Final
   private RenderPass.@Nullable RenderArea renderArea;

   @Inject(method = "enableScissor", at = @At("HEAD"), cancellable = true)
   private void clampScissorToRenderArea(int x, int y, int width, int height, CallbackInfo callback) {
      if (this.renderArea == null) {
         return;
      }

      int minX = Math.max(x, this.renderArea.x());
      int minY = Math.max(y, this.renderArea.y());
      int maxX = Math.min(x + width, this.renderArea.x() + this.renderArea.width());
      int maxY = Math.min(y + height, this.renderArea.y() + this.renderArea.height());
      if (minX == x && minY == y && maxX == x + width && maxY == y + height && width > 0 && height > 0) {
         return;
      }

      // An empty rectangle draws nothing, matching what OpenGL did for a fully off-screen scissor.
      this.backend.enableScissor(minX, minY, Math.max(0, maxX - minX), Math.max(0, maxY - minY));
      callback.cancel();
   }
}
