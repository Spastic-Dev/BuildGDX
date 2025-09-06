package ru.m210projects.Build.Render;

import com.badlogic.gdx.math.Vector3;
import ru.m210projects.Build.Render.GdxRender.GDXDynamicLight;
import ru.m210projects.Build.Types.collections.Pool;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class GDXFloorsRORBVHTree extends BVHTree<AABB> {
    private final List<AABB> floors = new ArrayList<>();
    private final Pool<AABB> floorsPool = new Pool<>(AABB::new, 32);
    GDXDynamicLight currentLight = null;
    Boolean isUpper = false;
    Vector3 offset = new Vector3();
    Vector3 invOffset = new Vector3();
    Vector3 temp = new Vector3();
    AABB nearROR = new AABB();

    public void clearRORFloors() {
        floors.clear();
        floorsPool.reset();
        clearTree();
    }

    public void addRORFloor(AABB aabb) {
        AABB ror = floorsPool.obtain();
        ror.reset();
        ror.set(aabb);
        ror.add(invOffset);
        floors.add(ror);
    }

    public void beginRORCorrection(Boolean isUpper, Vector3 offset) {
        this.isUpper = isUpper;
        this.offset.set(offset);
        this.invOffset.set(this.offset).scl(-1.0f);

        clearRORFloors();
    }

    public void applyRORCorrection(Collection<GDXDynamicLight> lights) {
        if (floors.isEmpty())
            return;

        build(floors);

        for (GDXDynamicLight light : lights) {
            currentLight = light;
            light.setOffset(0.0f, 0.0f, 0.0f);
            traverse(light.getAABB());
            currentLight = null;
        }
    }

    @Override
    protected AABB getBounds(AABB ror) {
        return ror;
    }

    @Override
    protected void onLeafFound(AABB ror) {
        if (currentLight.haveOffset())
            return;

        nearROR.set(ror);
        nearROR.add(offset);
        Boolean intersectNear = nearROR.intersects(currentLight.getAABB());

        // accurate check without misunderstandings
        if (!intersectNear) {
            currentLight.setOffset(offset);
            return;
        }

        Boolean upperThanFar = currentLight.getPosition().y >= ror.getMin().y;
        Boolean upperThanNear = currentLight.getPosition().y >= nearROR.getMin().y;

        // try to fix conflicts with two floors
        if ((isUpper && upperThanFar && !upperThanNear) ||
            (!isUpper && !upperThanFar && upperThanNear)) {
            currentLight.setOffset(offset);
        } else {
            // isn't this a wierd check?
            float toFarSide = temp.set(ror.getCenter()).sub(currentLight.getPosition()).len();
            float toNearSide = temp.set(ror.getCenter()).add(offset).sub(currentLight.getPosition()).len();
            if (toNearSide > toFarSide) {
                if (isUpper) {
                    if (!upperThanFar || upperThanNear) {
                        currentLight.setOffset(offset);
                    }
                } else {
                    if (upperThanFar || !upperThanNear) {
                        currentLight.setOffset(offset);
                    }
                }
            }
        }
    }
}
