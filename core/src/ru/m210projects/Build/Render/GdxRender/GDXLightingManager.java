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
import ru.m210projects.Build.Render.GDXDynamicLightBVHTree;
import ru.m210projects.Build.Render.GDXFloorsRORBVHTree;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

public class GDXLightingManager {

    public GDXLightingManager() {}

	private final Map<Integer, GDXDynamicLight> lights = new HashMap<>();
	private final GDXDynamicLightBVHTree bvh = new GDXDynamicLightBVHTree();

	private final List<GDXDynamicLight> dirtyLights = new ArrayList<>();

	private final GDXFloorsRORBVHTree ror = new GDXFloorsRORBVHTree();

	private int nextId = 0;

	public GDXDynamicLight createLight() {
		int id = nextId++;
		GDXDynamicLight light = new GDXDynamicLight(id, this);
		lights.put(id, light);
		return light;
	}

	public void removeLight(int id) {
		GDXDynamicLight light = lights.remove(id);
		if (light != null) {
			dirtyLights.remove(light);
		}
	}

	public void clear() {
		Set<Integer> set = new HashSet<>(lights.keySet());
		for (int id : set) {
			removeLight(id);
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
		}
	}

	public void fillIntersectedLightsData(int maxLights, AABB aabb, float[] outData, AtomicInteger outLightsCount) {
		outLightsCount.set(0);
		bvh.setLightsDataAndCount(maxLights, outData, outLightsCount);
		bvh.traverse(aabb);
	}

	public void rebuildBVH() {
		bvh.build(new ArrayList<>(lights.values()));
		dirtyLights.clear();
	}

	public void printBVH() {
		bvh.printTree();
	}

	public void setCurrentRORIsUpper(Boolean isUpper) {
		ror.setCurrentRORIsUpper(isUpper);
	}

	public void clearRORFloors() {
		ror.clearRORFloors();
	}

	public void addRORFloor(AABB aabb, Vector3 lowerOffset, Vector3 upperOffset, float height) {
		ror.addRORFloor(aabb, lowerOffset, upperOffset, height);
	}

	public void updateRORCorrection(ArrayList<GDXDynamicLight> lights, Boolean isUpper) {
		ror.updateRORCorrection(lights, isUpper);
	}
}
