#ifdef GL_ES
#define LOWP lowp
    precision mediump float;
#else
#define LOWP
#endif

attribute vec4 a_position;
attribute vec3 a_normal;
attribute vec2 a_texCoord0;
attribute vec4 a_color;
attribute vec3 a_tangent;
attribute vec3 a_binormal;

uniform mat4 u_modelView;
uniform mat4 u_projTrans;
uniform mat4 u_transform;
uniform mat3 u_texture_transform;
uniform mat3 u_normals_transform;
uniform vec3 u_cameraPos;
uniform bool u_mirror;
uniform bool u_doubleSided;

varying LOWP float v_dist;
varying vec2 v_texCoords;
varying vec4 v_color;
varying vec3 v_worldPos;
varying vec3 v_normal;
varying vec3 v_tangent;
varying vec3 v_binormal;

void main() {
    v_texCoords = vec2(u_texture_transform * vec3(a_texCoord0, 1.0));
    v_color = a_color;
    v_color.a = v_color.a * (255.0/254.0);
    vec4 mv = u_modelView * u_transform  * a_position;
    gl_Position = u_projTrans * u_transform * a_position;
    if(u_mirror)
        gl_Position.x *= -1.0;
    v_dist = mv.z / mv.w;
	v_worldPos = (u_transform * a_position).xyz;

    v_normal = normalize(u_normals_transform * a_normal);
    v_tangent = normalize(u_normals_transform * a_tangent);
    v_binormal = normalize(u_normals_transform * a_binormal);

    if (u_doubleSided && dot(v_normal, normalize(u_cameraPos - v_worldPos)) < 0.0) {
        v_normal *= -1.0;
    }
}
