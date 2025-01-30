#ifdef GL_ES
precision mediump float;
precision mediump int;
#endif

uniform sampler2D u_texture;

varying vec2 v_texCoords;
varying vec4 v_color;
varying float v_dist;

uniform mat4 u_invProjectionView;
uniform vec4 u_plane[2];
uniform vec4 u_viewport;
uniform vec4 u_color;
uniform int u_planeClipping;

uniform bool u_fogEnable;
uniform float u_fogEnd;
uniform float u_fogStart;
uniform vec3 u_fogColor;

uniform bool u_alphaCut;

uniform int u_numshades;
uniform float u_visibility;
uniform int u_shade;
uniform float u_alpha;

const float LOOKUP_SIZE = 64.0;

float getpalookup(int dashade) {
    float davis = v_dist * u_visibility;
    float shade = (min(max(float(dashade) + davis, 0.0), float(u_numshades - 1)));
    return shade / LOOKUP_SIZE;
}

float calcFog(float dist) {
    return clamp(1.0 - (u_fogEnd - dist) / (u_fogEnd - u_fogStart), 0.0, 1.0);
}

vec4 getPos() {
    vec4 ndc;
    vec2 xy = gl_FragCoord.xy - vec2(u_viewport.xy);
    ndc.xy = (2.0 * xy) / u_viewport.zw - 1.0;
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
    if((u_planeClipping == 1 && !isvisible()))
        discard;

   if(u_planeClipping == 2 && (gl_FragCoord.x < u_viewport.x || gl_FragCoord.x > u_viewport.z
     || gl_FragCoord.y < u_viewport.w || gl_FragCoord.y > u_viewport.y))
       discard;

    vec4 tex_color = texture2D(u_texture, v_texCoords);

    if(tex_color.a == 0.0)
        discard;

    vec4 src = u_color * v_color * tex_color;

    if(u_fogEnable) {
        gl_FragColor = mix(src, vec4(u_fogColor, 1.0), calcFog((gl_FragCoord.z / gl_FragCoord.w) / 64.0));
        gl_FragColor.a = src.a;
    }
    else gl_FragColor = src;
}
