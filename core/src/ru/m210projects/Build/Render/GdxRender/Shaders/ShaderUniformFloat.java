package ru.m210projects.Build.Render.GdxRender.Shaders;

import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;

public class ShaderUniformFloat extends ShaderUniformBase<Float> {
	public ShaderUniformFloat(String name, UniversalShader shader) {
		super(name, shader);
	}

	@Override
	protected int getType() {
		return GL20.GL_FLOAT;
	}

	@Override
	protected Float getDefaultValue() {
		return 0.0f;
	}

	@Override
	public void set(Float value) {
		this.value = value;
		if (isActive()) {
			shader.setUniformf(location, value);
		}
	}
}
