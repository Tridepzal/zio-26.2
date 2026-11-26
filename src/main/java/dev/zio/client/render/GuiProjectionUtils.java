/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Zio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.zio.client.render;

import com.mojang.blaze3d.ProjectionType;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import dev.zio.client.ClientAccess;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.Projection;
import net.minecraft.client.renderer.ProjectionMatrixBuffer;
import org.joml.Matrix3x2fStack;
import org.joml.Matrix4f;

public final class GuiProjectionUtils implements ClientAccess {
   private static final Projection GUI_PROJECTION = new Projection();
   private static ProjectionMatrixBuffer guiProjectionBuffer;
   private static GpuBufferSlice savedProjectionBuffer;
   private static ProjectionType savedProjectionType;
   private static Matrix4f savedModelView;

   public static void restoreProjection() {
      if (savedModelView == null) {
         return;
      }
      RenderSystem.setProjectionMatrix(savedProjectionBuffer, savedProjectionType);
      RenderSystem.getModelViewStack().set(savedModelView);
      savedProjectionBuffer = null;
      savedProjectionType = null;
      savedModelView = null;
   }

   public static void beginGuiProjection() {
      if (savedModelView != null) {
         return;
      }
      Window window = zioMinecraft.getWindow();
      float guiWidth = (float)window.getWidth() / (float)window.getGuiScale();
      float guiHeight = (float)window.getHeight() / (float)window.getGuiScale();
      savedProjectionBuffer = RenderSystem.getProjectionMatrixBuffer();
      savedProjectionType = RenderSystem.getProjectionType();
      Matrix4f modelView = RenderSystem.getModelViewStack();
      savedModelView = new Matrix4f(modelView);
      GUI_PROJECTION.setupOrtho(1000.0F, 11000.0F, guiWidth, guiHeight, true);
      if (guiProjectionBuffer == null) {
         guiProjectionBuffer = new ProjectionMatrixBuffer("gui_mio");
      }
      RenderSystem.setProjectionMatrix(guiProjectionBuffer.getBuffer(GUI_PROJECTION), ProjectionType.ORTHOGRAPHIC);
      modelView.identity().translate(0.0F, 0.0F, -11000.0F);
   }

   public static PoseStack toPoseStack(Matrix3x2fStack guiPose) {
      PoseStack poseStack = new PoseStack();
      Pose pose = poseStack.last();
      Matrix4f matrix = pose.pose();
      matrix.set(
         guiPose.m00(), guiPose.m01(), 0.0F, 0.0F,
         guiPose.m10(), guiPose.m11(), 0.0F, 0.0F,
         0.0F, 0.0F, 1.0F, 0.0F,
         guiPose.m20(), guiPose.m21(), 0.0F, 1.0F
      );
      return poseStack;
   }

   public static PoseStack toPoseStack(GuiGraphicsExtractor graphics) {
      return toPoseStack(graphics.pose());
   }

   private GuiProjectionUtils() {
   }
}
