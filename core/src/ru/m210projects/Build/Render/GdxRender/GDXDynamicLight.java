// This file is part of BuildGDX.
// Copyright (C) 2023-2024 Alexander Makarov-[M210] (m210-2007@mail.ru)
//
// BuildGDX is free software: you can redistribute it and/or modify
// it under the terms of the GNU General Public License as published by
// the Free Software Foundation, either version 3 of the License, or
// (at your option) any later version.
//
// BuildGDX is distributed in the hope that it will be useful,
// but WITHOUT ANY WARRANTY; without even the implied warranty of
// MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
// GNU General Public License for more details.
//
// You should have received a copy of the GNU General Public License
// along with BuildGDX.  If not, see <http://www.gnu.org/licenses/>.

package ru.m210projects.Build.Render.GdxRender;

import com.badlogic.gdx.math.Vector3;
import ru.m210projects.Build.Render.AABB;

public class GDXDynamicLight {

	public GDXDynamicLight(Integer id, GDXLightingManager parent) {
		this.id = id;
		this.aabb = new AABB(position.cpy(), radius);
	}

	private final Integer id;

	private boolean isDirty = true;

	private final Vector3 position = new Vector3();
	private final Vector3 offset = new Vector3();
	private final Vector3 color = new Vector3(1f, 1f, 1f);
	private final Vector3 direction = new Vector3(0f, -1f, 0f);
	private float intensity = 1.0f;
	private float spotAngleMin = 180f;
	private float spotAngleMax = 360f;

	private final Vector3 temp = new Vector3();

	private float radius = 1.0f;
	private final AABB aabb;

	private final float[] encodedPosIntensity = new float[]{0, 0, 0, 0};
	private final float[] encodedLightData = new float[]{0, 0, 0, 0};

	public Integer getId() {
		return id;
	}

	public void update() {
		isDirty = false;
	}

	public Vector3 getPosition() {
		return this.position;
	}

	public void setPosition(Vector3 position) {
		this.position.set(position);
		updateAABB();
		markDirty();
	}

	public void setPosition(float x, float y, float z) {
		this.position.set(x, y, z);
		updateAABB();
		markDirty();
	}

	public void setOffset(Vector3 offset) {
		this.offset.set(offset);
		updateAABB();
		markDirty();
	}

	public void setOffset(float x, float y, float z) {
		this.offset.set(x, y, z);
		updateAABB();
		markDirty();
	}

	public void setColor(Vector3 color) {
		this.color.set(color);
		markDirty();
	}

	public void setColor(float x, float y, float z) {
		this.color.set(x, y, z);
		markDirty();
	}

	public void setDirection(Vector3 direction) {
		this.direction.set(direction);
		markDirty();
	}

	public void setDirection(float x, float y, float z) {
		this.direction.set(x, y, z);
		markDirty();
	}

	public void setIntensity(float intensity) {
		this.intensity = intensity;
		markDirty();
	}

	public void setSpotAngleMin(float spotAngleMin) {
		this.spotAngleMin = spotAngleMin;
		markDirty();
	}

	public void setSpotAngleMax(float spotAngleMax) {
		this.spotAngleMax = spotAngleMax;
		markDirty();
	}

	public void setRadius(float radius) {
		this.radius = radius;
		updateAABB();
		markDirty();
	}

	public AABB getAABB() {
		return aabb;
	}

	public float[] getEncodedPosIntensity() {
		if (isDirty)
			updateEncodedData();

		return encodedPosIntensity;
	}

	public float[] getEncodedLightData() {
		if (isDirty)
			updateEncodedData();

		return encodedLightData;
	}

	private void markDirty() {
		if (!isDirty) {
			isDirty = true;
		}
	}

	public void updateEncodedData() {
		if (!isDirty)
			return;

		final float maxValue0to1 = 0.98f;
		final float angleMax = 180.0f;
		final float radiusMult = 100.0f;
		final float intensityMult = 0.01f;

		float encodedRadiusIntensity = (float) Math.floor(radius * radiusMult) + Math.min(intensity * intensityMult, maxValue0to1);

		// position + offset
		temp.set(position).add(offset);
		encodedPosIntensity[0] = temp.x;
		encodedPosIntensity[1] = temp.y;
		encodedPosIntensity[2] = temp.z;
		encodedPosIntensity[3] = encodedRadiusIntensity;

		// color to 0...1
		temp.set(color).clamp(0.0f, maxValue0to1);
		encodedLightData[0] = (float) Math.floor(temp.x * 255.0f) + temp.y;
		encodedLightData[1] = (float) Math.floor(temp.z * 255.0f);

		if (spotAngleMax > 0.0) {
			// direction -1...1 to 0...1
			temp.set(direction).nor().scl(maxValue0to1).scl(0.5f).add(0.5f);

			float spotAngleMin0to1 = (Math.min(spotAngleMin, angleMax) / angleMax) * maxValue0to1;
			float spotAngleMax0to1 = (Math.min(spotAngleMax, angleMax) / angleMax) * maxValue0to1;

			encodedLightData[1] += temp.x;
			encodedLightData[2] = (float) Math.floor(temp.y * 255.0f) + temp.z;
			encodedLightData[3] = (float) Math.floor(spotAngleMin0to1 * 255.0f) + spotAngleMax0to1;
		} else {
			encodedLightData[2] = 0.0f;
			encodedLightData[3] = 0.0f;
		}

		isDirty = false;
	}

	public void updateAABB() {
		temp.set(position).add(offset);
		aabb.set(temp, radius * 512.0f, radius * 512.0f, radius * 8192.0f); // Engine coords scale
	}
}
