package ru.m210projects.Build.Render.GdxRender.Shaders;

import com.badlogic.gdx.graphics.glutils.ShaderProgram;

public abstract class ShaderUniformBase<T> {
	protected int location;
	protected final String name;
	protected final ShaderProgram shader;
	protected T value;
	protected int type;

	public ShaderUniformBase(String name, UniversalShader shader) {
		this.name = name;
		this.shader = shader;
		this.location = shader.getUniformLocation(name);
		this.value = getDefaultValue();
		this.type = shader.getUniformType(name);

		if (isActive() && this.type != getType())
			throw new RuntimeException("Uniform " + name + " have different type in shader");

		shader.addUniform(this);

		reset();
	}

	public boolean isActive() {
		return location != -1;
	}

	protected abstract T getDefaultValue();

	protected void uploadValue() {
		set(value);
	}

	protected abstract void set(T value);

	public T get() {
		return value;
	}

	public void reset() {
		set(getDefaultValue());
	}

	public int getLocation() {
		return location;
	}

	protected abstract int getType();
}
