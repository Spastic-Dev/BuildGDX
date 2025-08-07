// This file is part of BuildGDX.
// Copyright (C) 2023-2024 Alexander Makarov-[M210] (m210-2007@mail.ru)
//
// BuildGDX is free software: you can redistribute it and/or modify
// it under the terms of the GNU General Public License as published by
// the Free Software Foundation, either version 3 of the License, or
// (at your option) any later version.
//
// BuildGDX is distributed in the hope that it will be useful,
// but WITHOUT ANY WARRANTY; without even the implied warranty of
// MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
// GNU General Public License for more details.
//
// You should have received a copy of the GNU General Public License
// along with BuildGDX.  If not, see <http://www.gnu.org/licenses/>.

package ru.m210projects.Build.Render.GdxRender.Shaders;

public class WorldShader {

	public static final String vertex = """
#ifdef GL_ES
#define LOWP lowp
    precision mediump float;
#else
#define LOWP
#endif

attribute vec4 a_position;
attribute vec2 a_texCoord0;
attribute vec4 a_color;

uniform mat4 u_modelView;
uniform mat4 u_projTrans;
uniform mat4 u_transform;
uniform mat3 u_texture_transform;
uniform vec3 u_cameraPos;
uniform bool u_mirror;

varying LOWP float v_dist;
varying vec2 v_texCoords;
varying vec4 v_color;
varying vec3 v_worldPos;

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
}
""";

	public static final String fragment = """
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
uniform vec3 u_cameraPos;

varying float v_dist;
varying vec2 v_texCoords;
varying vec3 v_worldPos;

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

    float fi = texture2D(u_texture, v_texCoords).r;
    if(fi == 1.0) {
        if(!u_draw255) {
            if(u_alpha >= 0.5)
               discard;
            gl_FragColor = vec4(0.01);
            return;
        }
        fi -= 0.5 / 256.0;
    }
    float index = texture2D(u_palookup, vec2(fi, getpalookup(u_shade))).r;
    if(index == 1.0) index -= 0.5 / 256.0;

    gl_FragColor = vec4(texture2D(u_palette, vec2(index, 0.0)).rgb, u_alpha);
}
""";

