/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Zio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.zio.client.render.compat;

import com.mojang.blaze3d.IndexType;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.MeshData;
import net.minecraft.client.renderer.rendertype.PreparedRenderType;
import net.minecraft.client.renderer.rendertype.RenderType;

/**
 * Immediate-mode drawing for 26.2+, where vanilla removed {@code RenderType#draw(MeshData)}.
 * Uploads the mesh into short-lived GPU buffers and issues one render pass, mirroring the
 * behaviour of the 1.21.x immediate draw path.
 */
public final class ImmediateDraw {
   private ImmediateDraw() {
   }

   public static void draw(RenderType renderType, MeshData meshData) {
      try (meshData) {
         draw(renderType.prepare(), meshData);
      }
   }

   private static void draw(PreparedRenderType prepared, MeshData meshData) {
      MeshData.DrawState drawState = meshData.drawState();
      if (drawState.indexCount() <= 0) {
         return;
      }

      GpuDevice device = RenderSystem.getDevice();
      GpuBuffer vertexBuffer = device.createBuffer(() -> "Zio immediate vertex buffer", GpuBuffer.USAGE_VERTEX, meshData.vertexBuffer());
      GpuBuffer indexBuffer;
      IndexType indexType;
      boolean ownsIndexBuffer;
      if (meshData.indexBuffer() == null) {
         RenderSystem.AutoStorageIndexBuffer sequential = RenderSystem.getSequentialBuffer(drawState.primitiveTopology());
         indexBuffer = sequential.getBuffer(drawState.indexCount());
         indexType = sequential.type();
         ownsIndexBuffer = false;
      } else {
         indexBuffer = device.createBuffer(() -> "Zio immediate index buffer", GpuBuffer.USAGE_INDEX, meshData.indexBuffer());
         indexType = drawState.indexType();
         ownsIndexBuffer = true;
      }

      try {
         prepared.drawFromBuffer(vertexBuffer, indexBuffer, indexType, 0, 0, drawState.indexCount());
      } finally {
         vertexBuffer.close();
         if (ownsIndexBuffer) {
            indexBuffer.close();
         }
      }
   }
}
