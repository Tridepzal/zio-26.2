/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Zio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.zio.mixin;

import dev.zio.client.events.ScreenChangeEvent;
import dev.zio.client.ClientAccess;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.Shadow;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import dev.zio.client.gui.screens.ClientScreen;
import dev.zio.client.modules.player.NameProtectModule;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Zio's screens draw immediately, which only works at render time in 26.1+, so their extraction is
 * skipped here and {@code GameRendererMixin} draws them after the vanilla GUI. A Zio screen opened
 * over another screen still has that parent extracted into the vanilla GUI underneath it.
 */
@Mixin(Gui.class)
public class GuiScreenExtractMixin {
   @Shadow
   private @Nullable Screen screen;
   @Unique
   private @Nullable Screen previousScreen;

   @Inject(method = "setScreen", at = @At("HEAD"), cancellable = true)
   private void postBeforeScreenChange(Screen newScreen, CallbackInfo callback) {
      this.previousScreen = this.screen;
      ScreenChangeEvent.Before event = new ScreenChangeEvent.Before(
         this.previousScreen, newScreen
      );
      ClientAccess.eventBus
         .post(event);
      if (event.isCancelled()) {
         callback.cancel();
      }
   }

   @Inject(method = "setScreen", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;init(II)V", shift = At.Shift.AFTER), cancellable = true)
   private void postAfterScreenInit(Screen newScreen, CallbackInfo callback) {
      ScreenChangeEvent.AfterInit event = new ScreenChangeEvent.AfterInit(
         this.previousScreen, newScreen
      );
      ClientAccess.eventBus
         .post(event);
      if (event.isCancelled()) {
         callback.cancel();
      }
   }

   @WrapWithCondition(
      method = "extractRenderState",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/screens/Screen;extractRenderStateWithTooltipAndSubtitles(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V"
      )
   )
   private boolean deferClientScreenExtraction(Screen screen, GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
      if (screen instanceof ClientScreen clientScreen) {
         if (clientScreen.hasMenuParent()) {
            NameProtectModule.replacementBypassed = true;
            clientScreen.getParentScreen().extractRenderStateWithTooltipAndSubtitles(graphics, -99, -99, partialTick);
            NameProtectModule.replacementBypassed = false;
         }

         return false;
      }

      NameProtectModule.replacementBypassed = true;
      return true;
   }

   @Inject(
      method = "extractRenderState",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/screens/Screen;extractRenderStateWithTooltipAndSubtitles(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V",
         shift = At.Shift.AFTER
      )
   )
   private void endScreenNameBypass(CallbackInfo callback) {
      NameProtectModule.replacementBypassed = false;
   }
}
