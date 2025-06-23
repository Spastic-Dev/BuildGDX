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

package ru.m210projects.Build.Render.GdxRender.Shaders;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import ru.m210projects.Build.Render.TextureHandle.TextureManager;

import java.util.ArrayList;

public abstract class UniversalShader extends ShaderProgram {

	private final ArrayList<ShaderUniformBase> uniforms = new ArrayList<>();
	private final ArrayList<ShaderUniformSampler2D> samplers = new ArrayList<>();

	// can be used from outside
	public ShaderUniformMatrix4 projTrans = new ShaderUniformMatrix4("u_projTrans", this);
	public ShaderUniformMatrix4 modelView = new ShaderUniformMatrix4("u_modelView", this);
	public ShaderUniformMatrix4 invProjectionView = new ShaderUniformMatrix4("u_invProjectionView", this);
	public ShaderUniformFloat4 viewport = new ShaderUniformFloat4("u_viewport", this);
	public ShaderUniformBool mirror = new ShaderUniformBool("u_mirror", this);
	public ShaderUniformInt planeClipping = new ShaderUniformInt("u_planeClipping", this);
	public ShaderUniformFloat4 plane0 = new ShaderUniformFloat4("u_plane[0]", this);
	public ShaderUniformFloat4 plane1 = new ShaderUniformFloat4("u_plane[1]", this);
	public ShaderUniformMatrix4 transform = new ShaderUniformMatrix4("u_transform", this);
	public ShaderUniformMatrix3 textureTransform = new ShaderUniformMatrix3("u_texture_transform", this);
	public ShaderUniformInt2 texSize = new ShaderUniformInt2("u_texSize", this);
	public ShaderUniformFloat4 color = new ShaderUniformFloat4("u_color", this);
	public ShaderUniformFloat3 camera = new ShaderUniformFloat3("u_camera", this);
	public ShaderUniformInt numShades = new ShaderUniformInt("u_numshades", this);
	public ShaderUniformFloat alpha = new ShaderUniformFloat("u_alpha", this);
	public ShaderUniformBool draw255 = new ShaderUniformBool("u_draw255", this);
	public ShaderUniformBool paletteFiltering = new ShaderUniformBool("u_paletteFiltering", this);
	public ShaderUniformBool softShading = new ShaderUniformBool("u_softShading", this);
	public ShaderUniformBool alphaCut = new ShaderUniformBool("u_alphaCut", this);
	public ShaderUniformFloat visibility = new ShaderUniformFloat("u_visibility", this);

	// only by setters because need additional logic
	private final ShaderUniformBool fogEnable = new ShaderUniformBool("u_fogenable", this);
	private final ShaderUniformFloat fogStart = new ShaderUniformFloat("u_fogstart", this);
	private final ShaderUniformFloat fogEnd = new ShaderUniformFloat("u_fogend", this);
	private final ShaderUniformFloat3 fogColour = new ShaderUniformFloat3("u_fogcolour", this);
	private final ShaderUniformInt shade = new ShaderUniformInt("u_shade", this);

	private final ShaderUniformSampler2D texture = new ShaderUniformSampler2D("u_texture", this);
	private final ShaderUniformSampler2D palette = new ShaderUniformSampler2D("u_palette", this);
	private final ShaderUniformSampler2D palLookup = new ShaderUniformSampler2D("u_palookup", this);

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

	public void addUniform(ShaderUniformBase uniform) {
		uniforms.add(uniform);
	}

	public void addSampler(ShaderUniformSampler2D sampler) {
		samplers.add(sampler);
		sampler.setTextureChannel(samplers.size() - 1);
	}

	@Override
	public void bind() {
		super.bind();

		for(ShaderUniformBase uniform : uniforms)
			uniform.reset();

		isBinded = true;
	}

	public void unbind() {
		Gdx.gl20.glUseProgram(0);
		isBinded = false;
	}


	public void uploadUniforms() {
        uniforms.forEach(ShaderUniformBase::uploadValue);
	}

	public void resetUniforms() {
        uniforms.forEach(ShaderUniformBase::reset);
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
		return this.palette.get();
	}

	public int getShade() {
		return this.shade.get();
	}

	public void bindPalette(int unit) {}

	public void bindPalookup(int unit, int pal) {}

//	public void setTextureParams(int pal, int shade) {
//		setUniformi(numshadesloc, numshades);
//
//		bindPalette(GL20.GL_TEXTURE1);
//		setUniformi(paletteloc, 1);
//
//		bindPalookup(GL20.GL_TEXTURE2, pal);
//		this.lastPal = pal;
//		setUniformi(palookuploc, 2);
//
//		setUniformi(shadeloc, shade);
//		this.lastShade = shade;
//		Gdx.gl.glActiveTexture(GL20.GL_TEXTURE0);
//	}

	public void setTextureParams(int pal, int shade) {
		setTextureParams(shade);

		// bind necessary textures for palette mode
		if (isPaletted) {
			numShades.set(numshades);

//			bindPalette(GL20.GL_TEXTURE1);
//			setUniformi(palette, 1);
//
//			bindPalookup(GL20.GL_TEXTURE2, pal);
//			this.lastPal = pal;
//			setUniformi(palLookup.getLocation(), 2);
//
//			setUniformi(shadeloc, shade);
//			this.lastShade = shade;
//			Gdx.gl.glActiveTexture(GL20.GL_TEXTURE0);
			if (this.palette.isActive()) {
				//Gdx.gl.glActiveTexture(GL20.GL_TEXTURE1);
				//palette.set(1);
				//textureCache.getPalette().bind(1);
				palette.set(textureCache.getPalette().getTextureObjectHandle());
			}
//
			if (this.palLookup.isActive()) {
//				Gdx.gl.glActiveTexture(GL20.GL_TEXTURE2);
//				textureCache.getPalookup(pal).bind(2);
//				palLookup.set(2);
				palLookup.set(textureCache.getPalookup(pal).getTextureObjectHandle());
			}
		}

		Gdx.gl.glActiveTexture(GL20.GL_TEXTURE0);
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
