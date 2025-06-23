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

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.math.Matrix3;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Plane;
import ru.m210projects.Build.Render.GdxRender.BuildCamera;
import ru.m210projects.Build.Render.TextureHandle.TextureManager;
import ru.m210projects.Build.Render.TextureHandle.TileData.PixelFormat;

public class ShaderManager {

    protected UniversalShader skyshader;
    protected UniversalShader texshader;
    protected UniversalShader skyshader32;
    protected UniversalShader texshader32;

    protected ShaderProgram bitmapShader;
    protected FadeShader fadeshader;

    protected ShaderProgram currentShaderProgram;
    protected Shader currentShader;
    protected UniversalShader currentUniversalShader;

    private int palette_numshades;

    // Without it Shader.values() will create Shader array every frame in reset()
    private Shader[] shaders = Shader.values();

    public Shader getShader() {
        return currentShader;
    }

    public PixelFormat getPixelFormat() {

        switch (currentShader) {
            case IndexedSkyShader:
            case IndexedWorldShader:
                return PixelFormat.Pal8;
            case RGBWorldShader:
            case RGBSkyShader:
            case BitmapShader:
            case FadeShader:
                return PixelFormat.Rgba;
        }

        return null;
    }

    public ShaderProgram getProgram() {
        return currentShaderProgram;
    }

    protected ShaderProgram check(Shader shader) {
        if (currentShader == shader) {
            return currentShaderProgram;
        }

        ShaderProgram sh = shader.get();
        if (currentShaderProgram != sh) {
            sh.bind();
            currentShader = shader;
            currentUniversalShader = getUniversalShader(shader);
        }
        return sh;
    }

    public void init(TextureManager textureCache, int palette_numshades) {
        this.palette_numshades = palette_numshades;
        skyshader = allocIndexedSkyShader(textureCache);
        Shader.IndexedSkyShader.set(skyshader);
        skyshader32 = allocRgbSkyShader(textureCache);
        Shader.RGBSkyShader.set(skyshader32);
        texshader = allocIndexedShader(textureCache);
        Shader.IndexedWorldShader.set(texshader);
        texshader32 = allocRgbShader(textureCache);
        Shader.RGBWorldShader.set(texshader32);
        bitmapShader = allocBitmapShader();
        Shader.BitmapShader.set(bitmapShader);
        fadeshader = allocFadeShader();
        Shader.FadeShader.set(fadeshader);
    }

    public boolean isInited() {
        return skyshader != null && skyshader32 != null && texshader != null && texshader32 != null && bitmapShader != null && fadeshader != null;
    }

    public void dispose() {
        if (skyshader != null) {
            skyshader.dispose();
        }
        if (skyshader32 != null) {
            skyshader32.dispose();
        }
        if (texshader != null) {
            texshader.dispose();
        }
        if (texshader32 != null) {
            texshader32.dispose();
        }
        if (bitmapShader != null) {
            bitmapShader.dispose();
        }
        if (fadeshader != null) {
            fadeshader.dispose();
        }

        for (Shader sh : Shader.values()) {
            sh.set(null);
        }
    }

    public void fog(boolean enable, float start, float end, float r, float g, float b) {
        if (currentUniversalShader != null)
            currentUniversalShader.setFog(enable, start, end, r, g, b);
    }

    public void fog(Shader shader, boolean enable, float start, float end, float r, float g, float b) {
        check(shader);
        UniversalShader universalShader = getUniversalShader(shader);
        if (universalShader != null)
            universalShader.setFog(enable, start, end, r, g, b);
    }

    public void mirror(boolean mirror) {
        if (currentUniversalShader != null)
            currentUniversalShader.mirror.set(mirror);
    }

    public void mirror(Shader shader, boolean mirror) {
        check(shader);
        UniversalShader universalShader = getUniversalShader(shader);
        if (universalShader != null)
            universalShader.mirror.set(mirror);
    }

    public void viewport(int cx1, int cy1, int cx2, int cy2) {
        Shader shader = this.getShader();
        viewport(shader, cx1, cy1, cx2, cy2);
    }

