#version 150

uniform sampler2D Sampler0;
uniform vec4 ColorModulator;
uniform vec2 ScreenSize;
// Tamaño del portal en bloques
uniform vec2 PortalSize;
// x: ancho del borde suave en bloques (0 = corte seco), y: fuerza del brillo, z: tiempo en segundos
uniform vec4 EdgeParams;
uniform vec3 GlowColor;

in vec2 texCoord0;

out vec4 fragColor;

void main() {
    vec3 color = texture(Sampler0, gl_FragCoord.xy / ScreenSize).rgb;
    float alpha = 1.0;
    if (EdgeParams.x > 0.0) {
        vec2 edge = min(texCoord0, PortalSize - texCoord0);
        float t = clamp(min(edge.x, edge.y) / EdgeParams.x, 0.0, 1.0);
        alpha = t * t * (3.0 - 2.0 * t);
        // Banda de brillo que late justo donde la vista se funde con el portal
        float pulse = 0.75 + 0.25 * sin(EdgeParams.z * 2.0);
        float ring = clamp(sin(t * 3.14159265) * EdgeParams.y * pulse, 0.0, 1.0);
        color = mix(color, GlowColor, ring * 0.6);
        alpha = max(alpha, ring * 0.5);
    }
    fragColor = vec4(color, alpha) * ColorModulator;
}
