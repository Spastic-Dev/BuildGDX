#ifdef GL_ES
precision mediump float;
precision mediump int;
#endif

#ifndef NUM_SHADES
#define NUM_SHADES 64
#endif

#ifdef INDEXED_SHADER

uniform sampler2D u_texture;
uniform sampler2D u_palette;
uniform sampler2D u_palookup;
#ifdef DYNAMIC_LIGHTING
uniform sampler2D u_normalMap;
#endif

uniform int u_numshades;
uniform float u_visibility;
uniform int u_shade;
uniform bool u_draw255;

varying float v_dist;

#else // !INDEXED_SHADER

uniform sampler2D u_texture;
#ifdef DYNAMIC_LIGHTING
uniform sampler2D u_normalMap;
#endif

varying vec4 v_color;

#endif // !INDEXED_SHADER

varying vec2 v_texCoords;
varying vec3 v_normal;
varying vec3 v_tangent;
varying vec3 v_binormal;
varying vec3 v_worldPos;

uniform float u_alpha;
uniform mat4 u_invProjectionView;
uniform vec4 u_plane[2];
uniform vec4 u_viewport;
uniform int u_planeClipping;
uniform vec3 u_cameraPos;
uniform bool u_normalMapping;

#ifdef INDEXED_SHADER

uniform ivec2 u_texSize;
uniform bool u_paletteFiltering;
uniform bool u_softShading;

const float LOOKUP_SIZE = 64.0;
const float INDEX_MAX = 1.0 - 0.5 / 256.0;

float getpalookup(int dashade) {
    float davis = v_dist * u_visibility;
    float shade = (min(max(float(dashade) + davis, 0.0), float(u_numshades - 1)));
    return shade / LOOKUP_SIZE;
}

#else // !INDEXED_SHADER

uniform vec4 u_color;
uniform bool u_fogEnable;
uniform vec3 u_fogColor;
uniform int u_shade;
uniform float u_visibility;

float getpalookup(int dashade) {
    float davis = ((-gl_FragCoord.z / gl_FragCoord.w) / 64.0) * u_visibility;
    float shade = (min(max(float(dashade) + davis, 0.0), float(NUM_SHADES - 1)));
    return shade / float(NUM_SHADES);
}

#endif // !INDEXED_SHADER

#ifdef DYNAMIC_LIGHTING

#ifndef MAX_LIGHTS
#define MAX_LIGHTS 32
#endif // MAX_LIGHTS

uniform vec4 u_lightsData[MAX_LIGHTS];
uniform int u_numLights;

const float maxValue0to1 = 0.98;
const float angleMax = 180.0;
const float radiusMult = 100.0;
const float intensityMult = 0.01;
const float specularLevel = 0.2;
const float specularMaskContrast = 0.8;
const float dynamicLightStrengh = 4.0;

#endif // DYNAMIC_LIGHTING

const float ALPHA_CUT_DISABLE = 0.01;