    public void viewport(Shader shader, int cx1, int cy1, int cx2, int cy2) {
        check(shader);
        UniversalShader universalShader = getUniversalShader(shader);
        if (universalShader != null) {
            if (cx1 == 0 && cy1 == 0 && cx2 == 0 && cy2 == 0) {
                universalShader.planeClipping.set(0);
                return;
            }

            universalShader.planeClipping.set(2);
            universalShader.viewport.set(cx1, Gdx.graphics.getBackBufferHeight() - cy1, cx2 + 1, Gdx.graphics.getBackBufferHeight() - cy2 - 1);
        }
    }

    public void frustum(Plane[] clipPlane) {
        if (currentUniversalShader != null)
            frustum(currentUniversalShader, clipPlane);
    }

    public void frustum(Shader shader, Plane[] clipPlane) {
        check(shader);
        UniversalShader universalShader = getUniversalShader(shader);
        if (universalShader != null)
            frustum(universalShader, clipPlane);
    }


    public void frustum(UniversalShader universalShader, Plane[] clipPlane) {
        if (universalShader != null) {
            if (clipPlane == null) {
                universalShader.planeClipping.set(0);
                return;
            }

            universalShader.planeClipping.set(1);
            universalShader.plane0.set(clipPlane[0].normal.x, clipPlane[0].normal.y, clipPlane[0].normal.z, clipPlane[0].d);
            universalShader.plane1.set(clipPlane[1].normal.x, clipPlane[1].normal.y, clipPlane[1].normal.z, clipPlane[1].d);
        }
    }

    public ShaderManager transform(Matrix4 transform) {
        if (currentUniversalShader != null)
            currentUniversalShader.transform.set(transform);

        return this;
    }

    public ShaderManager textureTransform(Matrix3 transform, int unit) {
        if (currentUniversalShader != null)
            currentUniversalShader.textureTransform.set(transform);

        return this;
    }

    public ShaderManager projection(Matrix4 projection) {
        if (currentUniversalShader != null)
            currentUniversalShader.projTrans.set(projection);

        return this;
    }

    public ShaderManager view(Matrix4 view) {
        if (currentUniversalShader != null)
            currentUniversalShader.modelView.set(view);

        return this;
    }

    public void transform(Shader shader, Matrix4 transform) {
        check(shader);
        UniversalShader universalShader = getUniversalShader(shader);
        if (universalShader != null)
            universalShader.transform.set(transform);
    }

    public boolean isSameTextureParams8(int pal, int shade, float alpha, boolean lastIndex) {
        if (currentUniversalShader != null) {
            return currentUniversalShader.draw255.get() == lastIndex &&
                   currentUniversalShader.getPal() == pal &&
                    currentUniversalShader.getShade() == shade &&
                    currentUniversalShader.alpha.get() == alpha;
        }

        return false;
    }

    public void textureParams8(Shader shader, int pal, int shade, float alpha, boolean lastIndex) {
        check(shader);
        UniversalShader universalShader = getUniversalShader(shader);
        if (universalShader != null) {
            textureParams8(universalShader, pal, shade, alpha, lastIndex);
        }
    }

    public void textureParams8(int pal, int shade, float alpha, boolean lastIndex) {
        if (currentUniversalShader != null) {
            textureParams8(currentUniversalShader, pal, shade, alpha, lastIndex);
        }
    }

    public void textureParams8(UniversalShader universalShader, int pal, int shade, float alpha, boolean lastIndex) {
        if (universalShader != null) {
            universalShader.setTextureParams(pal, shade);
            universalShader.draw255.set(lastIndex);
            universalShader.alpha.set(alpha);
        }
    }

    public void textureSize(int width, int height) {
        if (currentUniversalShader != null)
            currentUniversalShader.texSize.set(width, height);
    }

    public void visibility(Shader shader, float visibility) {
        check(shader);
        UniversalShader universalShader = getUniversalShader(shader);
        if (universalShader != null) {
            universalShader.visibility.set(visibility);
        }
    }

    public void visibility(float visibility) {
        if (currentUniversalShader != null) {
            currentUniversalShader.visibility.set(visibility);
        }
    }

