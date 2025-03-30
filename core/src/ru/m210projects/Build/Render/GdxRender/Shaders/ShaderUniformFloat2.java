package ru.m210projects.Build.Render.GdxRender.Shaders;

import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;

public class ShaderUniformFloat2 extends ShaderUniformBase<float[]> {
	public ShaderUniformFloat2(String name, UniversalShader shader) {
		super(name, shader);
	}

	@Override
	protected int getType() {
		return GL20.GL_FLOAT_VEC2;
	}

	@Override
	protected float[] getDefaultValue() {
		return new float[]{0.0f, 0.0f};
	}

	@Override
	public void set(float[] values) {
		set(values[0], values[1]);
	}

	public void set(float x, float y) {
		this.value = new float[]{x, y};
		if (isActive()) {
			shader.setUniformf(location, x, y);
		}
	}
}
