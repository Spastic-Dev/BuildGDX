package ru.m210projects.Build.Render.GdxRender.Shaders;

import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;

public class ShaderUniformInt extends ShaderUniformBase<Integer> {
	public ShaderUniformInt(String name, UniversalShader shader) {
		super(name, shader);
	}

	@Override
	protected int getType() {
		return GL20.GL_INT;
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
