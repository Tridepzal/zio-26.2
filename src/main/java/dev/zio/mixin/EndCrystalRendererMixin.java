/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Zio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.zio.mixin;

import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.model.Model;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.zio.client.modules.render.AnimationsModule;
import dev.zio.client.settings.options.AutoCrystalInstantChoice;
import dev.zio.client.modules.combat.AutoCrystalModule;
import dev.zio.client.modules.render.ChamsModule;
import dev.zio.client.ClientContext;
import dev.zio.client.utils.combat.EndCrystalState;
import dev.zio.client.render.EntityRenderStateAccess;
import dev.zio.client.render.ClientRenderTypes;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EndCrystalRenderer;
import net.minecraft.client.renderer.entity.state.EndCrystalRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(EndCrystalRenderer.class)
public class EndCrystalRendererMixin {
   private static final AutoCrystalModule autoCrystalModule = ClientContext.getModule(AutoCrystalModule.class);
   private static final ChamsModule chamsModule = ClientContext.getModule(ChamsModule.class);
   private static final AnimationsModule animationsModule = ClientContext.getModule(AnimationsModule.class);
   @Shadow
   @Final
   private static Identifier END_CRYSTAL_LOCATION;
   @Unique
   private static EndCrystal renderedCrystal;

   @ModifyArgs(method = "submit*", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;scale(FFF)V", ordinal = 0))
   private void applyCrystalScale(Args arguments) {
      if (animationsModule.isToggled()
         && animationsModule.crystalsSetting.getValue()) {
         arguments.set(
            0,
            arguments.<Float>get(0)
               * animationsModule.crystalScaleSetting.getValue()
         );
         arguments.set(
            1,
            arguments.<Float>get(1)
               * animationsModule.crystalScaleSetting.getValue()
         );
         arguments.set(
            2,
            arguments.<Float>get(2)
               * animationsModule.crystalScaleSetting.getValue()
         );
      }
   }

   // 26.2 passes the texture to submitModel instead of a RENDER_TYPE field, so the call is wrapped.
   @WrapOperation(
      method = "submit(Lnet/minecraft/client/renderer/entity/state/EndCrystalRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitModel(Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/resources/Identifier;IIILnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;)V"
      )
   )
   private void selectCrystalRenderType(
      SubmitNodeCollector collector,
      Model model,
      Object state,
      PoseStack poseStack,
      Identifier texture,
      int lightCoords,
      int overlayCoords,
      int outlineColor,
      ModelFeatureRenderer.CrumblingOverlay crumblingOverlay,
      Operation<Void> original
   ) {
      if (chamsModule.isToggled()
         && chamsModule.shouldRenderEntityInRange(renderedCrystal)
         && chamsModule.xQZSetting.getValue()
         && !ClientContext.shaderRegistry.renderingIntoTarget) {
         collector.submitModel(model, state, poseStack, ClientRenderTypes.armorCutoutNoCull(END_CRYSTAL_LOCATION), lightCoords, overlayCoords, outlineColor, crumblingOverlay);
      } else {
         original.call(collector, model, state, poseStack, texture, lightCoords, overlayCoords, outlineColor, crumblingOverlay);
      }
   }
   @Inject(method = "submit(Lnet/minecraft/client/renderer/entity/state/EndCrystalRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V", at = @At("HEAD"), cancellable = true)
   private void onCrystalRenderSubmit(
      EndCrystalRenderState renderState, PoseStack poses, SubmitNodeCollector collector, CameraRenderState cameraState, CallbackInfo callback
   ) {
      renderedCrystal = (EndCrystal)EntityRenderStateAccess.getEntity(
         renderState
      );
      if (renderedCrystal != null) {
         if (System.currentTimeMillis()
                  - ((EndCrystalState)renderedCrystal).getSpawnTime()
               > Math.max(
                  ClientContext.serverStateManager
                     .getLatencyMillis(),
                  50
               )
            && renderedCrystal.tickCount
               < 10
            && autoCrystalModule.isToggled()
            && (autoCrystalModule.instantSetting
                  .getValue())
               .isEnabled()
            && ((EndCrystalState)renderedCrystal).isClientAttacked()) {
            callback.cancel();
         }
      }
   }

   @Inject(method = "getY", at = @At("HEAD"), cancellable = true)
   private static void applyCrystalBobOffset(
      float age, CallbackInfoReturnable<Float> callback
   ) {
      if (animationsModule.isToggled()
         && animationsModule.crystalsSetting.getValue()) {
         float bobOffset = Mth.sin(age * 0.2F) / 2.0F + 0.5F;
         float floatFactor = 1.0F;
         if (animationsModule.isToggled()
            && animationsModule.crystalsSetting.getValue()) {
            floatFactor = animationsModule.floatFactorSetting.getValue();
         }

         if (age < 10.0F
            && autoCrystalModule.isToggled()
            && animationsModule.floatFactorSetting.getValue()
               != 0.0F
            && (autoCrystalModule.instantSetting
                  .getValue())
               .isEnabled()
            && ((EndCrystalState)renderedCrystal).isClientAttacked()) {
            floatFactor *= ((EndCrystalState)renderedCrystal).getSpawnTime() % 2L
                  == 0L
               ? 0.0F
               : 1.0F;
         }

         bobOffset = (bobOffset * bobOffset + bobOffset) * floatFactor;
         callback.cancel();
         callback.setReturnValue(bobOffset - 1.4F);
      }
   }
}
