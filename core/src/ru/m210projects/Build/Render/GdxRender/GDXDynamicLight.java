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
import ru.m210projects.Build.Render.BVHTree;

public class GDXDynamicLight {

	private final GDXLightingManager parent;

	public GDXDynamicLight(Integer id, GDXLightingManager parent) {
		this.parent = parent;
		this.id = id;
		this.aabb = new AABB(position.cpy(), radius);
	}

	private final Integer id;
	BVHTree.BVHNode<GDXDynamicLight> bvhNode; // TODO: use for removing light

	private boolean isDirty = true;
	private boolean isUpdated = true;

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

	private float visibleIntensity = 1.0f;
	private final float[] encodedPosIntensity = new float[]{0, 0, 0, 0};
	private final float[] encodedLightData = new float[]{0, 0, 0, 0};

	public boolean isLightUpdated() {
		return isUpdated || isDirty;
	}

	public Integer getId() {
		return id;
	}

	public void update() {
		isUpdated = false;
		isDirty = false;
	}

	public Vector3 getPosition() {
		return this.position;
	}

	public void setPosition(Vector3 position) {
		this.position.set(position);
		markDirty();
	}

	public void setPosition(float x, float y, float z) {
		this.position.set(x, y, z);
		markDirty();
	}

	public void setOffset(Vector3 offset) {
		this.offset.set(offset);
		markDirty();
	}

	public void setOffset(float x, float y, float z) {
		this.offset.set(x, y, z);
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
		markDirty();
	}

	public float getVisibleIntensity() {
		if (isDirty)
			updateEncodedData();

		return visibleIntensity;
	}

	public AABB getAABB() {
		if (isDirty)
			updateEncodedData();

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
			isUpdated = true;
			parent.markLightDirty(this);
		}
	}

	public void updateEncodedData() {
		if (!isDirty)
			return;

		final float maxValue0to1 = 0.98f;
		final float angleMax = 180.0f;
		final float radiusMult = 100.0f;
		final float intensityMult = 0.01f;

		visibleIntensity = getLuminance(color.x, color.y, color.z) * intensity;

		float encodedRadiusIntensity = (float) Math.floor(radius * radiusMult) + Math.min(intensity * intensityMult, maxValue0to1);

		Vector3 color0to1 = color;
		color0to1.clamp(0.0f, maxValue0to1);

		encodedPosIntensity[0] = position.x + offset.x;
		encodedPosIntensity[1] = position.y + offset.y;
		encodedPosIntensity[2] = position.z + offset.z;
		encodedPosIntensity[3] = encodedRadiusIntensity;

		encodedLightData[0] = (float) Math.floor(color0to1.x * 255.0f) + color0to1.y;
		encodedLightData[1] = (float) Math.floor(color0to1.z * 255.0f);

		if (spotAngleMax > 0.0) {
			Vector3 direction0to1 = direction;
			direction0to1.nor().scl(maxValue0to1).scl(0.5f).add(0.5f);

			float spotAngleMin0to1 = (Math.min(spotAngleMin, angleMax) / angleMax) * maxValue0to1;
			float spotAngleMax0to1 = (Math.min(spotAngleMax, angleMax) / angleMax) * maxValue0to1;

			encodedLightData[1] += direction0to1.x;
			encodedLightData[2] = (float) Math.floor(direction0to1.y * 255.0f) + direction0to1.z;
			encodedLightData[3] = (float) Math.floor(spotAngleMin0to1 * 255.0f) + spotAngleMax0to1;
		} else {
			encodedLightData[2] = 0.0f;
			encodedLightData[3] = 0.0f;
		}

		updateAABB();

		isDirty = false;
		isUpdated = true;
	}

	public void updateAABB() {
		temp.set(position).add(offset);
		aabb.set(temp, radius * 512.0f, radius * 512.0f, radius * 8192.0f); // Engine coords scale
	}

	private static float getLuminance(float r, float g, float b) {
		return 0.2126f * r + 0.7152f * g + 0.0722f * b; // стандартные веса яркости
	}
}
