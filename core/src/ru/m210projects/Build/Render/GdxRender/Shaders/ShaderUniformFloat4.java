package ru.m210projects.Build.Render.GdxRender.Shaders;

import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;

public class ShaderUniformFloat4 extends ShaderUniformBase<float[]> {
	public ShaderUniformFloat4(String name, UniversalShader shader) {
		super(name, shader);
	}

	@Override
	protected int getType() {
		return GL20.GL_FLOAT_VEC4;
	}

	@Override
	protected float[] getDefaultValue() {
		return new float[]{0.0f, 0.0f, 0.0f, 0.0f};
	}

	@Override
	public void set(float[] values) {
		set(values[0], values[1], values[2], values[3]);
	}

	public void set(float x, float y, float z, float w) {
		this.value = new float[]{x, y, z, w};
		if (isActive()) {
			shader.setUniformf(location, x, y, z, w);
		}
	}
}
