package ru.m210projects.Build.Render;

import com.badlogic.gdx.math.Vector3;
import ru.m210projects.Build.Types.collections.Pool;

public class AABB implements Pool.Poolable {
    private final Vector3 center = new Vector3();
    private final Vector3 halfExtents = new Vector3();
    private final Vector3 min = new Vector3();
    private final Vector3 max = new Vector3();

    public AABB() {}

    public AABB(float[] aabb) {
        set(aabb);
    }

    public AABB(Vector3 center, Vector3 halfExtents) {
        set(center, halfExtents);
    }

    public AABB(AABB other) {
        set(other);
    }

    public void set(Vector3 center, Vector3 halfExtents) {
        this.center.set(center);
        this.halfExtents.set(halfExtents);
        updateMinMax();
    }

    public void set(AABB other) {
        this.center.set(other.center);
        this.halfExtents.set(other.halfExtents);
        updateMinMax();
    }

    public void set(float[] aabb) {
        if (aabb.length < 6)
            return;

        min.set(aabb[0], aabb[1], aabb[2]);
        max.set(aabb[3], aabb[4], aabb[5]);
        center.set(min).add(max).scl(0.5f);
        halfExtents.set(max).sub(center);
    }

    @Override
    public void reset() {
        min.set(0, 0, 0);
        max.set(0, 0, 0);
    }

    private void updateMinMax() {
        min.set(center).sub(halfExtents);
        max.set(center).add(halfExtents);
    }

    public Vector3 getCenter() {
        return center;
    }

    public Vector3 getHalfExtents() {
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

    // Метод объединения: расширяет текущий AABB, чтобы включить другой
    public void merge(AABB other) {
        min.set(Math.min(min.x, other.min.x), Math.min(min.y, other.min.y), Math.min(min.z, other.min.z));
        max.set(Math.max(max.x, other.max.x), Math.max(max.y, other.max.y), Math.max(max.z, other.max.z));
        center.set(min).lerp(max, 0.5f);
        halfExtents.set(max).sub(center);
    }
}
