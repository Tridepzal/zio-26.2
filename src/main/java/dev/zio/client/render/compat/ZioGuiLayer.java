/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Zio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.zio.client.render.compat;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.gui.render.pip.GuiBannerResultRenderer;
import net.minecraft.client.gui.render.pip.GuiBookModelRenderer;
import net.minecraft.client.gui.render.pip.GuiEntityRenderer;
import net.minecraft.client.gui.render.pip.GuiSkinRenderer;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import org.jspecify.annotations.Nullable;

/**
 * A GUI layer that Zio draws after vanilla's GUI each frame.
 *
 * <p>Since 26.1 screens and the HUD are only <em>extracted</em> into a render state and drawn later,
 * so immediate drawing during extraction is overwritten by the world. Zio's HUD and its own screens
 * therefore run at render time, and anything they submit through {@link GuiGraphicsExtractor} goes
 * into this layer, which is drawn right after on top of the vanilla GUI.
 */
public final class ZioGuiLayer {
   private static @Nullable GuiRenderState renderState;
   private static @Nullable GuiRenderer renderer;

   private ZioGuiLayer() {
   }

   private static void ensureCreated() {
      if (renderer == null) {
         Minecraft minecraft = Minecraft.getInstance();
         renderState = new GuiRenderState();
         renderer = new GuiRenderer(
            renderState,
            FeatureRendering.dispatcher(),
            List.of(
               new GuiEntityRenderer(minecraft.getEntityRenderDispatcher()),
               new GuiSkinRenderer(),
               new GuiBookModelRenderer(),
               new GuiBannerResultRenderer(minecraft.getAtlasManager())
            )
         );
      }
   }

   /**
    * Starts a new frame of the layer and returns a graphics extractor that writes into it.
    */
   public static GuiGraphicsExtractor begin() {
      ensureCreated();
      Minecraft minecraft = Minecraft.getInstance();
      renderState.reset();
      int mouseX = (int)minecraft.mouseHandler.getScaledXPos(minecraft.getWindow());
      int mouseY = (int)minecraft.mouseHandler.getScaledYPos(minecraft.getWindow());
      return new GuiGraphicsExtractor(minecraft, renderState, mouseX, mouseY);
   }

   /**
    * Draws everything submitted since {@link #begin()}.
    */
   public static void render() {
      if (renderer != null) {
         renderer.render();
         renderer.endFrame();
      }
   }
}
