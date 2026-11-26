/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Zio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.zio.client.render.compat;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.font.TextRenderable;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import org.joml.Matrix4f;

/**
 * Replacement for the {@code Font#drawInBatch} overloads removed in 26.2: prepares the text and
 * writes every glyph and effect into a {@link MultiBufferSource}.
 */
public final class FontCompat {
   private FontCompat() {
   }

   public static void drawInBatch(
      Font font, String text, float x, float y, int color, boolean shadow, Matrix4f pose, MultiBufferSource buffers, Font.DisplayMode displayMode, int backgroundColor, int lightCoords
   ) {
      font.prepareText(text, x, y, color, shadow, backgroundColor).visit(visitor(buffers, pose, displayMode, lightCoords));
   }

   public static void drawInBatch(
      Font font, Component text, float x, float y, int color, boolean shadow, Matrix4f pose, MultiBufferSource buffers, Font.DisplayMode displayMode, int backgroundColor, int lightCoords
   ) {
      drawInBatch(font, text.getVisualOrderText(), x, y, color, shadow, pose, buffers, displayMode, backgroundColor, lightCoords);
   }

   public static void drawInBatch(
      Font font, FormattedCharSequence text, float x, float y, int color, boolean shadow, Matrix4f pose, MultiBufferSource buffers, Font.DisplayMode displayMode, int backgroundColor, int lightCoords
   ) {
      font.prepareText(text, x, y, color, shadow, false, backgroundColor).visit(visitor(buffers, pose, displayMode, lightCoords));
   }

   public static Font.GlyphVisitor visitor(MultiBufferSource buffers, Matrix4f pose, Font.DisplayMode displayMode, int lightCoords) {
      return new Font.GlyphVisitor() {
         @Override
         public void acceptGlyph(TextRenderable.Styled glyph) {
            this.render(glyph);
         }

         @Override
         public void acceptEffect(TextRenderable effect) {
            this.render(effect);
         }

         private void render(TextRenderable renderable) {
            renderable.render(pose, buffers.getBuffer(renderable.renderType(displayMode)), lightCoords, false);
         }
      };
   }
}
