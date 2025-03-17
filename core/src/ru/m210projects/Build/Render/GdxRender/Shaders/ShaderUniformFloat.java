package ru.m210projects.Build.Render.GdxRender.Shaders;

import com.badlogic.gdx.graphics.glutils.ShaderProgram;

public class ShaderUniformFloat extends ShaderUniformBase<Float> {
	public ShaderUniformFloat(String name, UniversalShader shader) {
		super(name, shader);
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
