/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Zio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.zio.mixin;

import org.joml.Vector3f;
import org.joml.Matrix4f;
import net.minecraft.client.renderer.DynamicUniforms;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.zio.client.modules.render.ChamsModule;
import dev.zio.client.ClientContext;
import dev.zio.client.render.RenderUtils;
import dev.zio.client.modules.render.GlintModule;
import dev.zio.client.managers.ModuleRegistry;
import dev.zio.client.render.ClientRenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.util.Mth;
import org.joml.Vector4f;
import org.joml.Vector4fc;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(RenderType.class)
public class RenderTypeColorMixin {
   private static GlintModule glintModule = ClientContext.getModule(GlintModule.class);
   private static ChamsModule chamsGlintModule = ClientContext.getModule(ChamsModule.class);
   @Shadow
   @Final
   public RenderSetup state;

   // 26.2 writes the dynamic transform without a colour; route it through the colour overload instead.
   @WrapOperation(
      method = "writeDynamicTransforms",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/DynamicUniforms;writeTransform(Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;)Lcom/mojang/blaze3d/buffers/GpuBufferSlice;"
      )
   )
   private GpuBufferSlice applyRenderColorModifiers(
      DynamicUniforms uniforms, Matrix4f modelView, Matrix4f textureMatrix, Operation<GpuBufferSlice> original
   ) {
      Vector4f mutableColor = this.zio$computeColor(new Vector4f(1.0F, 1.0F, 1.0F, 1.0F));
      if (mutableColor.x == 1.0F && mutableColor.y == 1.0F && mutableColor.z == 1.0F && mutableColor.w == 1.0F) {
         return original.call(uniforms, modelView, textureMatrix);
      }

      return uniforms.writeTransform(modelView, mutableColor, new Vector3f(), textureMatrix);
   }

   @Unique
   private Vector4f zio$computeColor(Vector4f mutableColor) {
      if (ClientRenderPipelines.isGlint(this.state.pipeline)
         && glintModule.isToggled()) {
         mutableColor.mul(glintModule.getGlintColor());
      }

      if (ClientRenderPipelines.isGlint(this.state.pipeline)
         && ChamsModule.renderingGlintBatch) {
         mutableColor.set(
            chamsGlintModule.getGlintColor(),
            1.0F
         );
      }

      if (RenderUtils.getRenderColor()[3]
         != 255) {
         mutableColor.mul(
            1.0F,
            1.0F,
            1.0F,
            Mth.clamp(
               RenderUtils.getRenderColor()[3]
                  / 255.0F,
               0.0F,
               1.0F
            )
         );
      }

      return mutableColor;
   }

   @Unique
   private static void zio$bindRenderTypeColorModules(ModuleRegistry moduleRegistry) {
      glintModule = (GlintModule)moduleRegistry.getModule(
         GlintModule.class
      );
      chamsGlintModule = (ChamsModule)moduleRegistry.getModule(
         ChamsModule.class
      );
   }
}
