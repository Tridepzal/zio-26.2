/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Zio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.zio.client.render.compat;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.zio.client.render.BufferSourceCleanup;
import it.unimi.dsi.fastutil.objects.Object2ObjectSortedMaps;
import java.util.HashMap;
import java.util.Map;
import java.util.SequencedMap;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.jspecify.annotations.Nullable;

/**
 * Port of the vanilla 1.21.x {@code MultiBufferSource}, which 26.2 replaced with the feature
 * rendering system. Zio still batches its own immediate geometry (fonts, chams, outlines, HUD)
 * through this, drawing each batch with {@link ImmediateDraw}.
 */
public interface MultiBufferSource {
   static BufferSource immediate(ByteBufferBuilder sharedBuffer) {
      return immediateWithBuffers(Object2ObjectSortedMaps.emptyMap(), sharedBuffer);
   }

   static BufferSource immediateWithBuffers(SequencedMap<RenderType, ByteBufferBuilder> fixedBuffers, ByteBufferBuilder sharedBuffer) {
      return new BufferSource(sharedBuffer, fixedBuffers);
   }

   VertexConsumer getBuffer(RenderType renderType);

   class BufferSource implements MultiBufferSource, BufferSourceCleanup {
      protected final ByteBufferBuilder sharedBuffer;
      protected final SequencedMap<RenderType, ByteBufferBuilder> fixedBuffers;
      protected final Map<RenderType, BufferBuilder> startedBuilders = new HashMap<>();
      protected @Nullable RenderType lastSharedType;

      protected BufferSource(ByteBufferBuilder sharedBuffer, SequencedMap<RenderType, ByteBufferBuilder> fixedBuffers) {
         this.sharedBuffer = sharedBuffer;
         this.fixedBuffers = fixedBuffers;
      }

      @Override
      public VertexConsumer getBuffer(RenderType renderType) {
         BufferBuilder builder = this.startedBuilders.get(renderType);
         if (builder != null && !renderType.canConsolidateConsecutiveGeometry()) {
            this.endBatch(renderType, builder);
            builder = null;
         }

         if (builder != null) {
            return builder;
         }

         ByteBufferBuilder fixedBuffer = this.fixedBuffers.get(renderType);
         if (fixedBuffer != null) {
            builder = new BufferBuilder(fixedBuffer, renderType.primitiveTopology(), renderType.format());
         } else {
            if (this.lastSharedType != null) {
               this.endBatch(this.lastSharedType);
            }

            builder = new BufferBuilder(this.sharedBuffer, renderType.primitiveTopology(), renderType.format());
            this.lastSharedType = renderType;
         }

         this.startedBuilders.put(renderType, builder);
         return builder;
      }

      @Override
      public void zio$cleanAll() {
         if (this.lastSharedType != null) {
            discard(this.startedBuilders.remove(this.lastSharedType));
            this.lastSharedType = null;
         }

         for (RenderType renderType : this.fixedBuffers.keySet()) {
            discard(this.startedBuilders.remove(renderType));
         }
      }

      private static void discard(@Nullable BufferBuilder builder) {
         if (builder != null) {
            MeshData meshData = builder.build();
            if (meshData != null) {
               meshData.close();
            }
         }
      }

      public void endLastBatch() {
         if (this.lastSharedType != null) {
            this.endBatch(this.lastSharedType);
            this.lastSharedType = null;
         }
      }

      public void endBatch() {
         this.endLastBatch();

         for (RenderType renderType : this.fixedBuffers.keySet()) {
            this.endBatch(renderType);
         }
      }

      public void endBatch(RenderType renderType) {
         BufferBuilder builder = this.startedBuilders.remove(renderType);
         if (builder != null) {
            this.endBatch(renderType, builder);
         }
      }

      private void endBatch(RenderType renderType, BufferBuilder builder) {
         MeshData meshData = builder.build();
         if (meshData != null) {
            if (renderType.sortOnUpload()) {
               ByteBufferBuilder sortBuffer = this.fixedBuffers.getOrDefault(renderType, this.sharedBuffer);
               meshData.sortQuads(sortBuffer, RenderSystem.getProjectionType().vertexSorting());
            }

            ImmediateDraw.draw(renderType, meshData);
         }

         if (renderType.equals(this.lastSharedType)) {
            this.lastSharedType = null;
         }
      }
   }
}
