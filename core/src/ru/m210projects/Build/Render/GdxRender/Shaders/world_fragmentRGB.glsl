uniform sampler2D u_texture;
uniform sampler2D u_normalMap;

varying vec2 v_texCoords;
varying vec4 v_color;
varying vec3 v_worldPos;
varying vec3 v_normal;
varying vec3 v_tangent;
varying vec3 v_binormal;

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
uniform bool u_normalMapping;

#define MAX_LIGHTS 32

uniform vec4 u_lightsData[MAX_LIGHTS];
uniform int u_numLights;

const float maxValue0to1 = 0.98;
const float angleMax = 180.0;
const float radiusMult = 100.0;
const float intensityMult = 0.01;
const float specularLevel = 0.75; // 1.0 is so... wet? 0.5 have bad visibility
const float specularMaskContrast = 0.5;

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

void decodeLightData(float positionW, vec4 encoded, out vec3 color, out float intensity, out float radius, out vec3 direction, out float spotAngleMin, out float spotAngleMax) {
    intensity = fract(positionW) / intensityMult;
    radius = floor(positionW) / radiusMult;

    float colorR = floor(encoded.x) / 255.0;
    float colorG = fract(encoded.x);
    float colorB = floor(encoded.y) / 255.0;
    color = vec3(colorR, colorG, colorB) / maxValue0to1;

    float dirX = fract(encoded.y);
    float dirY = floor(encoded.z) / 255.0;
    float dirZ = fract(encoded.z);
    direction = normalize((vec3(dirX, dirY, dirZ) - 0.5) / maxValue0to1);

    float spotMin0to1 = floor(encoded.w) / 255.0;
    float spotMax0to1 = fract(encoded.w);
    spotAngleMin = spotMin0to1 / maxValue0to1 * angleMax;
    spotAngleMax = spotMax0to1 / maxValue0to1 * angleMax;
}

vec3 computeLighting(vec3 diffuseColor, vec3 normal) {
	vec3 result = vec3(0.0);

	float normalLength = length(normal);

	vec3 viewDir = v_worldPos - u_cameraPos;

	for (int i = 0; i < MAX_LIGHTS; ++i) {
		if (i >= u_numLights)
			 break;

		vec4 lightA = u_lightsData[i * 2 + 0]; // pos + intensity
        float intensityRadiusEnc = lightA.w;

		if (intensityRadiusEnc == 0.0)
			continue;

        vec3 lightPos = lightA.xyz / vec3(512.0, 512.0, 8192.0); // Engine coords scale;
        vec4 lightB = u_lightsData[i * 2 + 1]; // encoded

        vec3 lightColor;
		vec3 spotDir;
		float intensity, radius, spotMin, spotMax;
		decodeLightData(intensityRadiusEnc, lightB, lightColor, intensity, radius, spotDir, spotMin, spotMax);

        if (radius == 0.0)
            continue;

        vec3 lightDir = (lightPos - v_worldPos);
        float lightSqrDistance = min(1.0, dot(lightDir, lightDir) / (radius * radius)); // optimization
        if (lightSqrDistance == 1.0)
            continue;

        float falloffLinear = 1.0 - sqrt(lightSqrDistance);
        float distanceFalloff = falloffLinear * falloffLinear;

        float spotEffect = 1.0;
        if (spotMin != 0.0 || spotMax != 0.0) {
            vec3 toFrag = normalize(v_worldPos - lightPos);
            float angleCos = dot(-spotDir, toFrag);
            float minCos = cos(radians(spotMax));
            float maxCos = cos(radians(spotMin));
            spotEffect = smoothstep(minCos, maxCos, angleCos);
        }

        float falloff = max(0.0, distanceFalloff * intensity * spotEffect);
        if (falloff == 0.0)
            continue;

        vec3 specular = vec3(0.0);

        float NdotL = 1.0;
		if (normalLength != 0.0) {
            vec3 L = normalize(lightDir);
            NdotL = max(dot(normal, L), 0.0);
            if (NdotL == 0.0)
                continue;

            float falloffSpecular = max(0.0, falloffLinear * spotEffect) * specularLevel;

            // TODO: if no specular texture, calculate it from color
            float specularMask = 1.0 - luminance(diffuseColor);
            specularMask = max(0.0, 1.0 - specularMask * specularMask * specularMaskContrast);

            specular = computeSpecular(normal, -viewDir, lightDir, 0.3, lightColor, vec3(specularMask)) * falloffSpecular;
        } else {
            NdotL = 0.33; // ~ 0.5 * median luminace of normal shading
        }

        vec3 diffuse = diffuseColor * lightColor * NdotL * falloff;

		result += diffuse + specular;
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

    vec3 normal = v_normal;

    if (u_normalMapping) {
        normal = texture2D(u_normalMap, v_texCoords).xyz;
        mat3 TBN = mat3(v_tangent, v_binormal, v_normal);
        normal = normalize(TBN * (normal * 2.0 - vec3(1.0)));
    }

    // tex_color = vec4(0.5, 0.5, 0.5, tex_color.a); // gray material for normals debug

    vec4 base = u_color * v_color * tex_color;

	vec3 litColor = computeLighting(tex_color.rgb, normal);

	vec4 src = (base + vec4(litColor, 0.0));

    if(u_fogEnable) {
        gl_FragColor = mix(src, vec4(u_fogColor, 1.0), getpalookup(u_shade));
        gl_FragColor.a = src.a;
    }
    else gl_FragColor = src;
}
