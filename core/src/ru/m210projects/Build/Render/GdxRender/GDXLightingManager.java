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

import java.util.*;

public class GDXLightingManager {

    public GDXLightingManager() {
    }

	private final Map<Integer, GDXDynamicLight> lights = new HashMap<>();
	private final BVHTree<GDXDynamicLight> bvh = new BVHTree<>();

	private final List<GDXDynamicLight> dirtyLights = new ArrayList<>();

	private int nextId = 0;
	private boolean isBVHDirty = false;

	public GDXDynamicLight createLight() {
		int id = nextId++;
		GDXDynamicLight light = new GDXDynamicLight(id, this);
		lights.put(id, light);
		isBVHDirty = true;
		return light;
	}

	public void removeLight(int id) {
		GDXDynamicLight light = lights.remove(id);
		if (light != null) {
			dirtyLights.remove(light);
			isBVHDirty = true;
		}
	}

	public void removeLight(GDXDynamicLight light) {
		if (light != null && lights.containsKey(light.getId())) {
			lights.remove(light.getId());
			dirtyLights.remove(light);
			isBVHDirty = true;
		}
	}

	public GDXDynamicLight getLight(int id) {
		return lights.get(id);
	}

	public Collection<GDXDynamicLight> getAllLights() {
		return lights.values();
	}

	public Collection<GDXDynamicLight> getAffectedLights() {
		return lights.values();
	}

	public void markLightDirty(GDXDynamicLight light) {
		if (!dirtyLights.contains(light)) {
			dirtyLights.add(light);
			isBVHDirty = true;
		}
	}

	public void updateLightAABB(GDXDynamicLight light) {
		light.updateAABB();
		markLightDirty(light);
	}

	public GDXDynamicLight[] getIntersectedLights(AABB box) {
		checkAndRefit();
		var result = bvh.query(box);
		return result.toArray(new GDXDynamicLight[0]);
	}

	public GDXDynamicLight[] getIntersectedLights(com.badlogic.gdx.math.Vector3 point) {
		checkAndRefit();
		var result = bvh.query(point);
		return result.toArray(new GDXDynamicLight[0]);
	}

	public float[] getIntersectedLightsData(Integer maxLights, GDXDynamicLight[] lights)
	{
		var lightsCount = Math.min(lights.length, maxLights);

		float[] lightsData = new float[lightsCount * 8];

		for (int i = 0; i < lightsCount; ++i) {
			var encodedPosIntensity = lights[i].getEncodedPosIntensity();
			var encodedLightData = lights[i].getEncodedLightData();

			int offset = i * 8;

			lightsData[offset]     = encodedPosIntensity[0];
			lightsData[offset + 1] = encodedPosIntensity[1];
			lightsData[offset + 2] = encodedPosIntensity[2];
			lightsData[offset + 3] = encodedPosIntensity[3];
			lightsData[offset + 4] = encodedLightData[0];
			lightsData[offset + 5] = encodedLightData[1];
			lightsData[offset + 6] = encodedLightData[2];
			lightsData[offset + 7] = encodedLightData[3];
		}

		return lightsData;
	}

	public float[] getIntersectedLightsData(Integer maxLights, AABB box) {
		var lights = getIntersectedLights(box);
		return getIntersectedLightsData(maxLights, lights);
	}

	public float[] getIntersectedLightsData(Integer maxLights, float[] aabb) {
		if (aabb.length < 6)
			return new float[] {}; // invalid data

		Vector3 min = new Vector3(aabb[0], aabb[1], aabb[2]);
		Vector3 max = new Vector3(aabb[3], aabb[4], aabb[5]);
		Vector3 center = min.add(max).scl(0.5f);
		Vector3 halfExtents = max.sub(center);

		AABB box = new AABB(center, halfExtents);
		var lights = getIntersectedLights(box);
		return getIntersectedLightsData(maxLights, lights);
	}

	public float[] getIntersectedLightsData(Integer maxLights, com.badlogic.gdx.math.Vector3 point) {
		var lights = getIntersectedLights(point);
		return getIntersectedLightsData(maxLights, lights);
	}

	public void rebuildBVH() {
		bvh.build(new ArrayList<>(lights.values()), GDXDynamicLight::getAABB);
		dirtyLights.clear();
		isBVHDirty = false;
	}

	private void checkAndRefit() {
		if (isBVHDirty) {
			bvh.refit();
			dirtyLights.clear();
			isBVHDirty = false;
		}
	}
}