    public void paletteFiltered(boolean enabled) {
        if (currentUniversalShader != null)
            currentUniversalShader.paletteFiltering.set(enabled);
    }

    public void softShading(boolean enabled) {
        if (currentUniversalShader != null)
            currentUniversalShader.softShading.set(enabled);
    }

    public void color(Shader shader, float r, float g, float b, float a) {
        check(shader);
        UniversalShader universalShader = getUniversalShader(shader);
        if (universalShader != null)
            universalShader.color.set(r, g, b, a);
    }

    public void color(float r, float g, float b, float a) {
        if (currentUniversalShader != null)
            currentUniversalShader.color.set(r, g, b, a);
    }

    public void prepare(UniversalShader shader, BuildCamera cam, int windowx1, int windowy1, int windowx2, int windowy2) {
        if (shader == null)
            return;

        shader.projTrans.set(cam.combined);
        shader.modelView.set(cam.view);
        shader.invProjectionView.set(cam.invProjectionView);
        shader.viewport.set(windowx1, windowy1, windowx2 - windowx1 + 1, windowy2 - windowy1 + 1);
        shader.planeClipping.set(0);
        shader.camera.set(cam.position.x, cam.position.y, cam.position.z);
    }

    public void prepare(BuildCamera cam, int windowx1, int windowy1, int windowx2, int windowy2) {
        if (currentUniversalShader != null)
            prepare(currentUniversalShader, cam, windowx1, windowy1, windowx2, windowy2);
    }

    public void prepare(Shader shader, BuildCamera cam, int windowx1, int windowy1, int windowx2, int windowy2) {
        check(shader);
        UniversalShader universalShader = getUniversalShader(shader);
        if (universalShader != null)
            prepare(currentUniversalShader, cam, windowx1, windowy1, windowx2, windowy2);
    }

    public ShaderProgram get(Shader shader) {
        switch (shader) {
            case IndexedWorldShader:
                return texshader;
            case RGBWorldShader:
                return texshader32;
            case IndexedSkyShader:
                return skyshader;
            case RGBSkyShader:
                return skyshader32;
            case BitmapShader:
                return bitmapShader;
            case FadeShader:
                return fadeshader;
        }
        return null;
    }

    public UniversalShader getUniversalShader(Shader shader) {
        if (shader == null)
            return null;

        switch (shader) {
            case IndexedWorldShader:
                return texshader;
            case RGBWorldShader:
                return texshader32;
            case IndexedSkyShader:
                return skyshader;
            case RGBSkyShader:
                return skyshader32;
            default:
                return null;
        }
    }

    public ShaderProgram bind(Shader shader) {
        if (currentShaderProgram != null) {
            Gdx.gl20.glUseProgram(0);
        }

        ShaderProgram sh = shader.get();
        if (sh != null) {
            sh.bind();
            currentShader = shader;
            currentUniversalShader = getUniversalShader(shader);
            return sh;
        }

        currentShaderProgram = null;
        currentShader = null;
        return sh;
    }

    public void reset() {

        for (Shader sh : shaders) {
            this.textureParams8(sh, 0, 0, 0, false);
            this.fog(sh, false, 0, 0, 0, 0, 0);
            this.viewport(sh, 0, 0, 0, 0);
            this.color(sh, 0, 0, 0, 0);
            this.mirror(sh, false);
        }

        unbind();
    }

    public void unbind() {
        if (currentShaderProgram != null) {
            Gdx.gl20.glUseProgram(0);
        }
        currentShaderProgram = null;
        currentShader = null;
    }

    public FadeShader allocFadeShader() {
        return new FadeShader() {
            @Override
            public void bind() {
                super.bind();
                currentShaderProgram = this;
            }
        };
    }

