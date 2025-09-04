package ru.m210projects.Build.Render;

import com.badlogic.gdx.math.Vector3;
import ru.m210projects.Build.Types.collections.Pool;

public class AABB implements Pool.Poolable {
    private final Vector3 center = new Vector3();
    private final Vector3 halfExtents = new Vector3();
    private final Vector3 min = new Vector3();
    private final Vector3 max = new Vector3();

    private boolean centerAndHalfExtentsDirty = false;
    private boolean isInited = false;

    public AABB() {}

    public AABB(Vector3 center, float radius) {
        set(center, radius);
    }

    public AABB(Vector3 center, Vector3 halfExtents) {
        set(center, halfExtents);
    }

    public AABB(AABB other) {
        set(other);
    }

    public void setMinMax(float minX, float minY, float minZ,
                          float maxX, float maxY, float maxZ) {
        this.min.set(minX, minY, minZ);
        this.max.set(maxX, maxY, maxZ);
        centerAndHalfExtentsDirty = true;
        isInited = true;
    }

    public void setMinMax(Vector3 min, Vector3 max) {
        this.min.set(min);
        this.max.set(max);
        centerAndHalfExtentsDirty = true;
        isInited = true;
    }

    public void set(float x, float y, float z, float radius) {
        this.center.set(x, y, z);
        this.halfExtents.set(radius, radius, radius);
        updateMinMax();
        centerAndHalfExtentsDirty = false;
        isInited = true;
    }

    public void set(Vector3 center, float radius) {
        this.center.set(center);
        this.halfExtents.set(radius, radius, radius);
        updateMinMax();
        centerAndHalfExtentsDirty = false;
        isInited = true;
    }

    public void set(Vector3 center, float sizeX, float sizeY, float sizeZ) {
        this.center.set(center);
        this.halfExtents.set(sizeX, sizeY, sizeZ);
        updateMinMax();
        centerAndHalfExtentsDirty = false;
        isInited = true;
    }

    public void set(Vector3 center, Vector3 halfExtents) {
        this.center.set(center);
        this.halfExtents.set(halfExtents);
        updateMinMax();
        centerAndHalfExtentsDirty = false;
        isInited = true;
    }

    public void add(Vector3 vec) {
        updateCenterAndHalfExtents();
        this.min.add(vec);
        this.max.add(vec);
        this.center.add(vec);
        isInited = true;
    }

    public void set(AABB other) {
        other.updateCenterAndHalfExtents();
        this.min.set(other.min);
        this.max.set(other.max);
        this.center.set(other.center);
        this.halfExtents.set(other.halfExtents);
        isInited = true;
    }

    @Override
    public void reset() {
        min.set(0, 0, 0);
        max.set(0, 0, 0);
        center.set(0, 0, 0);
        halfExtents.set(0, 0, 0);
        centerAndHalfExtentsDirty = false;
        isInited = false;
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

    public boolean contains(Vector3 point) {
        return point.x >= min.x && point.x <= max.x
            && point.y >= min.y && point.y <= max.y
            && point.z >= min.z && point.z <= max.z;
    }

    public void merge(AABB other) {
        if (!isInited) {
            set(other);
        }

        min.set(Math.min(min.x, other.min.x), Math.min(min.y, other.min.y), Math.min(min.z, other.min.z));
        max.set(Math.max(max.x, other.max.x), Math.max(max.y, other.max.y), Math.max(max.z, other.max.z));
        centerAndHalfExtentsDirty = true;
    }

    public void merge(float x, float y, float z) {
        if (!isInited) {
            set(x, y, z, 0.0f);
        }

        min.set(Math.min(min.x, x), Math.min(min.y, y), Math.min(min.z, z));
        max.set(Math.max(max.x, x), Math.max(max.y, y), Math.max(max.z, z));

        centerAndHalfExtentsDirty = true;
    }

    public void clear() {
        min.set(0.0f, 0.0f, 0.0f);
        max.set(0.0f, 0.0f, 0.0f);
        center.set(0.0f, 0.0f, 0.0f);
        halfExtents.set(0.0f, 0.0f, 0.0f);
        isInited = false;
        centerAndHalfExtentsDirty = false;
    }
}
