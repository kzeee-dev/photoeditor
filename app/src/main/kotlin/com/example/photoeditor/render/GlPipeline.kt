package com.example.photoeditor.render

import android.graphics.Bitmap
import android.opengl.GLES30
import android.opengl.GLUtils
import com.example.photoeditor.model.EditParams

/**
 * Pipeline GPU tunggal: satu fragment shader dengan uniform per slider.
 * Dipakai oleh preview (GLSurfaceView) dan export offscreen agar hasilnya sama.
 * Urutan operasi: exposure -> white balance -> (sRGB) shadows/highlights/whites/blacks
 * -> contrast -> vibrance/saturation.
 */
class GlPipeline {
    private var program = 0
    private var texture = 0
    private val loc = HashMap<String, Int>()
    var imageWidth = 0; private set
    var imageHeight = 0; private set

    fun init() {
        program = link(VERTEX, FRAGMENT)
        listOf(
            "uTex", "uExposure", "uContrast", "uHighlights", "uShadows", "uWhites", "uBlacks",
            "uTemp", "uTint", "uVibrance", "uSaturation", "uShowOriginal",
        ).forEach { loc[it] = GLES30.glGetUniformLocation(program, it) }
        val t = IntArray(1)
        GLES30.glGenTextures(1, t, 0)
        texture = t[0]
        texture.let {
            GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, it)
            GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_MIN_FILTER, GLES30.GL_LINEAR)
            GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_MAG_FILTER, GLES30.GL_LINEAR)
            GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_WRAP_S, GLES30.GL_CLAMP_TO_EDGE)
            GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_WRAP_T, GLES30.GL_CLAMP_TO_EDGE)
        }
    }

    fun setBitmap(bmp: Bitmap) {
        GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, texture)
        GLUtils.texImage2D(GLES30.GL_TEXTURE_2D, 0, bmp, 0)
        imageWidth = bmp.width
        imageHeight = bmp.height
    }

    fun draw(p: EditParams, showOriginal: Boolean) {
        if (imageWidth == 0) return
        GLES30.glUseProgram(program)
        GLES30.glActiveTexture(GLES30.GL_TEXTURE0)
        GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, texture)
        GLES30.glUniform1i(loc.getValue("uTex"), 0)
        u("uExposure", p.exposure)
        u("uContrast", p.contrast / 100f)
        u("uHighlights", p.highlights / 100f)
        u("uShadows", p.shadows / 100f)
        u("uWhites", p.whites / 100f)
        u("uBlacks", p.blacks / 100f)
        u("uTemp", p.temp / 100f)
        u("uTint", p.tint / 100f)
        u("uVibrance", p.vibrance / 100f)
        u("uSaturation", p.saturation / 100f)
        u("uShowOriginal", if (showOriginal) 1f else 0f)
        GLES30.glDrawArrays(GLES30.GL_TRIANGLES, 0, 3)
    }

    private fun u(name: String, v: Float) = GLES30.glUniform1f(loc.getValue(name), v)

    private fun link(vs: String, fs: String): Int {
        val v = compile(GLES30.GL_VERTEX_SHADER, vs)
        val f = compile(GLES30.GL_FRAGMENT_SHADER, fs)
        val prog = GLES30.glCreateProgram()
        GLES30.glAttachShader(prog, v)
        GLES30.glAttachShader(prog, f)
        GLES30.glLinkProgram(prog)
        val ok = IntArray(1)
        GLES30.glGetProgramiv(prog, GLES30.GL_LINK_STATUS, ok, 0)
        check(ok[0] == GLES30.GL_TRUE) { "Link gagal: " + GLES30.glGetProgramInfoLog(prog) }
        return prog
    }

    private fun compile(type: Int, src: String): Int {
        val s = GLES30.glCreateShader(type)
        GLES30.glShaderSource(s, src)
        GLES30.glCompileShader(s)
        val ok = IntArray(1)
        GLES30.glGetShaderiv(s, GLES30.GL_COMPILE_STATUS, ok, 0)
        check(ok[0] == GLES30.GL_TRUE) { "Shader gagal: " + GLES30.glGetShaderInfoLog(s) }
        return s
    }

    private companion object {
        const val VERTEX = """#version 300 es
out vec2 vUv;
void main() {
    vec2 p = vec2(float((gl_VertexID << 1) & 2), float(gl_VertexID & 2));
    vUv = p;
    gl_Position = vec4(p * 2.0 - 1.0, 0.0, 1.0);
}"""

        const val FRAGMENT = """#version 300 es
precision highp float;
in vec2 vUv;
out vec4 outColor;
uniform sampler2D uTex;
uniform float uExposure, uContrast, uHighlights, uShadows, uWhites, uBlacks;
uniform float uTemp, uTint, uVibrance, uSaturation, uShowOriginal;

float luma(vec3 c) { return dot(c, vec3(0.2126, 0.7152, 0.0722)); }

void main() {
    vec3 src = texture(uTex, vec2(vUv.x, 1.0 - vUv.y)).rgb;
    if (uShowOriginal > 0.5) { outColor = vec4(src, 1.0); return; }

    // linear
    vec3 c = pow(src, vec3(2.2));
    c *= exp2(uExposure);
    c *= vec3(1.0 + 0.25 * uTemp, 1.0 - 0.15 * uTint, 1.0 - 0.25 * uTemp);

    // kembali ke ruang tampilan untuk operasi tonal
    vec3 s = pow(clamp(c, 0.0, 16.0), vec3(1.0 / 2.2));
    float l = luma(clamp(s, 0.0, 1.0));
    s += uShadows * 0.35 * pow(1.0 - l, 2.0);
    s += uHighlights * 0.35 * pow(l, 2.0);
    s += uBlacks * 0.15 * (1.0 - smoothstep(0.0, 0.25, l));
    s += uWhites * 0.15 * smoothstep(0.75, 1.0, l);
    s = (s - 0.5) * (1.0 + uContrast) + 0.5;

    // vibrance (lebih kuat pada warna pucat) + saturation
    float l2 = luma(s);
    float chroma = max(s.r, max(s.g, s.b)) - min(s.r, min(s.g, s.b));
    float k = 1.0 + uSaturation + uVibrance * (1.0 - chroma);
    s = mix(vec3(l2), s, max(k, 0.0));

    outColor = vec4(clamp(s, 0.0, 1.0), 1.0);
}"""
    }
}
