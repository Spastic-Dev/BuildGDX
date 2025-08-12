package ru.m210projects.Build.Render;

import com.badlogic.gdx.math.Vector3;
import ru.m210projects.Build.Types.collections.Pool;

public class AABB implements Pool.Poolable {
    private final Vector3 center = new Vector3();
    private final Vector3 halfExtents = new Vector3();
    private final Vector3 min = new Vector3();
    private final Vector3 max = new Vector3();

    private boolean centerAndHalfExtentsDirty = false;

    public AABB() {}

    public AABB(float[] aabb) {
        set(aabb);
    }

    public AABB(Vector3 center, float radius) {
        set(center, radius);
    }

    public AABB(Vector3 center, Vector3 halfExtents) {
        set(center, halfExtents);
    }

    public AABB(AABB other) {
        set(other);
    }

    public void set(Vector3 center, float radius) {
        this.center.set(center);
        this.halfExtents.set(radius, radius, radius);
        updateMinMax();
        centerAndHalfExtentsDirty = false;
    }

    public void set(Vector3 center, float sizeX, float sizeY, float sizeZ) {
        this.center.set(center);
        this.halfExtents.set(sizeX, sizeY, sizeZ);
        updateMinMax();
        centerAndHalfExtentsDirty = false;
    }

    public void set(Vector3 center, Vector3 halfExtents) {
        this.center.set(center);
        this.halfExtents.set(halfExtents);
        updateMinMax();
        centerAndHalfExtentsDirty = false;
    }

    public void set(AABB other) {
        this.center.set(other.center);
        this.halfExtents.set(other.halfExtents);
        updateMinMax();
        centerAndHalfExtentsDirty = false;
    }

    public void set(float[] aabb) {
        if (aabb.length < 6) return;

        min.set(aabb[0], aabb[1], aabb[2]);
        max.set(aabb[3], aabb[4], aabb[5]);
        centerAndHalfExtentsDirty = true;
    }

    @Override
    public void reset() {
        min.set(0, 0, 0);
        max.set(0, 0, 0);
        center.set(0, 0, 0);
        halfExtents.set(0, 0, 0);
        centerAndHalfExtentsDirty = false;
    }

    private void updateMinMax() {
        min.set(center).sub(halfExtents);
        max.set(center).add(halfExtents);
    }

    private void updateCenterAndHalfExtents() {
        if (centerAndHalfExtentsDirty) {
            center.set(min).add(max).scl(0.5f);
            halfExtents.set(max).sub(center);
            centerAndHalfExtentsDirty = false;
        }
    }

    public Vector3 getCenter() {
        updateCenterAndHalfExtents();
        return center;
    }

    public Vector3 getHalfExtents() {
        updateCenterAndHalfExtents();
        return halfExtents;
    }

    public Vector3 getMin() {
        return min;
    }

    public Vector3 getMax() {
        return max;
    }

    public boolean intersects(AABB other) {
        if (max.x < other.min.x || min.x > other.max.x) return false;
        if (max.y < other.min.y || min.y > other.max.y) return false;
        if (max.z < other.min.z || min.z > other.max.z) return false;
        return true;
    }

    public boolean intersects(float[] rawAABB) {
        if (max.x < rawAABB[0] || min.x > rawAABB[3]) return false;
        if (max.y < rawAABB[1] || min.y > rawAABB[4]) return false;
        if (max.z < rawAABB[2] || min.z > rawAABB[5]) return false;
        return true;
    }

    public boolean contains(Vector3 point) {
        return point.x >= min.x && point.x <= max.x
            && point.y >= min.y && point.y <= max.y
            && point.z >= min.z && point.z <= max.z;
    }

    public void merge(AABB other) {
        min.set(Math.min(min.x, other.min.x), Math.min(min.y, other.min.y), Math.min(min.z, other.min.z));
        max.set(Math.max(max.x, other.max.x), Math.max(max.y, other.max.y), Math.max(max.z, other.max.z));
        centerAndHalfExtentsDirty = true;
    }
}
