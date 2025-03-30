package ru.m210projects.Build.Render.GdxRender.Shaders;

import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.math.Matrix3;

public class ShaderUniformMatrix3 extends ShaderUniformBase<Matrix3> {
	public ShaderUniformMatrix3(String name, UniversalShader shader) {
		super(name, shader);
	}

	@Override
	protected int getType() {
		return GL20.GL_FLOAT_MAT3;
	}

	@Override
	protected Matrix3 getDefaultValue() {
		return new Matrix3();
	}

	@Override
	public void set(Matrix3 value) {
		this.value = value;
		if (isActive()) {
			shader.setUniformMatrix(location, value);
		}
	}
}
