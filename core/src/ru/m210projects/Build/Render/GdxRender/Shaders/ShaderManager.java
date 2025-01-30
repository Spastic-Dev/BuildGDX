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
import ru.m210projects.Build.Render.TextureHandle.UniversalShader;

public class ShaderManager {

    protected UniversalShader skyshader;
    protected UniversalShader texshader;
    protected UniversalShader skyshader32;
    protected UniversalShader texshader32;

    protected ShaderProgram bitmapShader;
    protected FadeShader fadeshader;

    protected UniversalShader currentUniversalShader;
    protected ShaderProgram currentShaderProgram;
    protected Shader currentShader;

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

    public Boolean isPaletteParamsEqual(int pal, int shade, float alpha, Boolean drawLastIndex) {
        UniversalShader shader  = getCurrentUniShader();
        if (shader == null)
            return false;

        return shader.draw255.getBoolean() == drawLastIndex &&
               shader.getPal() == pal &&
               shader.getShade() == shade &&
               shader.alpha.getFloat() == alpha;
    }

    private UniversalShader getCurrentUniShader() {

        switch (currentShader) {
            case IndexedSkyShader:
                return skyshader;
            case IndexedWorldShader:
                return texshader;
            case RGBWorldShader:
                return texshader32;
            case RGBSkyShader:
                return skyshader32;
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
        }
        return sh;
    }

    public void init(TextureManager textureCache, int palette_numshades) {
        this.palette_numshades = palette_numshades;
        skyshader = loadShaderFromFiles("sky_vertex.glsl", "sky_fragment.glsl", true, textureCache);
        Shader.IndexedSkyShader.set(skyshader);
        skyshader32 = loadShaderFromSources(SkyShader.vertex, SkyShader.fragmentRGB, false, textureCache);
        Shader.RGBSkyShader.set(skyshader32);
        texshader = loadShaderFromFiles("world_vertex.glsl", "world_fragment.glsl", true, textureCache);
        Shader.IndexedWorldShader.set(texshader);
        texshader32 = loadShaderFromFiles("world_vertex.glsl", "world32_fragment.glsl", true, textureCache);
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
        switch (getShader()) {
            case RGBWorldShader:
                texshader32.setFog(enable, start, end, r, g, b);
                break;
        }
    }

    public void fog(Shader shader, boolean enable, float start, float end, float r, float g, float b) {
        check(shader);

        switch (shader) {
            case RGBWorldShader:
                texshader32.setFog(enable, start, end, r, g, b);
                break;
        }
    }

    public void mirror(boolean mirror) {
        UniversalShader shader = getCurrentUniShader();
        if (shader != null)
            shader.mirror.set(mirror);
    }

    public void mirror(Shader shader, boolean mirror) {
        check(shader);

        switch (shader) {
            case IndexedWorldShader:
            case RGBWorldShader:
            case IndexedSkyShader:
            case RGBSkyShader:
                getCurrentUniShader().mirror.set(mirror);
                break;
        }
    }

    public void viewport(Shader shader, int cx1, int cy1, int cx2, int cy2) {
        check(shader);

        if (shader == Shader.IndexedWorldShader ||
            shader == Shader.RGBWorldShader) {
            UniversalShader uniShader = getCurrentUniShader();

            if (cx1 == 0 && cy1 == 0 && cx2 == 0 && cy2 == 0) {
                uniShader.planeClipping.set(0);;
                return;
            }

            uniShader.planeClipping.set(2);

            float bbh = Gdx.graphics.getBackBufferHeight();
            uniShader.viewport.set((float)cx1, bbh - cy1, cx2 + 1.0f, bbh - cy2 - 1.0f);
        }
    }

    public void viewport(int cx1, int cy1, int cx2, int cy2) {
        viewport(this.getShader(), cx1, cy1, cx2, cy2);
    }

    public void frustum(Shader shader, Plane[] clipPlane) {
        check(shader);

        if (shader == Shader.IndexedWorldShader ||
            shader == Shader.RGBWorldShader) {

            UniversalShader uniShader = getCurrentUniShader();

            if (clipPlane == null) {
                uniShader.planeClipping.set(0);
                return;
            }

            uniShader.planeClipping.set(1);
            uniShader.plane0.set(clipPlane[0].normal.x, clipPlane[0].normal.y, clipPlane[0].normal.z, clipPlane[0].d);

            // XXX world_plane1 doesn't find
            uniShader.plane1.set(clipPlane[1].normal.x, clipPlane[1].normal.y, clipPlane[1].normal.z, clipPlane[1].d);
        }
    }

    public void frustum(Plane[] clipPlane) {
        frustum(this.getShader(), clipPlane);
    }

    public ShaderManager transform(Matrix4 transform) {
        UniversalShader shader = getCurrentUniShader();
        if (shader != null)
            shader.transform.set(transform);

        return this;
    }

    public void textureTransform(Shader shader, Matrix3 transform) {
        check(shader);

        switch (shader) {
            case IndexedWorldShader:
            case RGBWorldShader:
                getCurrentUniShader().textureTransform.set(transform);
                break;
        }
    }