vec4 getPos() {
    vec4 ndc;

#ifdef INDEXED_SHADER
    vec2 xy = gl_FragCoord.xy - vec2(u_viewport.xy);    ndc.xy = (2.0 * xy) / u_viewport.zw - 1.0;
#else // !INDEXED_SHADER
    vec2 xy = gl_FragCoord.xy - vec2(u_viewport.xy);
    ndc.xy = (2.0 * xy) / u_viewport.zw - 1.0;
#endif // !INDEXED_SHADER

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

#ifdef INDEXED_SHADER

vec4 textureSample(vec2 uv, bool unlit) {
    float fi = texture2D(u_texture, uv).r;
    if(fi == 1.0) {
        if (!u_draw255) {
            return vec4(0.00);
        }
        fi -= 0.5 / 256.0;
    }

    float lookup = unlit ? 0.0 : getpalookup(u_shade);

    if (u_softShading) {
        // bilinear blending between closest shade colors
        float blendWeight = fract(lookup * LOOKUP_SIZE);

        vec4 colour1, colour2;

        {
            float lookup1 = floor(lookup * LOOKUP_SIZE) / LOOKUP_SIZE;

            vec4 indexABWeight1 = texture2D(u_palookup, vec2(fi, lookup1));

            float indexA1 = min(indexABWeight1.r, INDEX_MAX);
            float indexB1 = min(indexABWeight1.g, INDEX_MAX);
            float blendWeight1 = indexABWeight1.b;

            vec4 colourA1 = vec4(texture2D(u_palette, vec2(indexA1, 0.0)).rgb, 1.0);
            vec4 colourB1 = vec4(texture2D(u_palette, vec2(indexB1, 0.0)).rgb, 1.0);

            colour1 = mix(colourA1, colourB1, blendWeight1);
        }

        {
            float lookup2 = ceil(lookup * LOOKUP_SIZE) / LOOKUP_SIZE;

            vec4 indexABWeight2 = texture2D(u_palookup, vec2(fi, lookup2));

            float indexA2 = min(indexABWeight2.r, INDEX_MAX);
            float indexB2 = min(indexABWeight2.g, INDEX_MAX);
            float blendWeight2 = indexABWeight2.b;

            vec4 colourA2 = vec4(texture2D(u_palette, vec2(indexA2, 0.0)).rgb, 1.0);
            vec4 colourB2 = vec4(texture2D(u_palette, vec2(indexB2, 0.0)).rgb, 1.0);

            colour2 = mix(colourA2, colourB2, blendWeight2);
        }

        return mix(colour1, colour2, blendWeight);
    }

    float index = min(texture2D(u_palookup, vec2(fi, lookup)).r, INDEX_MAX);
    return vec4(texture2D(u_palette, vec2(index, 0.0)).rgb, 1.0);
}

vec4 textureBilinearSample(vec2 uv, bool unlit) {
    vec2 texSize = vec2(u_texSize);
    vec2 texCoord = uv * texSize - 0.5;

    vec2 base = floor(texCoord);
    vec2 frac = fract(texCoord);

    vec2 p0 = (base + vec2(0.5, 0.5)) / texSize;
    vec2 p1 = (base + vec2(1.5, 0.5)) / texSize;
    vec2 p2 = (base + vec2(0.5, 1.5)) / texSize;
    vec2 p3 = (base + vec2(1.5, 1.5)) / texSize;

    vec4 c0 = textureSample(p0, unlit);
    vec4 c1 = textureSample(p1, unlit);
    vec4 c2 = textureSample(p2, unlit);
    vec4 c3 = textureSample(p3, unlit);

    vec4 x0 = mix(c0, c1, frac.x);
    vec4 x1 = mix(c2, c3, frac.x);
    return mix(x0, x1, frac.y);
}
#endif // INDEXED_SHADER

#ifdef DYNAMIC_LIGHTING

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

vec3 SRGBtoLinear(vec3 srgbColor) {
    return pow(srgbColor, vec3(2.2));
}

vec3 LinearToSRGB(vec3 linearColor) {
    return pow(linearColor, vec3(1.0 / 2.2));
}

vec3 computeLighting(vec3 diffuseColorSrc, vec3 normal) {
    vec3 result = vec3(0.0);

    vec3 diffuseColor = SRGBtoLinear(diffuseColorSrc);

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

        lightColor = SRGBtoLinear(lightColor);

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

#endif // DYNAMIC_LIGHTING

void main() {
    if((u_planeClipping == 1 && !isvisible())) {
        discard;
    }

    if(u_planeClipping == 2 &&
    (gl_FragCoord.x < u_viewport.x || gl_FragCoord.x > u_viewport.z
    || gl_FragCoord.y < u_viewport.w || gl_FragCoord.y > u_viewport.y))	{
        discard;
    }

    if (u_alpha == ALPHA_CUT_DISABLE) { // ROR or mirror
        gl_FragColor = vec4(0.);
        return;
    }

#ifdef INDEXED_SHADER

    vec4 colour;
    if (u_paletteFiltering)
        colour = textureBilinearSample(v_texCoords, false);
    else
        colour = textureSample(v_texCoords, false);

    if (colour.a < 0.33) // Transparent bit2
        discard;

#else // !INDEXED_SHADER

    vec4 tex_color = texture2D(u_texture, v_texCoords);
    if (tex_color.a < 0.001) // total transparent
        discard;

    vec4 colour = u_color * v_color * tex_color;

    if (u_fogEnable) {
        colour = mix(colour, vec4(u_fogColor, 1.0), getpalookup(u_shade));
        colour.a = colour.a;
    }

#endif // !INDEXED_SHADER

#ifdef DYNAMIC_LIGHTING
#ifdef INDEXED_SHADER

    vec3 colourUnlit;
    if (u_paletteFiltering)
        colourUnlit = textureBilinearSample(v_texCoords, true).rgb;
    else
        colourUnlit = textureSample(v_texCoords, true).rgb;

#else // !INDEXED_SHADER

    vec3 colourUnlit = tex_color.rgb;

#endif // !INDEXED_SHADER

    // colourUnlit = vec3(0.5); // gray material for lighting debug

    vec3 normal = v_normal;

    if (u_normalMapping) {
        normal = texture2D(u_normalMap, v_texCoords).xyz;
        mat3 TBN = mat3(v_tangent, v_binormal, v_normal);
        normal = normalize(TBN * (normal * 2.0 - vec3(1.0)));
    }

    vec3 litColor = computeLighting(colourUnlit, normal);

    colour.xyz = LinearToSRGB(SRGBtoLinear(colour.xyz) + litColor * dynamicLightStrengh);

//    if (length(normal) != 0.0) { // normals debug
//        colour.xyz = colour.xyz * 0.1 + 0.9 * normalize(normal) * 0.5 + vec3(0.5);
//    }

#endif //DYNAMIC_LIGHTING

    gl_FragColor = vec4(colour.rgb, colour.a * u_alpha);
}
