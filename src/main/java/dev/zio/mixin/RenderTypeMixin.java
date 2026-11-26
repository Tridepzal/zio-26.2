/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Zio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.zio.mixin;

import java.util.List;
import net.minecraft.client.renderer.rendertype.PreparedRenderType;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mojang.blaze3d.textures.GpuTextureView;
import dev.zio.client.ClientAccess;
import dev.zio.client.events.EventStage;
import dev.zio.client.events.RenderTypeDrawEvent;
import dev.zio.client.render.ClientRenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RenderType.class)
public class RenderTypeMixin {
   @Unique
   private boolean glintPipeline;

   @Inject(method = "<init>", at = @At("TAIL"))
   private void captureGlintPipeline(
      String name, RenderSetup setup, CallbackInfo callback
   ) {
      this.glintPipeline = ClientRenderPipelines.isGlint(setup.pipeline);
   }

   // 26.2 draws render types through PreparedRenderType, so the glint texture is swapped there.
   @ModifyReturnValue(method = "prepare", at = @At("RETURN"))
   private PreparedRenderType overrideGlintTexture(PreparedRenderType prepared) {
      if (!this.glintPipeline) {
         return prepared;
      }

      RenderTypeDrawEvent event = new RenderTypeDrawEvent(EventStage.Pre);
      ClientAccess.eventBus.post(event);
      GpuTextureView override = event.getOverride();
      ClientAccess.eventBus.post(new RenderTypeDrawEvent(EventStage.Post));
      if (override == null) {
         return prepared;
      }

      List<PreparedRenderType.Texture> textures = prepared.textures()
         .stream()
         .map(texture -> texture.name().equals("Sampler0") ? new PreparedRenderType.Texture(texture.name(), override, texture.sampler()) : texture)
         .toList();
      return new PreparedRenderType(prepared.pipeline(), prepared.outputTarget(), prepared.dynamicTransforms(), prepared.scissorState(), textures);
   }
}
