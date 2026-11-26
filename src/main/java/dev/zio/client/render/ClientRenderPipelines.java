/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Zio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.zio.client.render;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.DepthStencilState;
import com.mojang.blaze3d.platform.CompareOp;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.RenderPipelines;

public final class ClientRenderPipelines {
   public static final Snippet MATRICES_PROJECTION_SNIPPET = RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
      .withBindGroupLayout(BindGroupLayouts.MATRICES_PROJECTION)
      .buildSnippet();
   public static final Snippet POSITION_TEX_COLOR_SNIPPET = RenderPipeline.builder(
         RenderPipelines.GUI_TEXTURED_SNIPPET
      )
      .withVertexShader("core/zio_pos_tex_color")
      .withFragmentShader("core/zio_pos_tex_color")
      .buildSnippet();
   public static final Snippet GUI_LINES_SNIPPET = RenderPipeline.builder(
         RenderPipelines.GUI_SNIPPET
      )
      .withVertexShader("core/gui")
      .withFragmentShader("core/gui")
      .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
      .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR_NORMAL_LINE_WIDTH)
      .withPrimitiveTopology(PrimitiveTopology.LINES)
      .buildSnippet();
   public static final Snippet WORLD_LINES_SNIPPET = RenderPipeline.builder(
         RenderPipelines.GUI_SNIPPET
      )
      .withVertexShader("core/zio_lines_smooth")
      .withFragmentShader("core/zio_lines_smooth")
      .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
      .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR_NORMAL_LINE_WIDTH)
      .withPrimitiveTopology(PrimitiveTopology.LINES)
      .withCull(false)
      .buildSnippet();
   public static final Snippet GUI_TRIANGLES_SNIPPET = RenderPipeline.builder(
         MATRICES_PROJECTION_SNIPPET
      )
      .withVertexShader("core/gui")
      .withFragmentShader("core/gui")
      .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
      .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
      .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
      .buildSnippet();
   public static final Snippet GUI_TRIANGLE_STRIP_SNIPPET = RenderPipeline.builder(
         MATRICES_PROJECTION_SNIPPET
      )
      .withVertexShader("core/gui")
      .withFragmentShader("core/gui")
      .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
      .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
      .withPrimitiveTopology(PrimitiveTopology.TRIANGLE_STRIP)
      .buildSnippet();
   public static final RenderPipeline POSITION_TEX_COLOR = RenderPipeline.builder(
         POSITION_TEX_COLOR_SNIPPET
      )
      .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
      .withPrimitiveTopology(PrimitiveTopology.QUADS)
      .withLocation("pipeline/zio_pos_tex_color")
      .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
      .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, true))
      .build();
   public static final RenderPipeline ENTITY_SOLID_TRANSLUCENT = RenderPipeline.builder(
         RenderPipelines.ENTITY_SNIPPET
      )
      .withVertexBinding(0, DefaultVertexFormat.ENTITY)
      .withPrimitiveTopology(PrimitiveTopology.QUADS)
      .withLocation("pipeline/entity_solid_transparent")
      .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
      .withBindGroupLayout(BindGroupLayouts.SAMPLER1)
      .build();
   public static final RenderPipeline ENTITY_CUTOUT_NO_CULL_TRANSLUCENT = RenderPipeline.builder(
         RenderPipelines.ENTITY_SNIPPET
      )
      .withVertexBinding(0, DefaultVertexFormat.ENTITY)
      .withPrimitiveTopology(PrimitiveTopology.QUADS)
      .withLocation("pipeline/entity_cutout_no_cull_transparent")
      .withShaderDefine("PER_FACE_LIGHTING")
      .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
      .withBindGroupLayout(BindGroupLayouts.SAMPLER1)
      .withCull(false)
      .build();
   public static final RenderPipeline ARMOR_CUTOUT_NO_CULL_TRANSLUCENT = RenderPipeline.builder(
         RenderPipelines.ENTITY_SNIPPET
      )
      .withVertexBinding(0, DefaultVertexFormat.ENTITY)
      .withPrimitiveTopology(PrimitiveTopology.QUADS)
      .withLocation("pipeline/armor_cutout_no_cull_transparent")
      .withShaderDefine("ALPHA_CUTOUT", 0.1F)
      .withShaderDefine("NO_OVERLAY")
      .withShaderDefine("PER_FACE_LIGHTING")
      .withCull(false)
      .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
      .build();
   public static final RenderPipeline FONT = RenderPipeline.builder(RenderPipelines.GUI_TEXTURED_SNIPPET)
      .withLocation("pipeline/zio_font")
      .withCull(false)
      .build();
   public static final RenderPipeline GUI_LINES = RenderPipeline.builder(
         GUI_LINES_SNIPPET
      )
      .withLocation("pipeline/gui_lines")
      .build();
   public static final RenderPipeline GUI_TRIANGLES = RenderPipeline.builder(
         GUI_TRIANGLES_SNIPPET
      )
      .withLocation("pipeline/gui_trigs")
      .build();
   public static final RenderPipeline GUI_TRIANGLE_STRIP = RenderPipeline.builder(
         GUI_TRIANGLE_STRIP_SNIPPET
      )
      .withLocation("pipeline/gui_trigs")
      .build();
   public static final RenderPipeline WORLD_TAG_QUADS = RenderPipeline.builder(RenderPipelines.DEBUG_FILLED_SNIPPET)
      .withLocation("pipeline/zio_world_tag_quads")
      .withCull(false)
      .withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, false))
      .build();
   public static final RenderPipeline WORLD_FILL = RenderPipeline.builder(
         RenderPipelines.DEBUG_FILLED_SNIPPET
      )
      .withLocation("pipeline/world_fill_pipeline")
      .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
      .withCull(false)
      .withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, true))
      .build();
   public static final RenderPipeline WORLD_FILL_LIGHTNING = RenderPipeline.builder(
         RenderPipelines.DEBUG_FILLED_SNIPPET
      )
      .withLocation("pipeline/world_fill_light_pipeline")
      .withColorTargetState(new ColorTargetState(BlendFunction.LIGHTNING))
      .withCull(false)
      .withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, true))
      .build();
   public static final RenderPipeline WORLD_FILL_DEPTH = RenderPipeline.builder(
         RenderPipelines.DEBUG_FILLED_SNIPPET
      )
      .withLocation("pipeline/world_fill_depth_pipeline")
      .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
      .withCull(false)
      .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, true))
      .build();
   public static final RenderPipeline WORLD_LINES = RenderPipeline.builder(
         WORLD_LINES_SNIPPET
      )
      .withLocation("pipeline/world_lines_pipeline")
      .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
      .withCull(false)
      .withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, true))
      .build();
   public static final RenderPipeline WORLD_LINES_LIGHTNING = RenderPipeline.builder(
         WORLD_LINES_SNIPPET
      )
      .withLocation("pipeline/world_lines_light_pipeline")
      .withColorTargetState(new ColorTargetState(BlendFunction.LIGHTNING))
      .withCull(false)
      .withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, true))
      .build();
   public static final RenderPipeline WORLD_LINES_DEPTH = RenderPipeline.builder(
         WORLD_LINES_SNIPPET
      )
      .withLocation("pipeline/world_lines_pipeline")
      .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
      .withCull(false)
      .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, true))
      .build();
   public static final RenderPipeline WORLD_LINE_STRIP = RenderPipeline.builder(
         WORLD_LINES_SNIPPET
      )
      .withVertexShader("core/position_color")
      .withFragmentShader("core/position_color")
      .withLocation("pipeline/world_lines_pipeline")
      .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
      .withPrimitiveTopology(PrimitiveTopology.DEBUG_LINE_STRIP)
      .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
      .withCull(false)
      .withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, true))
      .build();
   public static final RenderPipeline ENTITY_SHADER = RenderPipeline.builder(
         RenderPipelines.MATRICES_FOG_SNIPPET
      )
      .withVertexBinding(0, DefaultVertexFormat.POSITION)
      .withPrimitiveTopology(PrimitiveTopology.QUADS)
      .withLocation("pipeline/entity_shader_pipeline")
      .withVertexShader("core/position")
      .withFragmentShader("core/position")
      .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
      .withCull(false)
      .withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, true))
      .build();
   public static final RenderPipeline BLIT_TRANSLUCENT = RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
      .withLocation("pipeline/tracy_blit")
      .withVertexShader("core/screenquad")
      .withFragmentShader("core/blit_screen")
      .withBindGroupLayout(BindGroupLayouts.IN_SAMPLER)
      .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
      .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
      .build();
   public static final RenderPipeline BLIT_LIGHTNING = RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
      .withLocation("pipeline/tracy_blit")
      .withVertexShader("core/screenquad")
      .withFragmentShader("core/blit_screen")
      .withBindGroupLayout(BindGroupLayouts.IN_SAMPLER)
      .withColorTargetState(new ColorTargetState(BlendFunction.LIGHTNING))
      .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
      .build();
   public static final RenderPipeline BLIT_PREMULTIPLIED_ALPHA = RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
      .withLocation("pipeline/tracy_blit")
      .withVertexShader("core/screenquad")
      .withFragmentShader("core/blit_screen")
      .withBindGroupLayout(BindGroupLayouts.IN_SAMPLER)
      .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT_PREMULTIPLIED_ALPHA))
      .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
      .build();
   public static final RenderPipeline BLIT_NO_BLEND = RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
      .withLocation("pipeline/tracy_blit")
      .withVertexShader("core/screenquad")
      .withFragmentShader("core/blit_screen")
      .withBindGroupLayout(BindGroupLayouts.IN_SAMPLER)
      .withColorTargetState(ColorTargetState.DEFAULT)
      .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
      .build();
   public static final RenderPipeline AMBIENCE = RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
      .withLocation("pipeline/zio_ambience")
      .withVertexShader("core/screenquad")
      .withFragmentShader("core/zio_lightmap")
      .withBindGroupLayout(BindGroupLayouts.LIGHTMAP_INFO)
      .withVertexBinding(0, DefaultVertexFormat.POSITION)
      .withPrimitiveTopology(PrimitiveTopology.QUADS)
      .build();
   public static final RenderPipeline OCCLUSION = RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
      .withLocation("pipeline/zio_occlusion")
      .withVertexShader("core/screenquad")
      .withFragmentShader("core/zio_occlusion")
      .withBindGroupLayout(BindGroupLayouts.LIGHTMAP_INFO)
      .withVertexBinding(0, DefaultVertexFormat.POSITION)
      .withPrimitiveTopology(PrimitiveTopology.QUADS)
      .build();
   public static final RenderPipeline SHINE_GLINT = RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
      .withLocation("pipeline/zio_shine_glint")
      .withVertexShader("core/glint")
      .withFragmentShader("core/glint")
      .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
      .withCull(false)
      .withColorTargetState(new ColorTargetState(BlendFunction.GLINT))
      .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX)
      .withPrimitiveTopology(PrimitiveTopology.QUADS)
      .withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, false))
      .build();
   public static final RenderPipeline NAMETAG_ITEM = RenderPipeline.builder(
         RenderPipelines.ITEM_SNIPPET
      )
      .withLocation("pipeline/zio_nametag_item")
      .withShaderDefine("ALPHA_CUTOUT", 0.1F)
      .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
      .withCull(false)
      .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, true, -1.0F, 500000.0F))
      .build();
   public static final RenderPipeline NAMETAG_ITEM_ENTITY = RenderPipeline.builder(
         RenderPipelines.ENTITY_SNIPPET
      )
      .withLocation("pipeline/zio_nametag_item_entity")
      .withShaderDefine("ALPHA_CUTOUT", 0.1F)
      .withBindGroupLayout(BindGroupLayouts.SAMPLER1)
      .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
      .withCull(false)
      .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, true, -1.0F, 500000.0F))
      .build();
   public static final RenderPipeline NAMETAG_ITEM_GLINT = RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
      .withLocation("pipeline/zio_nametag_item_glint")
      .withVertexShader("core/glint")
      .withFragmentShader("core/glint")
      .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
      .withCull(false)
      .withColorTargetState(new ColorTargetState(BlendFunction.GLINT))
      .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX)
      .withPrimitiveTopology(PrimitiveTopology.QUADS)
      .withDepthStencilState(new DepthStencilState(CompareOp.EQUAL, false, -1.0F, 500000.0F))
      .build();

   public static boolean isGlint(RenderPipeline pipeline) {
      return pipeline == RenderPipelines.GLINT
         || pipeline == SHINE_GLINT
         || pipeline == NAMETAG_ITEM_GLINT;
   }

   public static RenderPipeline getNameTagItemPipeline(RenderPipeline pipeline) {
      if (pipeline == RenderPipelines.ITEM_TRANSLUCENT) {
         return NAMETAG_ITEM;
      }
      if (pipeline == RenderPipelines.GLINT) {
         return NAMETAG_ITEM_GLINT;
      }
      if (pipeline == RenderPipelines.ENTITY_SOLID
         || pipeline == RenderPipelines.ENTITY_CUTOUT_CULL
         || pipeline == RenderPipelines.ENTITY_CUTOUT
         || pipeline == RenderPipelines.ENTITY_CUTOUT_Z_OFFSET
         || pipeline == RenderPipelines.ITEM_CUTOUT
         || pipeline == RenderPipelines.ENTITY_TRANSLUCENT) {
         return NAMETAG_ITEM_ENTITY;
      }
      return null;
   }
}
