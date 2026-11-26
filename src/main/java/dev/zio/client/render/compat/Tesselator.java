/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Zio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.zio.client.render.compat;

import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.VertexFormat;

/**
 * Replacement for the vanilla {@code Tesselator} removed in 26.2: a single shared vertex buffer
 * for building immediate meshes on the render thread.
 */
public final class Tesselator {
   private static final int DEFAULT_BUFFER_SIZE = 786432;
   private static final Tesselator INSTANCE = new Tesselator();
   private final ByteBufferBuilder buffer = new ByteBufferBuilder(DEFAULT_BUFFER_SIZE);

   private Tesselator() {
   }

   public static Tesselator getInstance() {
      return INSTANCE;
   }

   public BufferBuilder begin(PrimitiveTopology topology, VertexFormat format) {
      return new BufferBuilder(this.buffer, topology, format);
   }

   public void clear() {
      this.buffer.clear();
   }
}
