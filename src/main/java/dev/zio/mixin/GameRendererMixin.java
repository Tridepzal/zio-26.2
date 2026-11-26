/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Zio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.zio.mixin;

import org.spongepowered.asm.mixin.injection.ModifyVariable;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.GameRenderState;
import dev.zio.client.render.compat.ZioGuiLayer;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.zio.client.ClientAccess;
import dev.zio.client.ClientContext;
import dev.zio.client.gui.screens.ClientScreen;
import dev.zio.client.render.GuiDrawUtils;
import dev.zio.client.utils.math.Vec3Utils;
import dev.zio.client.managers.ShaderRegistry;
import dev.zio.client.render.RenderUtils;
import dev.zio.client.events.HudRenderEvent;
import dev.zio.client.render.GuiProjectionUtils;
import dev.zio.client.utils.LockUtils;
import dev.zio.client.modules.render.FreeLookModule;
import dev.zio.client.modules.player.FreecamModule;
import dev.zio.client.modules.client.HUDModule;
import dev.zio.client.modules.player.NameProtectModule;
import dev.zio.client.modules.render.NoBobModule;
import dev.zio.client.modules.render.NoRenderModule;
import dev.zio.client.modules.render.ShaderModule;
import dev.zio.client.modules.render.ViewModelModule;
import dev.zio.client.modules.render.ZoomModule;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Overlay;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.RenderBuffers;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.client.renderer.fog.FogRenderer.FogMode;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
   private static ZoomModule zoom = ClientContext.getModule(ZoomModule.class);
   private static NoRenderModule noRenderModule = ClientContext.getModule(NoRenderModule.class);
   private static ShaderModule shader = ClientContext.getModule(ShaderModule.class);
   private static FreecamModule freecam = ClientContext.getModule(FreecamModule.class);
   private static FreeLookModule freelook = ClientContext.getModule(FreeLookModule.class);
   private static ViewModelModule viewmodel = ClientContext.getModule(ViewModelModule.class);
   private static NoBobModule noBob = ClientContext.getModule(NoBobModule.class);
   private static HUDModule hud = ClientContext.getModule(HUDModule.class);
   @Unique
   private GuiGraphicsExtractor hudGraphics;
   @Final
   @Shadow
   private Minecraft minecraft;
   @Shadow
   @Final
   public GuiRenderer guiRenderer;
   @Shadow
   @Final
   private GameRenderState gameRenderState;
   @Shadow
   @Final
   public FogRenderer fogRenderer;


   @ModifyExpressionValue(method = "bobView", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;sin(D)F"))
   private float invertViewBobSine(float originalSine) {
      return RenderUtils.isInverseViewBobbing() ? -originalSine : originalSine;
   }

   @ModifyExpressionValue(method = "bobView", at = @At(value = "INVOKE", target = "Ljava/lang/Math;abs(F)F"))
   private float invertViewBobMagnitude(float originalMagnitude) {
      return RenderUtils.isInverseViewBobbing() ? -originalMagnitude : originalMagnitude;
   }

   @Inject(method = "bobHurt", at = @At("HEAD"), cancellable = true)
   private void suppressHurtCamera(
      CameraRenderState cameraState, PoseStack poses, CallbackInfo callback
   ) {
      if (noRenderModule.isToggled() && noRenderModule.hurtCamSetting.getValue()) {
         callback.cancel();
      }
   }

   @Inject(method = "displayItemActivation", at = @At("HEAD"), cancellable = true)
   private void suppressTotemActivation(ItemStack stack, CallbackInfo callback) {
      if (stack.getItem() == Items.TOTEM_OF_UNDYING && noRenderModule.isToggled() && noRenderModule.totemOverlaySetting.getValue()) {
         callback.cancel();
      }
   }

   @WrapOperation(method = "renderLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;lerp(FFF)F"), require = 0)
   private float suppressBlindnessInterpolation(
      float fraction, float start, float end, Operation original
   ) {
      return noRenderModule.isToggled() && noRenderModule.blindnessSetting.getValue() ? 0.0F : Mth.lerp(fraction, start, end);
   }

   @Inject(
      method = "renderLevel",
      at = @At(value = "INVOKE_STRING", target = "Lnet/minecraft/util/profiling/ProfilerFiller;popPush(Ljava/lang/String;)V", args = "ldc=level")
   )
   private void captureWorldProjectionMatrix(
      DeltaTracker deltaTracker,
      CallbackInfo callback,
      @Local(ordinal = 0) Matrix4f projectionMatrix
   ) {
      RenderUtils.WORLD_PROJECTION_MATRIX.set(projectionMatrix);
   }

   @WrapWithCondition(
      method = "renderLevel",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/GameRenderer;renderItemInHand(Lnet/minecraft/client/renderer/state/level/CameraRenderState;FLorg/joml/Matrix4fc;)V"
      )
   )
   private boolean shouldRenderHands(
      GameRenderer renderer, CameraRenderState cameraState, float partialTick, Matrix4fc modelViewMatrix
   ) {
      return !shader.isToggled() || !shader.handsSetting.getValue();
   }

   @WrapWithCondition(method = "bobView", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(FFF)V"))
   private boolean applyNoBobTranslation(
      PoseStack poseStack, float x, float y, float z
   ) {
      if (!noBob.isToggled()) {
         return true;
      }

      float multiplier = noBob.multiplierSetting.getValue();
      if (multiplier == 0.0F) {
         return true;
      }

      poseStack.translate(x * multiplier, y * multiplier, z * multiplier);
      return false;
   }

   @Inject(method = "renderItemInHand", at = @At("HEAD"), cancellable = true)
   private void prepareHandRendering(
      CameraRenderState cameraState, float partialTick, Matrix4fc modelViewMatrix, CallbackInfo callback
   ) {
      RenderUtils.setRenderColor(
         1.0F,
         1.0F,
         1.0F,
         noRenderModule.getHandOpacity()
      );
      if (freecam.shouldHideHands()) {
         callback.cancel();
      }
   }

   // The model-view matrix is now an immutable argument, so the "lighter" hand rotation replaces it.
   @ModifyVariable(method = "renderItemInHand", at = @At("HEAD"), argsOnly = true)
   private Matrix4fc applyLighterHandRotation(Matrix4fc modelViewMatrix) {
      if (viewmodel.isToggled() && viewmodel.lighterSetting.getValue()) {
         float handYaw = -95.0F;
         float handPitch = 45.0F;
         Quaternionf handRotation = new Quaternionf().rotationYXZ((float)Math.toRadians(180.0F - handYaw), (float)Math.toRadians(-handPitch), 0.0F).conjugate();
         return new Matrix4f().rotation(handRotation);
      }

      return modelViewMatrix;
   }

   @Inject(method = "renderItemInHand", at = @At("RETURN"))
   private void restoreHandRendering(
      CameraRenderState cameraState, float partialTick, Matrix4fc modelViewMatrix, CallbackInfo callback
   ) {
      RenderUtils.setRenderColor(1.0F, 1.0F, 1.0F, 1.0F);
   }

   @ModifyExpressionValue(method = "renderItemInHand", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/EntityRenderDispatcher;getPackedLightCoords(Lnet/minecraft/world/entity/Entity;F)I"))
   private int applyViewModelHandLight(int originalLight) {
      return viewmodel.isToggled() && viewmodel.lighterSetting.getValue()
         ? 15728864
         : originalLight;
   }

   @WrapWithCondition(
      method = "renderLevel",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/ScreenEffectRenderer;submit(ZZFLnet/minecraft/client/renderer/SubmitNodeCollector;Z)V")
   )
   private boolean shouldRenderScreenEffects(
      ScreenEffectRenderer renderer, boolean firstPerson, boolean sleeping, float partialTick, SubmitNodeCollector collector, boolean hideGui
   ) {
      return !ClientContext.shaderRegistry.renderingIntoTarget;
   }

   // 26.1+: screens and the HUD are extracted earlier in the frame and drawn by GuiRenderer#render.
   // Zio's HUD and screens draw immediately, so they run here, around the vanilla GUI draw.
   @Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/render/GuiRenderer;render()V"))
   private void beforeGuiRender(DeltaTracker deltaTracker, boolean advanceGameTime, CallbackInfo callback) {
      GuiGraphicsExtractor graphics = this.createVanillaGuiGraphics();
      this.hudGraphics = graphics;
      if (ClientAccess.zioMinecraft.level != null
         && !ClientAccess.zioMinecraft.gui.hud.isHidden()
         && !ClientAccess.zioMinecraft.debugEntries.isOverlayVisible()) {
         PoseStack poses = GuiProjectionUtils.toPoseStack(graphics);
         GuiProjectionUtils.beginGuiProjection();
         HudRenderEvent.Before event = HudRenderEvent.Before.create(
            poses, graphics, RenderUtils.getPartialTick()
         );
         ClientAccess.eventBus.post(event);
         GuiDrawUtils.flush();
         GuiProjectionUtils.restoreProjection();
      }

      Screen screen = this.minecraft.gui.screen();
      if (screen != null && !(screen instanceof ClientScreen)) {
         // Vanilla screens: Zio's HUD goes below the screen (and therefore below the vanilla GUI).
         this.renderClientHud(graphics, true);
      }
   }

   @Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/render/GuiRenderer;render()V", shift = Shift.AFTER))
   private void afterGuiRender(DeltaTracker deltaTracker, boolean advanceGameTime, CallbackInfo callback) {
      Screen screen = this.minecraft.gui.screen();
      if (screen != null && !(screen instanceof ClientScreen)) {
         return;
      }

      RenderUtils.clearDepth(this.minecraft.gameRenderer.mainRenderTarget());
      GuiGraphicsExtractor graphics = ZioGuiLayer.begin();
      this.hudGraphics = graphics;
      if (screen instanceof ClientScreen clientScreen) {
         GuiProjectionUtils.beginGuiProjection();
         this.renderClientHud(graphics, false);
         NameProtectModule.replacementBypassed = true;
         int mouseX = (int)this.minecraft.mouseHandler.getScaledXPos(this.minecraft.getWindow());
         int mouseY = (int)this.minecraft.mouseHandler.getScaledYPos(this.minecraft.getWindow());
         clientScreen.extractRenderStateWithTooltipAndSubtitles(graphics, mouseX, mouseY, deltaTracker.getGameTimeDeltaTicks());
         NameProtectModule.replacementBypassed = false;
         GuiDrawUtils.flush();
         GuiProjectionUtils.restoreProjection();
      } else {
         this.renderClientHud(graphics, true);
      }

      ZioGuiLayer.render();
   }

   @Unique
   private GuiGraphicsExtractor createVanillaGuiGraphics() {
      int mouseX = (int)this.minecraft.mouseHandler.getScaledXPos(this.minecraft.getWindow());
      int mouseY = (int)this.minecraft.mouseHandler.getScaledYPos(this.minecraft.getWindow());
      return new GuiGraphicsExtractor(this.minecraft, this.gameRenderState.guiRenderState, mouseX, mouseY);
   }

   @Inject(method = "render", at = @At("HEAD"))
   private void updateFrameTimingAndChatHeight(
      DeltaTracker deltaTracker, boolean renderLevel, CallbackInfo callback
   ) {
      hud.updateChatInputHeight(
         ClientAccess.zioMinecraft.gui.screen() instanceof ChatScreen
            ? 12.0F
            : 0.0F
      );
      ClientContext.frameTiming.recordFrame();
   }

   @Unique
   public void renderClientHud(GuiGraphicsExtractor graphics, boolean manageProjection) {
      if (ClientAccess.zioMinecraft.level == null) {
         return;
      }
      boolean nameReplacementWasBypassed = NameProtectModule.replacementBypassed;
      if (nameReplacementWasBypassed) {
         NameProtectModule.replacementBypassed = false;
      }

      if (manageProjection) {
         GuiProjectionUtils.beginGuiProjection();
      }

      PoseStack poses = GuiProjectionUtils.toPoseStack(graphics);
      if (!ClientAccess.zioMinecraft.gui.hud.isHidden()
         && !ClientAccess.zioMinecraft.debugEntries.isOverlayVisible()) {
         HudRenderEvent hudEvent = HudRenderEvent.create(
            poses, graphics, RenderUtils.getPartialTick()
         );
         ClientAccess.eventBus
            .post(hudEvent);
      }

      HudRenderEvent.Unconditional unconditionalEvent = HudRenderEvent.Unconditional.create(
         poses, graphics, RenderUtils.getPartialTick()
      );
      ClientAccess.eventBus
         .post(unconditionalEvent);
      GuiDrawUtils.flush();
      if (manageProjection) {
         GuiProjectionUtils.restoreProjection();
      }

      if (nameReplacementWasBypassed) {
         NameProtectModule.replacementBypassed = true;
      }
   }
}
