package com.example.projectakhirgrafika.graphics;

import android.opengl.GLES20;

/**
 * Helper kompilasi dan linking shader OpenGL ES 2.0 (Phong/Blinn-Phong dan unlit/line).
 */
public final class ShaderHelper {
    private static final String LIT_VERTEX_SHADER =
            "uniform mat4 uMvpMatrix;\n" +
            "uniform mat4 uModelMatrix;\n" +
            "uniform mat4 uNormalMatrix;\n" +
            "attribute vec3 aPosition;\n" +
            "attribute vec3 aNormal;\n" +
            "varying vec3 vWorldPos;\n" +
            "varying vec3 vNormal;\n" +
            "void main() {\n" +
            "    vec4 worldPos = uModelMatrix * vec4(aPosition, 1.0);\n" +
            "    vWorldPos = worldPos.xyz;\n" +
            "    vNormal = normalize((uNormalMatrix * vec4(aNormal, 0.0)).xyz);\n" +
            "    gl_Position = uMvpMatrix * vec4(aPosition, 1.0);\n" +
            "}\n";

    private static final String LIT_FRAGMENT_SHADER =
            "precision mediump float;\n" +
            "uniform vec3 uLightPos;\n" +
            "uniform vec3 uViewPos;\n" +
            "uniform vec4 uColor;\n" +
            "varying vec3 vWorldPos;\n" +
            "varying vec3 vNormal;\n" +
            "void main() {\n" +
            "    vec3 n = normalize(vNormal);\n" +
            "    vec3 l = normalize(uLightPos - vWorldPos);\n" +
            "    vec3 v = normalize(uViewPos - vWorldPos);\n" +
            "    vec3 h = normalize(l + v);\n" +
            "    float diff = max(dot(n, l), 0.0);\n" +
            "    float spec = pow(max(dot(n, h), 0.0), 32.0) * 0.45;\n" +
            "    vec3 rgb = uColor.rgb * (0.28 + 0.72 * diff) + vec3(spec);\n" +
            "    gl_FragColor = vec4(rgb, uColor.a);\n" +
            "}\n";

    private static final String SIMPLE_VERTEX_SHADER =
            "uniform mat4 uMvpMatrix;\n" +
            "uniform float uPointSize;\n" +
            "attribute vec3 aPosition;\n" +
            "void main() {\n" +
            "    gl_Position = uMvpMatrix * vec4(aPosition, 1.0);\n" +
            "    gl_PointSize = uPointSize;\n" +
            "}\n";

    private static final String SIMPLE_FRAGMENT_SHADER =
            "precision mediump float;\n" +
            "uniform vec4 uColor;\n" +
            "void main() {\n" +
            "    gl_FragColor = uColor;\n" +
            "}\n";

    private static final String SKY_VERTEX_SHADER =
            "uniform mat4 uInvViewProjMatrix;\n" +
            "attribute vec2 aPosition;\n" +
            "varying vec3 vRayDir;\n" +
            "void main() {\n" +
            "    vec4 farPos = uInvViewProjMatrix * vec4(aPosition, 1.0, 1.0);\n" +
            "    vRayDir = farPos.xyz / max(abs(farPos.w), 0.0001);\n" +
            "    gl_Position = vec4(aPosition, 0.999, 1.0);\n" +
            "}\n";

