/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Zio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.zio.client.gui.components;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import net.minecraft.client.gui.Font.DisplayMode;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState.LeashState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.client.renderer.item.ItemStackRenderState.FoilType;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.jspecify.annotations.Nullable;

/**
 * Submit node storage that tints every model, block and item with one colour and drops everything
 * that isn't geometry (shadows, name tags, text, flames, leashes, particles).
 */
public class ColorSubmitNodeStorage extends SubmitNodeStorage {
   private int colorArgb;
   private int[] tintColors;

   @Override
   public SubmitNodeCollection order(int order) {
      return this.getSubmitsPerOrder().computeIfAbsent(order, ignoredOrder -> new ColorSubmitNodeStorage.ColoredSubmitNodeCollection());
   }

   public void setColorArgb(int argb) {
      this.colorArgb = argb;
   }

   private int[] tintColors() {
      if (this.tintColors == null || this.tintColors[0] != this.colorArgb) {
         this.tintColors = new int[]{this.colorArgb, this.colorArgb, this.colorArgb, this.colorArgb};
      }

      return this.tintColors;
   }

   private class ColoredSubmitNodeCollection extends SubmitNodeCollection {
      @Override
      public void submitShadow(PoseStack poseStack, float radius, List<EntityRenderState.ShadowPiece> pieces) {
      }

      @Override
      public void submitNameTag(
         PoseStack poseStack, @Nullable Vec3 nameTagAttachment, int offset, Component name, boolean seeThrough, int lightCoords, CameraRenderState camera
      ) {
      }

      @Override
      public void submitText(
         PoseStack poseStack, float x, float y, FormattedCharSequence text, boolean dropShadow, DisplayMode displayMode, int lightCoords, int color, int backgroundColor, int outlineColor
      ) {
      }

      @Override
      public void submitFlame(PoseStack poseStack, EntityRenderState renderState, Quaternionf rotation) {
      }

      @Override
      public void submitLeash(PoseStack poseStack, LeashState leashState) {
      }

      @Override
      public <S> void submitModel(
         Model<? super S> model,
         S state,
         PoseStack poseStack,
         RenderType renderType,
         int lightCoords,
         int overlayCoords,
         int tintedColor,
         @Nullable TextureAtlasSprite sprite,
         int outlineColor,
         @Nullable CrumblingOverlay crumblingOverlay
      ) {
         super.submitModel(
            model, state, poseStack, renderType, lightCoords, overlayCoords, ColorSubmitNodeStorage.this.colorArgb, sprite, 0, crumblingOverlay
         );
      }

      @Override
      public void submitMovingBlock(PoseStack poseStack, MovingBlockRenderState movingBlockRenderState, int outlineColor) {
      }

      @Override
      public void submitBlockModel(
         PoseStack poseStack, RenderType renderType, List<BlockStateModelPart> modelParts, int[] tintLayers, int lightCoords, int overlayCoords, int outlineColor
      ) {
         super.submitBlockModel(poseStack, renderType, modelParts, ColorSubmitNodeStorage.this.tintColors(), lightCoords, overlayCoords, outlineColor);
      }

      @Override
      public void submitItem(
         PoseStack poseStack,
         ItemDisplayContext displayContext,
         int lightCoords,
         int overlayCoords,
         int outlineColor,
         int[] tintLayers,
         List<BakedQuad> quads,
         FoilType foilType
      ) {
         super.submitItem(
            poseStack, displayContext, lightCoords, overlayCoords, outlineColor, ColorSubmitNodeStorage.this.tintColors(), quads, foilType
         );
      }

      @Override
      public void submitCustomGeometry(PoseStack poseStack, RenderType renderType, SubmitNodeCollector.CustomGeometryRenderer customGeometryRenderer) {
      }

      @Override
      public void submitQuadParticleGroup(QuadParticleRenderState particles) {
      }
   }
}
