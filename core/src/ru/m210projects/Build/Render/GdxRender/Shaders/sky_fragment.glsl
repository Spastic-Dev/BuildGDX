#version 110

#ifdef GL_ES
    precision mediump float;
    precision mediump int;
#endif

uniform sampler2D u_texture;
uniform sampler2D u_palette;
uniform sampler2D u_palookup;

uniform int u_numshades;
uniform int u_shade;
uniform float u_alpha;
uniform vec3 u_camera;
varying vec4 v_pos;
const float PI = 3.1415926538;

float getpalookup(int dashade) {
    float shade = (min(max(float(dashade), 0.0), float(u_numshades - 1)));
    return shade / 64.0;
}

void main()
{
    vec4 pix = normalize(v_pos - vec4(u_camera, 1.0));
    vec2 uv = vec2((atan(pix.y, pix.x) + PI) / (2.0 * PI), pix.z / 2.0);
    uv = uv + 0.5;

    float fi = texture2D(u_texture, uv).r;
    if (fi == 1.0) {
        fi -= 0.5 / 256.0;
    }

    float index = texture2D(u_palookup, vec2(fi, getpalookup(u_shade))).r;
    if (index == 1.0) {
        index -= 0.5 / 256.0;
    }

    gl_FragColor = vec4(texture2D(u_palette, vec2(index, 0.0)).rgb, u_alpha);
}