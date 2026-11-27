Open Zio 2.4.4 ported to **Minecraft 26.2**.

**Requirements**
- Minecraft 26.2
- Fabric Loader 0.20.1 or newer
- Fabric API 0.161.0+26.2
- Java 25

**Files**
- `zio-2.4.4-mc26.2.jar`: the mod; put it in `.minecraft/mods`
- `zio-2.4.4-mc26.2-sources.jar`: Java sources for this build
- "Source code" (zip / tar.gz): the full repository at this release

**Known differences from the 1.21.11 version**
- ESP "Beds" no longer works (beds are not block entities since 26.1).
- Translucent held block items (NoRender hand opacity) were removed with the vanilla class they used.
- With a vanilla screen open (e.g. inventory), Zio's HUD now draws below that screen.
- The raw OpenGL post-process shaders need the OpenGL backend (not the new Vulkan option).
