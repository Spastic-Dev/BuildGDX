package ru.m210projects.Build.Render.GdxRender.Shaders;

import com.badlogic.gdx.graphics.glutils.ShaderProgram;

public class ShaderUniformInt extends ShaderUniformBase<Integer> {
	public ShaderUniformInt(String name, UniversalShader shader) {
		super(name, shader);
	}

	@Override
	protected Integer getDefaultValue() {
		return 0;
	}

	@Override
	public void set(Integer value) {
		this.value = value;
		if (isActive()) {
			shader.setUniformi(location, value);
		}
	}
}
