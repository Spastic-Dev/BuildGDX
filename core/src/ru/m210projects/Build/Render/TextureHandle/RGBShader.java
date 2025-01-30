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

public abstract class RGBShader extends ShaderProgram {

	protected int numshadesloc;
	protected int visibilityloc;
	protected int shadeloc;
	//protected int alphaloc;

	protected int fogenableloc;
	protected int fogstartloc;
	protected int fogendloc;
	protected int fogcolourloc;

	protected int alphacutloc;

	private int colorloc;

	protected boolean isBinded;

	protected int lastPal, lastShade, lastVisibility;
	protected float lastAlpha;
	protected boolean drawLastIndex;
	protected int numshades;

	public RGBShader(String vertexShader, String fragmentShader, int numshades) throws Exception {
		super(vertexShader, fragmentShader);
		init(numshades);
	}

	protected void init(int numshades) throws Exception {
		if (!isCompiled()) {
			throw new Exception("Shader compile error: " + getLog());
		}

		this.numshades = numshades;

//		this.paletteloc = getUniformLocation("u_palette");
		this.numshadesloc = getUniformLocation("u_numshades");
		this.visibilityloc = getUniformLocation("u_visibility");
//		this.palookuploc = getUniformLocation("u_palookup");
		this.shadeloc = getUniformLocation("u_shade");
//		this.alphaloc = getUniformLocation("u_alpha");
//		this.draw255loc = getUniformLocation("u_draw255");
//		this.texsizeloc = getUniformLocation("u_texSize");
//		this.palettefilteredloc = getUniformLocation("u_paletteFiltering");
//		this.softshadingloc = getUniformLocation("u_softShading");
		this.fogenableloc = getUniformLocation("u_fogenable");
		this.fogstartloc = getUniformLocation("u_fogstart");
		this.fogendloc = getUniformLocation("u_fogend");
		this.fogcolourloc = getUniformLocation("u_fogcolour");
		this.alphacutloc = getUniformLocation("u_alphaCut");
//		this.cx1loc = getUniformLocation("u_cx1");
//		this.cy1loc = getUniformLocation("u_cy1");
//		this.cx2loc = getUniformLocation("u_cx2");
//		this.cy2loc = getUniformLocation("u_cy2");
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
		setUniformi(numshadesloc, numshades);

		setUniformi(shadeloc, shade);
		this.lastShade = shade;
		Gdx.gl.glActiveTexture(GL20.GL_TEXTURE0);
	}

	public void setFog(boolean enable, float start, float end, float r, float g, float b) {
		setUniformi(fogenableloc, enable ? 1 : 0);
		setUniformf(fogstartloc, start);
		setUniformf(fogendloc, end);
		setUniformf(fogcolourloc, r, g, b);
	}

	public void setAlphaCut(boolean enabled) {
		setUniformi(alphacutloc, enabled ? 1 : 0);
	}

//	public void setTransparent(float alpha) {
//		setUniformf(alphaloc, alpha);
//		this.lastAlpha = alpha;
//	}

	public void setVisibility(int vis) {
		setUniformf(visibilityloc, vis / 64.0f);
		this.lastVisibility = vis;
	}

	public int getVisibility() {
		return lastVisibility;
	}

	public float getTransparent() {
		return lastAlpha;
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