    public UniversalShader allocIndexedSkyShader(final TextureManager textureCache) {
        try {
            UniversalShader skyshader = new UniversalShader(
                    Gdx.files.classpath("ru/m210projects/Build/Render/GdxRender/Shaders/sky_vertex.glsl").readString(),
                    Gdx.files.classpath("ru/m210projects/Build/Render/GdxRender/Shaders/sky_fragment.glsl").readString(),
                    true,
                    textureCache,
                    palette_numshades) {
                @Override
                public void bind() {
                    super.bind();
                    currentShaderProgram = this;
                }

                @Override
                public void bindPalette(int unit) {
                    Gdx.gl.glActiveTexture(unit);
                    textureCache.getPalette().bind(1);
                }

                @Override
                public void bindPalookup(int unit, int pal) {
                    Gdx.gl.glActiveTexture(unit);
                    textureCache.getPalookup(pal).bind(2);
                }
            };

            if (!skyshader.isCompiled()) {
                throw new IllegalArgumentException("Shader compile error: " + skyshader.getLog());
            }

            return skyshader;
        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    public UniversalShader allocRgbSkyShader(final TextureManager textureCache) {
        try {
            UniversalShader shader = new UniversalShader(
                    Gdx.files.classpath("ru/m210projects/Build/Render/GdxRender/Shaders/sky_vertex.glsl").readString(),
                    Gdx.files.classpath("ru/m210projects/Build/Render/GdxRender/Shaders/sky_fragment_rgb.glsl").readString(),
                    false,
                    textureCache,
                    palette_numshades) {
                @Override
                public void bind() {
                    super.bind();
                    currentShaderProgram = this;
                }
            };
            if (!shader.isCompiled()) {
                throw new IllegalArgumentException("Error compiling shader: " + shader.getLog());
            }
            return shader;
        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    public UniversalShader allocIndexedShader(final TextureManager textureCache) {
        try {
            UniversalShader shader = new UniversalShader(
                    Gdx.files.classpath("ru/m210projects/Build/Render/GdxRender/Shaders/world_vertex.glsl").readString(),
                    Gdx.files.classpath("ru/m210projects/Build/Render/GdxRender/Shaders/world_fragment.glsl").readString(),
                    true,
                    textureCache,
                    palette_numshades) {
                @Override
                public void bindPalette(int unit) {
                    Gdx.gl.glActiveTexture(unit);
                    textureCache.getPalette().bind(1);
                }

                @Override
                public void bindPalookup(int unit, int pal) {
                    Gdx.gl.glActiveTexture(unit);
                    textureCache.getPalookup(pal).bind(2);
                }

                @Override
                public void bind() {
                    super.bind();
                    currentShaderProgram = this;
                }
            };

            return shader;
        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    public UniversalShader allocRgbShader(final TextureManager textureCache) {
        try {
            UniversalShader shader = new UniversalShader(
                    Gdx.files.classpath("ru/m210projects/Build/Render/GdxRender/Shaders/world_vertex.glsl").readString(),
                    Gdx.files.classpath("ru/m210projects/Build/Render/GdxRender/Shaders/world_fragment_rgb.glsl").readString(),
                    false,
                    textureCache,
                    palette_numshades) {
                @Override
                public void bind() {
                    super.bind();
                    currentShaderProgram = this;
                }
            };
            if (!shader.isCompiled()) {
                throw new IllegalArgumentException("Error compiling shader: " + shader.getLog());
            }

            return shader;
        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    public ShaderProgram allocBitmapShader() { // OrthoShader
        ShaderProgram shader = new ShaderProgram(BitmapShader.vertex, BitmapShader.fragment) {
            @Override
            public void bind() {
                super.bind();
                currentShaderProgram = this;
            }
        };
        if (!shader.isCompiled()) {
            throw new IllegalArgumentException("Error compiling shader: " + shader.getLog());
        }
        return shader;
    }

    @Override
    public String toString() {
        String out = "Current shader: ";
        Shader current = null;
        for (Shader sh : Shader.values()) {
            if (sh.get() == currentShaderProgram) {
                current = sh;
                break;
            }
        }
        if (current != null) {
            out += current.name();
        } else {
            out += "NULL";
        }
        return out;
    }

    public enum Shader {
        IndexedWorldShader, RGBWorldShader, IndexedSkyShader, RGBSkyShader, BitmapShader, FadeShader;

        private ShaderProgram shader;

        public void set(ShaderProgram shader) {
            this.shader = shader;
        }

        public ShaderProgram get() {
            return shader;
        }
    }
}