    public ShaderManager textureTransform(Matrix3 transform, int unit) {
        Shader shader = this.getShader();
        if (shader != null) {
            textureTransform(shader, transform);
        }

        return this;
    }

    public ShaderManager projection(Matrix4 projection) {
        Shader shader = this.getShader();

        switch (shader) {
            case IndexedWorldShader:
            case RGBWorldShader:
                getCurrentUniShader().projTrans.set(projection);
                break;
            case BitmapShader:
                bitmapShader.setUniformMatrix("u_projTrans", projection); // XXX
                break;
        }

        return this;
    }

    public ShaderManager view(Matrix4 view) {
        Shader shader = this.getShader();

        switch (shader) {
            case IndexedWorldShader:
            case RGBWorldShader:
                getCurrentUniShader().modelView.set(view);
                break;
            case BitmapShader:
                break;
        }

        return this;
    }

    public void textureParams(Shader shader, int pal, int shade, float alpha, boolean lastIndex) {
        check(shader);

        switch (shader) {
            case IndexedWorldShader:
            case IndexedSkyShader:
            case RGBWorldShader:
            case RGBSkyShader:
                getCurrentUniShader().setTextureParams(pal, shade);
                getCurrentUniShader().draw255.set(lastIndex);
                getCurrentUniShader().alpha.set(alpha);
                break;
        }
    }

    public void textureParams(int pal, int shade, float alpha, boolean lastIndex) {
        textureParams(this.getShader(), pal, shade, alpha, lastIndex);
    }

    public void textureSize(int width, int height) {
        Shader shader = this.getShader();

        switch (shader) {
            case IndexedWorldShader:
            case IndexedSkyShader:
                getCurrentUniShader().texSize.set(width, height);
                break;
        }
    }

    public void paletteFiltered(boolean enabled) {
        Shader shader = this.getShader();

        switch (shader) {
            case IndexedWorldShader:
            case IndexedSkyShader:
                getCurrentUniShader().paletteFiltering.set(enabled);
                break;
        }
    }

    public void softShading(boolean enabled) {
        Shader shader = this.getShader();

        switch (shader) {
            case IndexedWorldShader:
                getCurrentUniShader().softShading.set(enabled);
                break;
        }
    }

    public void color(Shader shader, float r, float g, float b, float a) {
        check(shader);

        switch (shader) {
            case RGBWorldShader:
            case RGBSkyShader:
                getCurrentUniShader().color.set(r, g, b, a);
                break;
        }
    }

    public void alphaCut(boolean enabled) {
        UniversalShader shader = getCurrentUniShader();
        if (shader != null) {
            shader.alphaCut.set(enabled);
        }
    }

    public void shade(int shade) {
        UniversalShader shader = getCurrentUniShader();
        if (shader != null) {
            shader.setTextureParams(shade);
        }
    }

    public void visibility(int visibility) {
        UniversalShader shader = getCurrentUniShader();
        if (shader != null) {
            shader.visibility.set(visibility);
        }
    }

    public void color(float r, float g, float b, float a) {
        color(this.getShader(), r, g, b, a);
    }

    public void prepare(BuildCamera cam, int windowx1, int windowy1, int windowx2, int windowy2) {
        UniversalShader shader = getCurrentUniShader();
        if (shader != null) {
            shader.projTrans.set(cam.combined);
            shader.modelView.set(cam.view);
            shader.invProjectionView.set(cam.invProjectionView);
            shader.viewport.set((float)windowx1, (float)windowy1, windowx2 - windowx1 + 1.0f, windowy2 - windowy1 + 1.0f);
            shader.planeClipping.set(0);
            shader.camera.set(cam.position.x, cam.position.y, cam.position.z);
        }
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

    public ShaderProgram bind(Shader shader) {
        if (currentShaderProgram != null) {
            Gdx.gl20.glUseProgram(0);
        }

        ShaderProgram sh = shader.get();
        if (sh != null) {
            sh.bind();
            currentShader = shader;
            return sh;
        }

        currentShaderProgram = null;
        currentShader = null;
        return sh;
    }

    public void reset() {

        for (Shader sh : shaders) {
            this.textureParams(sh, 0, 0, 0, false);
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

    public UniversalShader loadShaderFromSources(String vertexShader, String fragmentShader, Boolean isPaletted, final TextureManager textureCache) {
        try {
            UniversalShader shader = new UniversalShader(
                    vertexShader,
                    fragmentShader,
                    isPaletted,
                    textureCache,
                    palette_numshades) {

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

    public UniversalShader loadShaderFromFiles(String vertexFilename, String fragmentFilename, Boolean isPaletted, final TextureManager textureCache) {
        try {
            return loadShaderFromSources(
                Gdx.files.classpath("ru/m210projects/Build/Render/GdxRender/Shaders/" + vertexFilename).readString(),
                Gdx.files.classpath("ru/m210projects/Build/Render/GdxRender/Shaders/" + fragmentFilename).readString(),
                isPaletted,
                textureCache
            );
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
