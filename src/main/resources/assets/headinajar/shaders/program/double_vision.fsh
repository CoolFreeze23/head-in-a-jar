#version 150

// Mirror Image's cost: the picture laid over itself a few pixels apart, as if seen twice.
uniform sampler2D DiffuseSampler;
uniform vec2 InSize;
uniform vec2 Offset;

in vec2 texCoord;

out vec4 fragColor;

void main(){
    vec2 shift = Offset / InSize;
    vec4 left = texture(DiffuseSampler, texCoord - shift);
    vec4 right = texture(DiffuseSampler, texCoord + shift);
    fragColor = vec4(mix(left.rgb, right.rgb, 0.5), 1.0);
}