    private static final String SKY_FRAGMENT_SHADER =
            "precision mediump float;\n" +
            "uniform float uTime;\n" +
            "varying vec3 vRayDir;\n" +
            "float hash(vec2 p) {\n" +
            "    p = fract(p * vec2(123.34, 456.21));\n" +
            "    p += dot(p, p + 45.32);\n" +
            "    return fract(p.x * p.y);\n" +
            "}\n" +
            "float noise(vec2 p) {\n" +
            "    vec2 i = floor(p);\n" +
            "    vec2 f = fract(p);\n" +
            "    f = f * f * (3.0 - 2.0 * f);\n" +
            "    float a = hash(i);\n" +
            "    float b = hash(i + vec2(1.0, 0.0));\n" +
            "    float c = hash(i + vec2(0.0, 1.0));\n" +
            "    float d = hash(i + vec2(1.0, 1.0));\n" +
            "    return mix(mix(a, b, f.x), mix(c, d, f.x), f.y);\n" +
            "}\n" +
            "float starLayer(vec2 uv, float scale, float threshold) {\n" +
            "    vec2 gv = fract(uv * scale) - 0.5;\n" +
            "    vec2 id = floor(uv * scale);\n" +
            "    float h = hash(id);\n" +
            "    if (h < threshold) return 0.0;\n" +
            "    vec2 offset = vec2(hash(id + 13.7), hash(id + 71.3)) - 0.5;\n" +
            "    float d = length(gv - offset * 0.65);\n" +
            "    float twinkle = 0.65 + 0.35 * sin(uTime * (1.5 + h * 3.0) + h * 40.0);\n" +
            "    return smoothstep(0.14, 0.01, d) * twinkle;\n" +
            "}\n" +
            "void main() {\n" +
            "    vec3 dir = normalize(vRayDir);\n" +
            "    float lon = atan(dir.z, dir.x) / 6.2831853 + 0.5;\n" +
            "    float lat = asin(clamp(dir.y, -1.0, 1.0)) / 3.1415926 + 0.5;\n" +
            "    vec2 uv = vec2(lon * 2.0, lat);\n" +
            "    vec3 col = mix(vec3(0.010, 0.018, 0.055), vec3(0.032, 0.058, 0.135), dir.y * 0.5 + 0.5);\n" +
            "    float bandDot = dot(dir, normalize(vec3(0.45, 0.65, -0.60)));\n" +
            "    float band = exp(-bandDot * bandDot * 14.0);\n" +
            "    float neb = noise(uv * 4.0) * 0.65 + noise(uv * 8.5 + 4.2) * 0.35;\n" +
            "    col += vec3(0.11, 0.16, 0.34) * band * neb * 1.15;\n" +
            "    col += vec3(0.18, 0.11, 0.26) * band * smoothstep(0.45, 0.85, neb) * 0.65;\n" +
            "    float s1 = starLayer(uv, 28.0, 0.88);\n" +
            "    float s2 = starLayer(uv + 5.3, 52.0, 0.92) * 0.7;\n" +
            "    col += vec3(0.88, 0.93, 1.0) * (s1 + s2);\n" +
            "    gl_FragColor = vec4(col, 1.0);\n" +
            "}\n";

    private ShaderHelper() {
    }

    public static int createLitProgram() {
        return linkProgram(LIT_VERTEX_SHADER, LIT_FRAGMENT_SHADER);
    }

    public static int createSimpleProgram() {
        return linkProgram(SIMPLE_VERTEX_SHADER, SIMPLE_FRAGMENT_SHADER);
    }

    public static int createSkyProgram() {
        return linkProgram(SKY_VERTEX_SHADER, SKY_FRAGMENT_SHADER);
    }

    private static int compileShader(int type, String source) {
        int shader = GLES20.glCreateShader(type);
        if (shader == 0) {
            throw new IllegalStateException("Gagal membuat shader OpenGL.");
        }
        GLES20.glShaderSource(shader, source);
        GLES20.glCompileShader(shader);
        int[] compiled = new int[1];
        GLES20.glGetShaderiv(shader, GLES20.GL_COMPILE_STATUS, compiled, 0);
        if (compiled[0] == 0) {
            String log = GLES20.glGetShaderInfoLog(shader);
            GLES20.glDeleteShader(shader);
            throw new IllegalStateException("Error kompilasi shader: " + log);
        }
        return shader;
    }

    private static int linkProgram(String vertexSource, String fragmentSource) {
        int vs = compileShader(GLES20.GL_VERTEX_SHADER, vertexSource);
        int fs = compileShader(GLES20.GL_FRAGMENT_SHADER, fragmentSource);
        int program = GLES20.glCreateProgram();
        if (program == 0) {
            throw new IllegalStateException("Gagal membuat program OpenGL.");
        }
        GLES20.glAttachShader(program, vs);
        GLES20.glAttachShader(program, fs);
        GLES20.glLinkProgram(program);
        int[] linked = new int[1];
        GLES20.glGetProgramiv(program, GLES20.GL_LINK_STATUS, linked, 0);
        GLES20.glDeleteShader(vs);
        GLES20.glDeleteShader(fs);
        if (linked[0] == 0) {
            String log = GLES20.glGetProgramInfoLog(program);
            GLES20.glDeleteProgram(program);
            throw new IllegalStateException("Error linking program: " + log);
        }
        return program;
    }
}
