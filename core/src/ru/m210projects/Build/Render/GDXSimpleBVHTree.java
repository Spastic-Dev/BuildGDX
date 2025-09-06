package ru.m210projects.Build.Render;

import com.badlogic.gdx.math.Vector3;
import ru.m210projects.Build.Types.collections.Pool;

import java.util.ArrayList;
import java.util.List;

public class GDXSimpleBVHTree extends BVHTree<AABB> {
    private final List<AABB> aabbs = new ArrayList<>();
    protected final Pool<AABB> aabbListPool = new Pool<>(AABB::new, 512);
    private Boolean inside = false;
    private AABB temp = new AABB();

    public void buildTree() {
        build(aabbs);
    }

    public Boolean isPointInside(Vector3 center) {
        temp.set(center, 0.0f);
        return isTouched(temp);
    }

    public Boolean isTouched(AABB aabb) {
        inside = false;
        traverse(aabb);
        return inside;
    }

    public void clear() {
        aabbs.clear();
        clearTree();
        aabbListPool.reset();
    }

    public void add(AABB aabb) {
        AABB a = aabbListPool.obtain();
        a.reset();
        a.set(aabb);
        aabbs.add(a);
    }

    @Override
    protected AABB getBounds(AABB aabb) {
        return aabb;
    }

    @Override
    protected void onLeafFound(AABB aabb) {
        inside = true;
    }
}
