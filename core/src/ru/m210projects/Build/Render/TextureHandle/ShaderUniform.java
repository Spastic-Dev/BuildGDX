// This file is part of Gdx.
// Copyright (C) 2017-2021  Alexander Makarov-[M210] (m210-2007@mail.ru)
//
// Gdx is free software: you can redistribute it and/or modify
// it under the terms of the GNU General Public License as published by
// the Free Software Foundation, either version 3 of the License, or
// (at your option) any later version.
//
// Gdx is distributed in the hope that it will be useful,
// but WITHOUT ANY WARRANTY; without even the implied warranty of
// MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
// GNU General Public License for more details.
//
// You should have received a copy of the GNU General Public License
// along with Gdx.  If not, see <http://www.gnu.org/licenses/>.

package ru.m210projects.Build.Render.TextureHandle;

import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.math.Matrix3;
import com.badlogic.gdx.math.Matrix4;

public class ShaderUniform {

	private int location = -1;
	private final String name;
	private final ShaderProgram shader;

	private Integer integerValue;
    private Float floatValue;
	private Boolean booleanValue;

	public enum Type {
		Int1,
		Int2,
		Float1,
		Float2,
		Float3,
		Float4,
		Bool,
		Matrix3,
		Matrix4,
	}

	public Type type;

	public ShaderUniform(String name, Type type, ShaderProgram shader) throws Exception {
		this.name = name;
		this.type = type;
		this.shader = shader;
		this.location = shader.getUniformLocation(name);

		// fill by default values because shader can be broken without it
		switch (this.type) {
			case Int1:
				set(0);
				break;
			case Int2:
				set(0, 0);
				break;
			case Float1:
				set(0.0f);
				break;
			case Float2:
				set(0.0f, 0.0f);
				break;
			case Float3:
				set(0.0f,0.0f,0.0f);
				break;
			case Float4:
				set(0.0f,0.0f,0.0f,0.0f);
				break;
			case Bool:
				set(false);
				break;
			case Matrix3:
				Matrix3 matrix3 = new Matrix3();
				set(matrix3);
				break;
			case Matrix4:
				Matrix4 matrix4 = new Matrix4();
				set(matrix4);
				break;
			default:
				break;
		}
	}

	public Boolean isActive() {
		return location != -1;
	}

	public void set(Integer value) {
		if (type != Type.Int1)
			throw new IllegalArgumentException("Wrong uniform using: " + name);

		this.integerValue = value;

		if (isActive())
			shader.setUniformi(location, value);
	}

	public void set(Integer ix, Integer iy) {
		if (type != Type.Int2)
			throw new IllegalArgumentException("Wrong uniform using: " + name);

		if (isActive())
			shader.setUniformi(location, ix, iy);
	}

	public void set(Float value) {
		if (type != Type.Float1)
			throw new IllegalArgumentException("Wrong uniform using: " + name);

		this.floatValue = value;

		if (isActive())
			shader.setUniformf(location, value);
	}

	public void set(Float x, Float y) {
		if (type != Type.Float2)
			throw new IllegalArgumentException("Wrong uniform using: " + name);

		if (isActive())
			shader.setUniformf(location, x, y);
	}

	public void set(Float x, Float y, Float z) {
		if (type != Type.Float3)
			throw new IllegalArgumentException("Wrong uniform using: " + name);

		if (isActive())
			shader.setUniformf(location, x, y, z);
	}

	public void set(Float x, Float y, Float z, Float w) {
		if (type != Type.Float4)
			throw new IllegalArgumentException("Wrong uniform using: " + name);

		if (isActive())
			shader.setUniformf(location, x, y, z, w);
	}

	public void set(Boolean value) {
		if (type != Type.Bool)
			throw new IllegalArgumentException("Wrong uniform using: " + name);

		this.booleanValue = value;

		if (isActive())
			shader.setUniformi(location, value ? 1 : 0);
	}

	public void set(Matrix3 matrix3) {
		if (type != Type.Matrix3)
			throw new IllegalArgumentException("Wrong uniform using: " + name);

		if (isActive())
			shader.setUniformMatrix(location, matrix3);
	}

	public void set(Matrix4 matrix4) {
		if (type != Type.Matrix4)
			throw new IllegalArgumentException("Wrong uniform using: " + name);

		if (isActive())
			shader.setUniformMatrix(location, matrix4);
	}

	public Integer getInteger() {
		if (type != Type.Int1)
			throw new IllegalArgumentException("Wrong uniform using: " + name);

		return integerValue;
	}

	public Float getFloat() {
		if (type != Type.Float1)
			throw new IllegalArgumentException("Wrong uniform using: " + name);

		return floatValue;
	}

	public Boolean getBoolean() {
		if (type != Type.Bool)
			throw new IllegalArgumentException("Wrong uniform using: " + name);

		return booleanValue;
	}
}
