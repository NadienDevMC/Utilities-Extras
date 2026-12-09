#version 150

uniform sampler2D Sampler0;
uniform vec4 ColorModulator;
uniform vec2 ScreenSize;

out vec4 fragColor;

void main() {
    vec3 color = texture(Sampler0, gl_FragCoord.xy / ScreenSize).rgb;
    fragColor = vec4(color, 1.0) * ColorModulator;
}
