package ru.m210projects.Build.Render.GdxRender.Shaders;

import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.math.Matrix4;

public class ShaderUniformMatrix4 extends ShaderUniformBase<Matrix4> {
	public ShaderUniformMatrix4(String name, UniversalShader shader) {
		super(name, shader);
	}

	@Override
	protected int getType() {
		return GL20.GL_FLOAT_MAT4;
	}

	@Override
	protected Matrix4 getDefaultValue() {
		return new Matrix4();
	}

	@Override
	public void set(Matrix4 value) {
		this.value = value;
		if (isActive()) {
			shader.setUniformMatrix(location, value);
		}
	}
}
