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
import ru.m210projects.Build.Render.GDXSimpleBVHTree;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

public class GDXLightingManager {

    public GDXLightingManager() {}

	private final Map<Integer, GDXDynamicLight> lights = new HashMap<>();
	private final GDXDynamicLightBVHTree bvh = new GDXDynamicLightBVHTree();
	private final ArrayList<GDXDynamicLight> visibleLights = new ArrayList<GDXDynamicLight>();

	private final GDXSimpleBVHTree ror = new GDXSimpleBVHTree();
	private final GDXSimpleBVHTree sectors = new GDXSimpleBVHTree();
	private float rorSurfaceHeight = 0.0f;

	private final AABB tempAABB =  new AABB();
	private final Vector3 invROROffset = new Vector3();

	private int nextId = 0;

	public GDXDynamicLight createLight() {
		int id = nextId++;
		GDXDynamicLight light = new GDXDynamicLight(id);
		lights.put(id, light);
		return light;
	}

	public void removeLight(int id) {
		GDXDynamicLight light = lights.remove(id);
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

	public void fillIntersectedLightsData(int maxLights, AABB aabb, float[] outData, AtomicInteger outLightsCount) {
		outLightsCount.set(0);
		bvh.setLightsDataAndCount(maxLights, outData, outLightsCount);
		bvh.traverse(aabb);
	}

	public void rebuildLightsTree() {
		sectors.buildTree();
		visibleLights.clear();
		for (GDXDynamicLight light : lights.values()) {
			if (sectors.isTouched(light.getAABB())) {
				visibleLights.add(light);
			}
		}

		bvh.build(visibleLights);
	}

	public void printBVH() {
		bvh.printTree();
	}

	public void addRORFloor(AABB aabb) {
		tempAABB.set(aabb);
		tempAABB.add(invROROffset);
		ror.add(tempAABB);
		rorSurfaceHeight = tempAABB.getMin().z;
	}

	public void addVisibleSector(AABB floor, AABB ceiling) {
		tempAABB.set(floor);
		tempAABB.merge(ceiling);
		sectors.add(tempAABB);
	}

	public void beginRORCorrection(Vector3 offset) {
		invROROffset.set(offset).scl(-1.0f);
		ror.clear();
		sectors.clear();
	}

	public void applyRORCorrection(Boolean isUpper, Vector3 offset) {
		ror.buildTree();
		sectors.buildTree();

		for (GDXDynamicLight light : lights.values()) {
			light.setOffset(0.0f, 0.0f, 0.0f);
			if (isUpper == light.getPosition().z > rorSurfaceHeight) {
				if (ror.isTouched(light.getAABB())) {
					if (!sectors.isPointInside(light.getPosition())) {
						light.setOffset(offset);
					}
				}
			}
		}
	}
}
