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

import ru.m210projects.Build.Render.GDXDynamicLightBVHTree;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

public class GDXLightingManager {

    public GDXLightingManager() {
    }

	private final Map<Integer, GDXDynamicLight> lights = new HashMap<>();
	private final GDXDynamicLightBVHTree bvh = new GDXDynamicLightBVHTree();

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

	public void clear() {
		Set<Integer> set = new HashSet<>(lights.keySet());
		for (int id : set) {
			removeLight(id);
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

	public void fillIntersectedLightsData(int maxLights, float[] aabb, float[] outData, AtomicInteger outLightsCount) {
		checkAndRefit();
		outLightsCount.set(0);
		bvh.setLightsDataAndCount(maxLights, outData, outLightsCount);
		bvh.traverse(aabb);
	}

	public void rebuildBVH() {
		bvh.build(new ArrayList<>(lights.values()));
		dirtyLights.clear();
		isBVHDirty = false;
	}

	public void printBVH() {
		bvh.printTree();
	}

	private void checkAndRefit() {
		if (isBVHDirty) {
			bvh.refit();
			dirtyLights.clear();
			isBVHDirty = false;
		}
	}
}
