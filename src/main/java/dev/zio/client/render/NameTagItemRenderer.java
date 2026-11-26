/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Zio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.zio.client.render;

import dev.zio.client.render.compat.FeatureRendering;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.zio.client.ClientAccess;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import dev.zio.client.render.compat.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.rendertype.RenderType;

public final class NameTagItemRenderer {
   private static final SubmitNodeStorage submitNodes = new SubmitNodeStorage();
   private static final NameTagBufferSource buffers = new NameTagBufferSource();

   private NameTagItemRenderer() {
   }

   public static SubmitNodeStorage getSubmitNodes() {
      return submitNodes;
   }

   public static void flush() {
      FeatureRendering.renderInto(submitNodes, buffers);
      buffers.endBatch();
   }

   private static final class NameTagBufferSource extends BufferSource {
      private NameTagBufferSource() {
         super(new ByteBufferBuilder(786432), new Object2ObjectLinkedOpenHashMap<>());
      }

      @Override
      public VertexConsumer getBuffer(RenderType renderType) {
         RenderType itemType = ClientRenderTypes.nameTagItem(renderType);
         if (ClientRenderPipelines.isGlint(itemType.state.pipeline)) {
            this.fixedBuffers.computeIfAbsent(itemType, type -> new ByteBufferBuilder(RenderType.SMALL_BUFFER_SIZE));
         }
         return super.getBuffer(itemType);
      }
   }
}
