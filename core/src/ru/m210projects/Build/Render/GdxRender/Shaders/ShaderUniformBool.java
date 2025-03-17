package ru.m210projects.Build.Render.GdxRender.Shaders;

import com.badlogic.gdx.graphics.glutils.ShaderProgram;

public class ShaderUniformBool extends ShaderUniformBase<Boolean> {
	public ShaderUniformBool(String name, UniversalShader shader) {
		super(name, shader);
	}

	@Override
	protected Boolean getDefaultValue() {
		return false;
	}

	@Override
	public void set(Boolean value) {
		this.value = value;
		if (isActive()) {
			shader.setUniformi(location, value ? 1 : 0);
		}
	}
}
