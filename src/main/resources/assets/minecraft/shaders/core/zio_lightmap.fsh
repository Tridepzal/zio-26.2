#version 330

layout(std140) uniform LightmapInfo {
    float SkyFactor;
    float BlockFactor;
    float NightVisionFactor;
    float DarknessScale;
    float BossOverlayWorldDarkeningFactor;
    float BrightnessFactor;
    vec3 BlockLightTint;
    vec3 SkyLightColor;
    vec3 AmbientColor;
    vec3 NightVisionColor;
} lightmapInfo;

in vec2 texCoord;

out vec4 fragColor;

float get_brightness(float level) {
    return level / (4.0 - 3.0 * level);
}

void main() {
    if (texCoord.x * 16 < 15 || texCoord.y * 16 < 15) {
        fragColor = vec4(lightmapInfo.AmbientColor, 1.0);
    } else {
        fragColor = vec4(1.0);
    }
}
