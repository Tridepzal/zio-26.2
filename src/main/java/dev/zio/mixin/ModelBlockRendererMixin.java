/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Zio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.zio.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.QuadInstance;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import dev.zio.client.ClientContext;
import dev.zio.client.modules.render.NoRenderModule;
import dev.zio.client.modules.render.XrayModule;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.BlockQuadOutput;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ModelBlockRenderer.class)
public class ModelBlockRendererMixin {
   private static final XrayModule xrayModule = ClientContext.getModule(XrayModule.class);
   private static final NoRenderModule noRenderModule = ClientContext.getModule(NoRenderModule.class);

   @Inject(method = "tesselateBlock", at = @At("HEAD"), cancellable = true)
   private void suppressHiddenBlockEntityMesh(
      BlockQuadOutput output,
      float x,
      float y,
      float z,
      BlockAndTintGetter level,
      BlockPos blockPos,
      BlockState blockState,
      BlockStateModel model,
      long seed,
      CallbackInfo callback
   ) {
      if (XrayModule.getInstance()
            .isToggled()
         && !XrayModule.getInstance()
            .shouldRenderBlock(
               blockPos,
               blockState.getBlock()
            )
         && XrayModule.getInstance()
            .shouldHideUnselectedBlocks()) {
         callback.cancel();
      } else {
         if (noRenderModule.shouldHideBlockEntity(blockState)) {
            callback.cancel();
         }
      }
   }

   @WrapOperation(
      method = "putQuadWithTint",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/block/BlockQuadOutput;put(FFFLnet/minecraft/client/resources/model/geometry/BakedQuad;Lcom/mojang/blaze3d/vertex/QuadInstance;)V"
      )
   )
   private void applyXrayQuadAlpha(
      BlockQuadOutput output,
      float x,
      float y,
      float z,
      BakedQuad quad,
      QuadInstance instance,
      Operation<Void> original,
      @Local(argsOnly = true) BlockState blockState,
      @Local(argsOnly = true) BlockPos blockPos
   ) {
      if (xrayModule.isToggled()
         && !xrayModule.alphaSetting
            .isAtMinimum()
         && !xrayModule.alphaSetting
            .isAtMaximum()
         && !xrayModule.shouldRenderBlock(
            blockPos,
            blockState.getBlock()
         )) {
         int alpha = Math.round((xrayModule.alphaSetting.getValue()).intValue() / 100.0F * 255.0F);
         instance.multiplyColor(ARGB.color(alpha, 255, 255, 255));
         // The section layer is baked into each quad since 26.1; move see-through quads to the translucent layer.
         BakedQuad.MaterialInfo info = quad.materialInfo();
         if (info.layer() != ChunkSectionLayer.TRANSLUCENT) {
            quad = new BakedQuad(
               quad.position0(), quad.position1(), quad.position2(), quad.position3(),
               quad.packedUV0(), quad.packedUV1(), quad.packedUV2(), quad.packedUV3(),
               quad.direction(),
               new BakedQuad.MaterialInfo(info.sprite(), ChunkSectionLayer.TRANSLUCENT, info.itemRenderType(), info.tintIndex(), info.shade(), info.lightEmission())
            );
         }
      }

      original.call(output, x, y, z, quad, instance);
   }
}
