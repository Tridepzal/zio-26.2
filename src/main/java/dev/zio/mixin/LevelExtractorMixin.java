/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Zio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.zio.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.zio.client.ClientContext;
import dev.zio.client.managers.RotationManager;
import dev.zio.client.modules.player.FreecamModule;
import dev.zio.client.modules.render.SkyboxModule;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.extract.LevelExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Level extraction (visible entities, clouds, frustum) moved out of LevelRenderer into LevelExtractor in 26.2.
 */
@Mixin(LevelExtractor.class)
public class LevelExtractorMixin {
   private static final FreecamModule freecam = ClientContext.getModule(FreecamModule.class);
   private static final SkyboxModule skyboxModule = ClientContext.getModule(SkyboxModule.class);

   @ModifyExpressionValue(method = "extract", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;getCullFrustum()Lnet/minecraft/client/renderer/culling/Frustum;"))
   private Frustum captureCullFrustum(Frustum frustum) {
      RotationManager.setFrustum(frustum);
      return frustum;
   }

   @ModifyExpressionValue(method = "extractVisibleEntities", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;isDetached()Z"))
   private boolean applyFreecamDetachedCamera(boolean originalDetached) {
      return freecam.isToggled() || originalDetached;
   }

   @ModifyExpressionValue(
      method = "extract",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/attribute/EnvironmentAttributeProbe;getValue(Lnet/minecraft/world/attribute/EnvironmentAttribute;F)Ljava/lang/Object;", ordinal = 1)
   )
   private Object applyCloudHeight(Object originalHeight) {
      return skyboxModule.getCloudHeight((Float)originalHeight);
   }

   @ModifyExpressionValue(
      method = "extract",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/attribute/EnvironmentAttributeProbe;getValue(Lnet/minecraft/world/attribute/EnvironmentAttribute;F)Ljava/lang/Object;", ordinal = 0)
   )
   private Object applyCloudColor(Object originalColor) {
      return skyboxModule.isToggled()
            && skyboxModule.cloudsSetting.getValue()
         ? (skyboxModule.cloudsColorSetting.getValue())
            .hashCode()
         : originalColor;
   }
}
