#version 110

#ifdef GL_ES
    precision mediump float;
    precision mediump int;
#endif

uniform sampler2D u_texture;
uniform vec3 u_camera;
varying vec4 v_pos;
const float PI = 3.1415926538;

void main()
{
    vec4 pix = normalize(v_pos - vec4(u_camera, 1.0));
    vec2 uv = vec2((atan(pix.y, pix.x) + PI) / (2.0 * PI), pix.z / 2.0);
    uv = uv + 0.5;
    gl_FragColor = texture2D(u_texture, uv);
}
