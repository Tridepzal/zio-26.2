/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Zio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.zio.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.zio.client.ClientContext;
import dev.zio.client.modules.render.AmbienceModule;
import net.minecraft.util.LightCoordsUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LightCoordsUtil.class)
public class LightCoordsUtilMixin {
   @ModifyReturnValue(method = "pack", at = @At("RETURN"))
   private static int overridePackedLight(int originalLight) {
      // LightCoordsUtil is used during early bootstrap, before Zio's modules exist.
      AmbienceModule ambienceModule = ClientContext.getModule(AmbienceModule.class);
      if (ambienceModule == null) {
         return originalLight;
      }

      if (ambienceModule.isToggled()
         && ambienceModule.brightnessSetting.getValue()
            == AmbienceModule.BrightnessChoice.SCREEN) {
         return 0;
      } else {
         return ambienceModule.isToggled()
               && ambienceModule.occlusionSetting
                  .isVisible()
               && ambienceModule.occlusionSetting.getValue()
               && originalLight == 15728880
            ? 15728864
            : originalLight;
      }
   }
}
