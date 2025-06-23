package ru.m210projects.Build.Render.GdxRender.Shaders;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;

public class ShaderUniformSampler2D extends ShaderUniformBase<Integer> {
	public ShaderUniformSampler2D(String name, UniversalShader shader) {
		super(name, shader);

		if (isActive()) {
			shader.addSampler(this);
		}
	}

	private int textureChannel;

	public void setTextureChannel(int channel) {
		textureChannel = channel;
	}

	public int getTextureChannel() {
		return textureChannel;
	}

	@Override
	protected int getType() {
		return GL20.GL_SAMPLER_2D;
	}

	@Override
	protected Integer getDefaultValue() {
		return value == null ? 0 : value;
	}

	@Override
	public void set(Integer value) {
		this.value = value;
		if (isActive()) {
			shader.setUniformi(location, textureChannel);
			Gdx.gl20.glActiveTexture(GL20.GL_TEXTURE0 + textureChannel);
			Gdx.gl20.glBindTexture(GL20.GL_TEXTURE_2D, value);
		}
	}
}
