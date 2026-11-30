#version 120

// Volumetric mist for the Witchwood Forest.
//
// For each pixel, march from the camera toward the scene point (read back from the depth
// buffer) and add up how much mist the ray passes through. The mist lives in a slab over
// the biome: dense along the forest floor, thinning with height, and gone a few blocks above
// the canopy. Large noise breaks it into drifting banks. Because it is a real volume, it is
// soft against every block and visible from outside the forest.
//
// All positions are relative to the view entity's feet, matching the world render origin.

uniform sampler2D depthTex;  // scene depth, copied from Minecraft's framebuffer
uniform sampler2D gridTex;   // 4x4 block columns: r = how Witchwood the column is, g = floor y / 255, b = mist ceiling y / 255
uniform sampler3D noiseTex;  // tileable fractal noise

uniform mat4 invProj;
uniform mat4 invView;
uniform vec2 depthTexSize;   // depth texture size in pixels
uniform float feetY;         // absolute y of the view entity's feet
uniform vec2 gridOffset;     // feet xz minus the grid's corner, in blocks
uniform float gridSize;      // blocks covered by gridTex along each side
uniform vec3 noiseOffset;    // feet position wrapped to the noise period
uniform float time;          // ticks
uniform vec3 mistColor;
uniform float density;       // extinction per block inside a full bank
uniform float maxDist;       // stop marching this far from the camera
uniform vec2 slabY;          // lowest floor and highest ceiling with mist, absolute y

// Steps scale with the length of the ray inside the slab: about one per 1.5 blocks, so a pixel
// looking at a trunk three blocks away does a handful, not the full count.
// Share of the density left between banks; higher is more even, lower is patchier.
const float HAZE = 0.35;

const int MAX_STEPS = 40;
const float MIN_STEPS = 6.0;
const float STEP_BLOCKS = 1.5;

float mistAt(vec3 p) {
    vec2 uv = (p.xz + gridOffset) / gridSize;
    if (uv.x <= 0.0 || uv.y <= 0.0 || uv.x >= 1.0 || uv.y >= 1.0) return 0.0;
    vec3 g = texture2D(gridTex, uv).rgb;
    if (g.r < 0.01) return 0.0;

    float y = p.y + feetY;
    float floorY = g.g * 255.0;
    float ceilY = g.b * 255.0;
    float h = y - floorY;

    // Dense blanket at the floor that thins with height and stops above the canopy.
    float body = smoothstep(-1.5, 0.5, h) * exp(-max(h, 0.0) * 0.11);
    float ceiling = 1.0 - smoothstep(ceilY - 6.0, ceilY + 3.0, y);
    if (body * ceiling < 0.001) return 0.0;

    // World-anchored noise, flattened so banks spread wider than they are tall.
    vec3 w = p + noiseOffset;
    float banks = texture3D(noiseTex, vec3(w.x + time * 0.020, w.y * 2.0, w.z + time * 0.012) / 96.0).r;
    float detail = texture3D(noiseTex, vec3(w.x - time * 0.035, w.y * 1.5 + time * 0.01, w.z + time * 0.025) / 32.0).r;
    float shape = smoothstep(0.32, 0.78, banks * 0.75 + detail * 0.25);

    return g.r * body * ceiling * (HAZE + (1.0 - HAZE) * shape) * density;
}

void main() {
    vec2 uv = gl_FragCoord.xy / depthTexSize;
    float depth = texture2D(depthTex, uv).r;

    vec4 ndc = vec4(uv * 2.0 - 1.0, depth * 2.0 - 1.0, 1.0);
    vec4 viewPos = invProj * ndc;
    viewPos /= viewPos.w;
    vec3 scenePos = (invView * vec4(viewPos.xyz, 1.0)).xyz;
    vec3 camPos = (invView * vec4(0.0, 0.0, 0.0, 1.0)).xyz;

    vec3 ray = scenePos - camPos;
    float sceneDist = length(ray);
    vec3 dir = ray / max(sceneDist, 0.0001);
    if (depth >= 1.0) sceneDist = maxDist;   // sky
    float tMax = min(sceneDist, maxDist);

    // Only march the part of the ray inside the mist slab.
    float camY = camPos.y + feetY;
    float tEnter = 0.0;
    float tExit = tMax;
    if (abs(dir.y) > 0.0001) {
        float ta = (slabY.x - camY) / dir.y;
        float tb = (slabY.y - camY) / dir.y;
        tEnter = max(tEnter, min(ta, tb));
        tExit = min(tExit, max(ta, tb));
    } else if (camY < slabY.x || camY > slabY.y) {
        discard;
    }
    if (tExit <= tEnter) discard;

    float segment = tExit - tEnter;
    float steps = clamp(ceil(segment / STEP_BLOCKS), MIN_STEPS, float(MAX_STEPS));
    float stepLen = segment / steps;
    // Per-pixel offset turns banding from the coarse steps into fine, even grain.
    float jitter = fract(52.9829189 * fract(dot(gl_FragCoord.xy, vec2(0.06711056, 0.00583715))));
    float t = tEnter + stepLen * jitter;
    float transmittance = 1.0;
    for (int i = 0; i < MAX_STEPS; i++) {
        if (float(i) >= steps) break;
        float d = mistAt(camPos + dir * t);
        transmittance *= exp(-d * stepLen);
        if (transmittance < 0.02) {
            transmittance = 0.0;
            break;
        }
        t += stepLen;
    }

    if (transmittance > 0.995) discard;
    // Blended as scene * alpha + colour, so alpha carries what still shows through.
    gl_FragColor = vec4(mistColor * (1.0 - transmittance), transmittance);
}
