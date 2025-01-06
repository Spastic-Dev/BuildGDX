// This file is part of Gdx.
// Copyright (C) 2017-2021  Alexander Makarov-[M210] (m210-2007@mail.ru)
//
// Gdx is free software: you can redistribute it and/or modify
// it under the terms of the GNU General Public License as published by
// the Free Software Foundation, either version 3 of the License, or
// (at your option) any later version.
//
// Gdx is distributed in the hope that it will be useful,
// but WITHOUT ANY WARRANTY; without even the implied warranty of
// MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
// GNU General Public License for more details.
//
// You should have received a copy of the GNU General Public License
// along with Gdx.  If not, see <http://www.gnu.org/licenses/>.

package ru.m210projects.Build.Render.TextureHandle;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;

public abstract class UniversalShader extends ShaderProgram {

	// can be used from outside
	public ShaderUniform projTrans = new ShaderUniform("u_projTrans", ShaderUniform.Type.Matrix4, this);
	public ShaderUniform modelView = new ShaderUniform("u_modelView", ShaderUniform.Type.Matrix4, this);
	public ShaderUniform invProjectionView = new ShaderUniform("u_invProjectionView", ShaderUniform.Type.Matrix4, this);
	public ShaderUniform viewport = new ShaderUniform("u_viewport", ShaderUniform.Type.Float4, this);
	public ShaderUniform mirror = new ShaderUniform("u_mirror", ShaderUniform.Type.Bool, this);
	public ShaderUniform planeClipping = new ShaderUniform("u_planeClipping", ShaderUniform.Type.Int1, this);
	public ShaderUniform plane0 = new ShaderUniform("u_plane[0]", ShaderUniform.Type.Float4, this);
	public ShaderUniform plane1 = new ShaderUniform("u_plane[1]", ShaderUniform.Type.Float4, this);
	public ShaderUniform transform = new ShaderUniform("u_transform", ShaderUniform.Type.Matrix4, this);
	public ShaderUniform textureTransform = new ShaderUniform("u_texture_transform", ShaderUniform.Type.Matrix3, this);
	public ShaderUniform texSize = new ShaderUniform("u_texSize", ShaderUniform.Type.Int2, this);
	public ShaderUniform color = new ShaderUniform("u_color", ShaderUniform.Type.Float4, this);
	public ShaderUniform camera = new ShaderUniform("u_camera", ShaderUniform.Type.Float3, this);
	public ShaderUniform numShades = new ShaderUniform("u_numshades", ShaderUniform.Type.Int1, this);
	public ShaderUniform alpha = new ShaderUniform("u_alpha", ShaderUniform.Type.Float1, this);
	public ShaderUniform draw255 = new ShaderUniform("u_draw255", ShaderUniform.Type.Bool, this);
	public ShaderUniform paletteFiltering = new ShaderUniform("u_paletteFiltering", ShaderUniform.Type.Bool, this);
	public ShaderUniform softShading = new ShaderUniform("u_softShading", ShaderUniform.Type.Bool, this);
	public ShaderUniform alphaCut = new ShaderUniform("u_alphaCut", ShaderUniform.Type.Bool, this);
	public ShaderUniform visibility = new ShaderUniform("u_visibility", ShaderUniform.Type.Int1, this);

	// only by setters because need additional logic
	private ShaderUniform fogEnable = new ShaderUniform("u_fogenable", ShaderUniform.Type.Bool, this);
	private ShaderUniform fogStart = new ShaderUniform("u_fogstart", ShaderUniform.Type.Float1, this);
	private ShaderUniform fogEnd = new ShaderUniform("u_fogend", ShaderUniform.Type.Float1, this);
	private ShaderUniform fogColour = new ShaderUniform("u_fogcolour", ShaderUniform.Type.Float3, this);
	private ShaderUniform palette = new ShaderUniform("u_palette", ShaderUniform.Type.Int1, this);
	private ShaderUniform palLookup = new ShaderUniform("u_palookup", ShaderUniform.Type.Int1, this);
	private ShaderUniform shade = new ShaderUniform("u_shade", ShaderUniform.Type.Int1, this);

	protected final Boolean isPaletted;
	protected final int numshades;
	protected final TextureManager textureCache;

	protected boolean isBinded;

	public UniversalShader(String vertexShader, String fragmentShader, Boolean isPaletted, TextureManager textureCache, int numshades) throws Exception {
		super(vertexShader, fragmentShader);

		if (!isCompiled()) {
			throw new Exception("Shader compile error: " + getLog());
		}

		this.isPaletted = isPaletted;
		this.textureCache = textureCache;

		this.numshades = numshades;
		this.numShades.set(numshades);
	}

	@Override
	public void bind() {
		super.bind();
		isBinded = true;
	}

	public void unbind() {
		Gdx.gl20.glUseProgram(0);
		isBinded = false;
	}

	public boolean isBinded() {
		return isBinded;
	}

//	public void setClip(float x1, float y1, float x2, float y2) {
//		setUniformf(cx1loc, x1);
//		setUniformf(cy1loc, ydim - y1);
//		setUniformf(cx2loc, x2);
//		setUniformf(cy2loc, ydim - y2);
//	}

	public void setTextureParams(int shade) {
		this.numShades.set(numshades);
		this.shade.set(shade);

		Gdx.gl.glActiveTexture(GL20.GL_TEXTURE0);
	}

	public void setFog(boolean enable, float start, float end, float r, float g, float b) {
		this.fogEnable.set(enable);
		this.fogStart.set(start);
		this.fogEnd.set(end);
		this.fogColour.set(r, g, b);
	}

	public int getPal() {
		return this.palette.getInteger();
	}

	public int getShade() {
		return this.shade.getInteger();
	}

	public void setTextureParams(int pal, int shade) {
		setTextureParams(shade);

		// bind necessary textures for palette mode
		if (isPaletted) {
			if (this.palette.isActive()) {
				Gdx.gl.glActiveTexture(GL20.GL_TEXTURE1);
				palette.set(1);
				textureCache.getPalette().bind(0);
			}

			if (this.palLookup.isActive()) {
				Gdx.gl.glActiveTexture(GL20.GL_TEXTURE2);
				textureCache.getPalookup(pal).bind(0);
				palLookup.set(2);
			}
		}
	}

//	public void setFogParams(boolean enable, float start, float end, float[] fogcolor) {
//		boolean binded = isBinded();
//		if (!binded)
//			begin();
//
//		if (!glfog) {
//			setUniformi(fogenableloc, -1);
//		} else {
//			setUniformi(fogenableloc, enable ? 1 : 0);
//			if (enable) {
//				setUniformf(fogstartloc, start);
//				setUniformf(fogendloc, end);
//				setUniform4fv(fogcolourloc, fogcolor, 0, 4);
//			}
//		}
//		if (!binded)
//			end();
//	}

}
