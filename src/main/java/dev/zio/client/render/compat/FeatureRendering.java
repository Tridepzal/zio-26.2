/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Zio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.zio.client.render.compat;

import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.zio.client.utils.inventory.NoOpVertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderBuffers;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.jspecify.annotations.Nullable;

/**
 * Zio's own feature rendering for 26.2+.
 *
 * <p>Vanilla's {@link FeatureRenderDispatcher} shares one staged vertex buffer per frame, so Zio
 * cannot flush it in the middle of level rendering. This keeps a private dispatcher with its own
 * buffers. It can also redirect every render-type based feature into a {@link MultiBufferSource},
 * which recreates the 1.21.x behaviour of passing a custom buffer source to the dispatcher (used
 * for chams, glow outlines and name tag items).
 */
public final class FeatureRendering {
   private static @Nullable RenderBuffers buffers;
   private static @Nullable FeatureRenderDispatcher dispatcher;
   private static @Nullable MultiBufferSource redirectTarget;
   private static boolean redirectOutlines;

   private FeatureRendering() {
   }

   public static FeatureRenderDispatcher dispatcher() {
      if (dispatcher == null) {
         Minecraft minecraft = Minecraft.getInstance();
         buffers = new RenderBuffers(1);
         dispatcher = new FeatureRenderDispatcher(
            buffers, minecraft.getModelManager(), minecraft.getAtlasManager(), minecraft.font, minecraft.gameRenderer.gameRenderState()
         );
      }

      return dispatcher;
   }

   /**
    * Renders and clears everything submitted to {@code storage}.
    */
   public static void render(SubmitNodeStorage storage) {
      FeatureRenderDispatcher featureDispatcher = dispatcher();
      featureDispatcher.renderAllFeatures(storage);
      buffers.endFrame();
   }

   /**
    * Runs the feature renderers for everything submitted to {@code storage}, writing their geometry
    * to {@code target} instead of drawing it. Outline (glowing) geometry is dropped.
    */
   public static void renderInto(SubmitNodeStorage storage, MultiBufferSource target) {
      renderInto(storage, target, false);
   }

   public static void renderInto(SubmitNodeStorage storage, MultiBufferSource target, boolean includeOutlines) {
      MultiBufferSource previousTarget = redirectTarget;
      boolean previousOutlines = redirectOutlines;
      redirectTarget = target;
      redirectOutlines = includeOutlines;

      try {
         render(storage);
      } finally {
         redirectTarget = previousTarget;
         redirectOutlines = previousOutlines;
      }
   }

   /**
    * Called from the feature renderer mixin: the buffer to use instead of the staged vertex buffer,
    * or {@code null} when nothing is being redirected.
    */
   public static @Nullable VertexConsumer redirect(RenderType renderType) {
      MultiBufferSource target = redirectTarget;
      if (target == null) {
         return null;
      }

      if (renderType.isOutline() && !redirectOutlines) {
         return NoOpVertexConsumer.INSTANCE;
      }

      return target.getBuffer(renderType);
   }
}