	public static final String fragmentRGB = """
uniform sampler2D u_texture;
varying vec2 v_texCoords;
varying vec4 v_color;
varying vec3 v_worldPos;

uniform mat4 u_invProjectionView;
uniform vec4 u_plane[2];
uniform vec4 u_viewport;
uniform vec4 u_color;
uniform int u_planeClipping;
uniform bool u_fogEnable;
uniform vec3 u_fogColor;
uniform int u_shade;
uniform float u_visibility;
uniform vec3 u_cameraPos;

uniform vec3 u_normal;

const int MAX_LIGHTS = 8;
uniform vec4 u_lightsData[8];
uniform int u_numLights;

float getpalookup(int dashade) {
    float davis = ((-gl_FragCoord.z / gl_FragCoord.w) / 64.0) * u_visibility;
    float shade = (min(max(float(dashade) + davis, 0.0), float(64 - 1)));
    return shade / 64.0;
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

vec3 computeSpecular(vec3 normal, vec3 viewDir, vec3 lightDir, float roughness, vec3 lightColor, vec3 specularColor) {
    vec3 N = normalize(normal);
    vec3 V = normalize(viewDir);
    vec3 L = normalize(lightDir);
    vec3 H = normalize(V + L); // halfway vector

    float shininess = 1.0 / max(roughness * roughness, 1e-4);
    float specAngle = max(dot(N, H), 0.0);
    float spec = pow(specAngle, shininess);

    return specularColor * lightColor * spec;
}

float luminance(vec3 color) {
    return dot(color, vec3(0.2126, 0.7152, 0.0722));
}

void decodeLightData(vec4 encoded, out vec3 color, out float radius, out vec3 direction, out float spotAngleMin, out float spotAngleMax) {
    float maxValue0to1 = 0.98;
    float angleMax = 180.0;

    float a = encoded.x;
    float b = encoded.y;
    float c = encoded.z;
    float d = encoded.w;

    float colorR = floor(a) / 255.0;
    float colorG = a - floor(a);
    float colorB = floor(b) / 255.0;
    color = vec3(colorR, colorG, colorB) / maxValue0to1;

    float dirX = b - floor(b);
    float dirY = floor(c) / 255.0;
    float dirZ = c - floor(c);
    direction = normalize((vec3(dirX, dirY, dirZ) - 0.5) / maxValue0to1);

    float spotMin0to1 = floor(d) / 255.0;
    float spotMax0to1 = d - floor(d);
    spotAngleMin = spotMin0to1 / maxValue0to1 * angleMax;
    spotAngleMax = spotMax0to1 / maxValue0to1 * angleMax;
    
    color = encoded.xyz; // debug
    radius = encoded.w;
}

vec3 computeLighting(vec3 diffuseColor) {
	vec3 result = vec3(0.0);

	float normalLength = length(u_normal);
	vec3 normal = normalize(u_normal);
	
	vec3 viewDir = v_worldPos - u_cameraPos;

	for (int i = 0; i < MAX_LIGHTS; ++i) {
		if (i >= u_numLights)
			 break;

		vec4 lightA = u_lightsData[i * 2 + 0]; // pos + intensity
		vec4 lightB = u_lightsData[i * 2 + 1]; // encoded

		vec3 lightPos = lightA.xyz / vec3(512.0, 512.0, 8192.0); // Engine coords scale;
		float intensity = lightA.w;

		if (intensity == 0.0)
			continue;

		vec3 lightColor;
		vec3 spotDir;
		float radius, spotMin, spotMax;
		decodeLightData(lightB, lightColor, radius, spotDir, spotMin, spotMax);

		vec3 lightDir = (lightPos - v_worldPos);
		float distanceFalloff = 1.0 - min(1.0, length(lightDir) / radius);
		distanceFalloff *= distanceFalloff;

		float NdotL = 1.0;
		if (normalLength != 0.0) {
			vec3 L = normalize(lightDir);
			NdotL = max(dot(normal, L), 0.0);
		}

		float spotEffect = 1.0;
		// TODO: debug spotlight
//		bool isSpot = (spotMin > 0.0 || spotMax > 0.0);
//
//		if (isSpot) {
//			vec3 toFrag = normalize(fragPos - lightPos);
//			float angleCos = dot(-spotDir, toFrag);
//			float minCos = cos(radians(spotMax));
//			float maxCos = cos(radians(spotMin));
//
//			if (angleCos < minCos) {
//				spotEffect = 0.0;
//			} else if (angleCos < maxCos) {
//				float t = (angleCos - minCos) / (maxCos - minCos);
//				spotEffect = clamp(t, 0.0, 1.0);
//			}
//		}

		float falloff = max(0.0, distanceFalloff * intensity * spotEffect);

		vec3 diffuse = diffuseColor * lightColor * NdotL;

		// TODO: if no specular texture, calculate it from color
		float specularMask = 1.0 - luminance(diffuseColor);
		specularMask = 1.0 - specularMask * specularMask;

		vec3 specular = computeSpecular(normal, -viewDir, lightDir, 0.3, lightColor, vec3(specularMask));

		result += (diffuse + specular) * falloff;
	}

	return result;
}

void main() {
    if((u_planeClipping == 1 && !isvisible()))
        discard;

    if(u_planeClipping == 2 && (gl_FragCoord.x < u_viewport.x || gl_FragCoord.x > u_viewport.z
         || gl_FragCoord.y < u_viewport.w || gl_FragCoord.y > u_viewport.y))
        discard;

    vec4 tex_color = texture2D(u_texture, v_texCoords);

	vec4 base = u_color * v_color * tex_color;
	
	vec3 litColor = computeLighting(tex_color.rgb);

	vec4 src = base + vec4(litColor, 0.0);

    if(u_fogEnable) {
        gl_FragColor = mix(src, vec4(u_fogColor, 1.0), getpalookup(u_shade));
        gl_FragColor.a = src.a;
    }
    else gl_FragColor = src;
}
""";

}
