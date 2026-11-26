/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Zio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.zio.client.render.compat;

import com.mojang.blaze3d.vertex.ByteBufferBuilder;

/**
 * Stand-in for the removed {@code Minecraft#renderBuffers().bufferSource()}: a shared immediate
 * buffer source for Zio's own world and HUD geometry.
 */
public final class SharedBuffers {
   private static final MultiBufferSource.BufferSource BUFFER_SOURCE = MultiBufferSource.immediate(new ByteBufferBuilder(786432));

   private SharedBuffers() {
   }

   public static MultiBufferSource.BufferSource bufferSource() {
      return BUFFER_SOURCE;
   }
}
