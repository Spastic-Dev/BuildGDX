#ifdef GL_ES
    precision mediump float;
    precision mediump int;
#endif

uniform sampler2D u_texture;
uniform sampler2D u_palette;
uniform sampler2D u_palookup;
uniform int u_numshades;
uniform float u_visibility;
uniform int u_shade;
uniform bool u_draw255;
uniform float u_alpha;

varying float v_dist;
varying vec2 v_texCoords;

uniform mat4 u_invProjectionView;
uniform vec4 u_plane[2];
uniform vec4 u_viewport;
uniform int u_planeClipping;

float getpalookup(int dashade) {
    float davis = v_dist * u_visibility;
    float shade = (min(max(float(dashade) + davis, 0.0), float(u_numshades - 1)));
    return shade / 64.0;
}

vec4 getPos() {
    vec4 ndc;
    vec2 xy = gl_FragCoord.xy - vec2(u_viewport.xy);    ndc.xy = (2.0 * xy) / u_viewport.zw - 1.0;
    ndc.z = (2.0 * gl_FragCoord.z) - 1.0;
    ndc.w = 1.0;

    vec4 worldCoords = u_invProjectionView * ndc;
    worldCoords.xyz /= worldCoords.w;
    worldCoords.xyz *= vec3(512.0, 512.0, 8192.0); // Engine coords scale
    worldCoords.w = 1.0;
    return worldCoords;
}

bool isvisible() {
    vec4 pos = getPos();
    for(int i = 0; i < 2; i++) {
        if(dot(u_plane[i], pos) < 0.0)
        return false;
    }
    return true;
}

void main() {
    if((u_planeClipping == 1 && !isvisible())) {
        discard;
    }

    if(u_planeClipping == 2 &&
    (gl_FragCoord.x < u_viewport.x || gl_FragCoord.x > u_viewport.z
    || gl_FragCoord.y < u_viewport.w || gl_FragCoord.y > u_viewport.y))	{
        discard;
    }

    float fi = texture2D(u_texture, v_texCoords).r;
    if(fi == 1.0) {
        if(!u_draw255) {
            if(u_alpha >= 0.5) {
                discard;
            }

            gl_FragColor = vec4(0.01);
            return;
        }
        fi -= 0.5 / 256.0;
    }

    float index = texture2D(u_palookup, vec2(fi, getpalookup(u_shade))).r;
    if (index == 1.0) {
        index -= 0.5 / 256.0;
    }

    gl_FragColor = vec4(texture2D(u_palette, vec2(index, 0.0)).rgb, u_alpha);
}