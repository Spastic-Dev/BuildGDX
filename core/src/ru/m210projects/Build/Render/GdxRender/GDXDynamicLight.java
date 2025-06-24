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

import ru.m210projects.Build.Render.GdxRender.GDXLightingManager;
import com.badlogic.gdx.math.Vector3;

public class GDXDynamicLight {

	private final GDXLightingManager parent;

	public GDXDynamicLight(GDXLightingManager parent) {
		this.parent = parent;
	}

	private boolean isDirty = true;
	private boolean isUpdated = true;

	private Vector3 position = new Vector3();
	private Vector3 color = new Vector3();
	private Vector3 direction = new Vector3();
	private float intensity = 1.0f;
	private float spotAngleMin = 180;
	private float spotAngleMax = 360.0f;

	private float visibleIntensity = 1.0f;
	private float[] encodedPosIntensity = new float[] {0.0f, 0.0f, 0.0f, 0.0f};
	private float[] encodedLightData = new float[] {0.0f, 0.0f, 0.0f, 0.0f};

	public boolean isLightUpdated()
	{
		return isUpdated || isDirty;
	}

	public void update()
	{
		isUpdated = false;
	}

	public void setPosition(Vector3 position) {
		this.position.set(position);
		isDirty = true;
	}

	public void setColor(Vector3 color) {
		this.color.set(color);
		isDirty = true;
	}

	public void setDirection(Vector3 direction) {
		this.direction.set(direction);
		isDirty = true;
	}

	public void setIntensity(float intensity) {
		this.intensity = intensity;
		isDirty = true;
	}

	public void setSpotAngleMin(float spotAngleMin) {
		this.spotAngleMin = spotAngleMin;
		isDirty = true;
	}

	public void setSpotAngleMax(float spotAngleMax) {
		this.spotAngleMax = spotAngleMax;
		isDirty = true;
	}

	public float getVisibleIntensity() {
		if (isDirty)
			updateEncodedData();

		return visibleIntensity;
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

	public void updateEncodedData() {
		if (!isDirty)
			return;

		final float maxValue0to1 = 0.98f;
		final float angleMax = 180.0f;

		visibleIntensity = getLuminance(color.x, color.y, color.z) * intensity;

		encodedPosIntensity = new float[] {position.x, position.y, position.z, intensity};

		// pack two values in every float component
		Vector3 color0to1 = color.clamp(0.0f, maxValue0to1);
		Vector3 direction0to1 = direction.nor().scl(maxValue0to1).add(0.5f);
		float spotAngleMin0to1 = (spotAngleMin / angleMax) * maxValue0to1;
		float spotAngleMax0to1 = (spotAngleMax / angleMax) * maxValue0to1;
		float a = (float)Math.floor((double)(color.x * 255.0f)) + color.y;
		float b = (float)Math.floor((double)(color.z * 255.0f)) + direction0to1.x;
		float c = (float)Math.floor((double)(direction0to1.y * 255.0f)) + direction0to1.z;
		float d = (float)Math.floor((double)(spotAngleMin0to1 * 255.0f)) + spotAngleMax0to1;
		encodedLightData = new float[] {a, b , c, d};

		isDirty = false;
		isUpdated = true;
	}

	private static float getLuminance(float r, float g, float b) {
		return 0.2126f * r + 0.7152f * g + 0.0722f * b; // default values of RGB color intensity
	}

}
