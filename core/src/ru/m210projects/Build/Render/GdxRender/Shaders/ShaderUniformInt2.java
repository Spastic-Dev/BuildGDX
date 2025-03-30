package ru.m210projects.Build.Render.GdxRender.Shaders;

import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;

public class ShaderUniformInt2 extends ShaderUniformBase<int[]> {
	public ShaderUniformInt2(String name, UniversalShader shader) {
		super(name, shader);
	}

	@Override
	protected int getType() {
		return GL20.GL_INT_VEC2;
	}

	@Override
	protected int[] getDefaultValue() {
		return new int[]{0, 0};
	}

	@Override
	public void set(int[] values) {
		set(values[0], values[1]);
	}

	public void set(int x, int y) {
		this.value = new int[]{x, y};
		if (isActive()) {
			shader.setUniformf(location, x, y);
		}
	}
}
