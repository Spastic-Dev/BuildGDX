package ru.m210projects.Build.Render;

import com.badlogic.gdx.math.Vector3;
import ru.m210projects.Build.Render.GdxRender.GDXDynamicLight;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class GDXFloorsRORBVHTree extends BVHTree<AABB> {
    private final List<AABB> floors = new ArrayList<>();
    GDXDynamicLight currentLight = null;
    Boolean isUpper = false;
    Vector3 offset = new Vector3();
    Vector3 invOffset = new Vector3();
    Vector3 temp = new Vector3();
    Boolean isDirty = true;

    public void clearRORFloors() {
        floors.clear();
        clearTree();
        isDirty = true;
    }

    public void addRORFloor(AABB aabb) {
        AABB ror = new AABB();
        ror.set(aabb);
        ror.add(invOffset);
        floors.add(ror);

        isDirty = true;
    }

    public void beginRORCorrection(Boolean isUpper, Vector3 offset) {
        this.isUpper = isUpper;
        this.offset.set(offset);
        this.invOffset.set(offset).scl(-1.0f);

        clearRORFloors();

        isDirty = true;

        System.out.println("isUpper " + isUpper);
    }

    public void applyRORCorrection(Collection<GDXDynamicLight> lights) {
        if (floors.isEmpty())
            return;

        if (isDirty) {
            isDirty = false;
            build(floors);
        }

        for (GDXDynamicLight light : lights) {
            currentLight = light;
            light.setOffset(0.0f, 0.0f, 0.0f);
            traverse(light.getAABB());
        }
    }

    @Override
    protected AABB getBounds(AABB ror) {
        return ror;
    }

    @Override
    protected void onLeafFound(AABB ror) {
        Boolean lightIsUpper = currentLight.getPosition().y >= ror.getMin().y;

        Boolean allUpper = lightIsUpper && isUpper;
        Boolean allLower = !lightIsUpper && !isUpper;

        // outside of ROR
        if (!allUpper && !allLower)
            return;

        // conflict
        if (allUpper && allLower) {
            float toOtherSide = temp.set(ror.getCenter()).sub(currentLight.getPosition()).len();
            float toNearSide = temp.set(ror.getCenter()).add(offset).sub(currentLight.getPosition()).len();
            if (toNearSide > toOtherSide)
                return;
        }

        currentLight.setOffset(offset);
    }
}
