package ru.m210projects.Build.Render;

import com.badlogic.gdx.math.Vector3;
import ru.m210projects.Build.Types.collections.Pool;

import java.util.*;

public abstract class BVHTree<T> {

    public static class BVHNode<T> implements Pool.Poolable {
        public AABB bounds;
        public BVHNode<T> left;
        public BVHNode<T> right;
        public T object; // only for leafs

        public boolean isLeaf() {
            return object != null;
        }

        @Override
        public void reset() {
            if (bounds != null) bounds.reset();
            left = null;
            right = null;
            object = null;
        }
    }

    private final Pool<BVHNode<T>> nodePool = new Pool<>(BVHNode::new, 512);
    private final Pool<AABB> aabbPool = new Pool<>(AABB::new, 512);
    private final ArrayList<T> objectsList = new ArrayList<T>();
    private final ArrayList<T> sortingList = new ArrayList<T>();

    private BVHNode<T> root;

    private long traverseTimeNs = 0;
    private long traverseCount = 0;

    private final Comparator<T> comparatorX = (a, b) ->
            Float.compare(getBounds(a).getCenter().x, getBounds(b).getCenter().x);

    private final Comparator<T> comparatorY = (a, b) ->
            Float.compare(getBounds(a).getCenter().y, getBounds(b).getCenter().y);

    private final Comparator<T> comparatorZ = (a, b) ->
            Float.compare(getBounds(a).getCenter().z, getBounds(b).getCenter().z);

    protected abstract AABB getBounds(T object);
    protected abstract void onLeafFound(T object);

    public void build(ArrayList<T> objects) {
//        if (traverseCount != 0) {
//            float time = traverseTimeNs / 1000.0f;
//            System.out.println("Full BVH traverse time: " + time + " µs. Average time: " + time / traverseCount + " µs");
//            traverseTimeNs = 0;
//            traverseCount = 0;
//        }

        clearTree();

        if (!objects.isEmpty()) {
            //long startTime = System.nanoTime();

            root = buildRecursive(objectsList, 0, objectsList.size());

            //long endTime = System.nanoTime();
            //System.out.println("BVH build time: " + ((endTime - startTime) / 1000.0) + " µs");
        }
    }

    public void build(Collection<T> objects) {
        objectsList.addAll(objects);

        build(objectsList);

        objectsList.clear();
    }

    void sortRange(ArrayList<T> list, int start, int end, Comparator<T> comparator) {
        // This method do this (can uncomment for comparing performance):
        //list.subList(start, end).sort(comparator);

        for (int i = start; i < end; i++) {
            sortingList.add(list.get(i));
        }

        sortingList.sort(comparator);

        for (int i = start, j = 0; i < end; i++, j++) {
            list.set(i, sortingList.get(j));
        }

        sortingList.clear();
    }

    private BVHNode<T> buildRecursive(ArrayList<T> objects, int start, int end) {
        if (start >= end)
            return null;

        BVHNode<T> node = nodePool.obtain();

        if (end - start == 1) {
            node.object = objects.get(start);
            node.bounds = aabbPool.obtain();
            node.bounds.set(getBounds(node.object));
            return node;
        }

        AABB combined = aabbPool.obtain();
        combined.set(getBounds(objects.get(start)));
        for (int i = start + 1; i < end; i++) {
            combined.merge(getBounds(objects.get(i)));
        }
        node.bounds = combined;

        float dx = combined.getHalfExtents().x;
        float dy = combined.getHalfExtents().y;
        float dz = combined.getHalfExtents().z;
        int axis = dx > dy ? (dx > dz ? 0 : 2) : (dy > dz ? 1 : 2);


        if (axis == 0) {
            sortRange(objects, start, end, comparatorX);
        } else if (axis == 1) {
            sortRange(objects, start, end, comparatorY);
        } else {
            sortRange(objects, start, end, comparatorZ);
        }

        int mid = start + (end - start) / 2;
        node.left = buildRecursive(objects, start, mid);
        node.right = buildRecursive(objects, mid, end);

        return node;
    }

    public void traverse(AABB aabb) {
//        long startTime = System.nanoTime();

        traverseRecursive(root, aabb);

//        traverseTimeNs += (System.nanoTime() - startTime);
//        traverseCount++;
    }

    private void traverseRecursive(BVHNode<T> node, AABB aabb) {
        if (node == null || !node.bounds.intersects(aabb)) return;

        if (node.isLeaf()) {
            onLeafFound(node.object);
        } else {
            traverseRecursive(node.left, aabb);
            traverseRecursive(node.right, aabb);
        }
    }

    public void clearTree() {
        root = null;
        nodePool.reset();
        aabbPool.reset();
    }

    public BVHNode<T> getRoot() {
        return root;
    }

    public void printTree() {
        printNode(root, "", true);
    }

    private void printNode(BVHNode<T> node, String prefix, boolean isTail) {
        if (node == null) return;

        Vector3 center = node.bounds.getCenter();
        String coords = String.format("(%.2f, %.2f, %.2f)", center.x, center.y, center.z);

        if (node.isLeaf()) {
            System.out.println(prefix + (isTail ? "└── " : "├── ") + "Leaf " + coords);
        } else {
            System.out.println(prefix + (isTail ? "└── " : "├── ") + "Node " + coords);

            boolean hasLeft = node.left != null;
            boolean hasRight = node.right != null;

            if (hasLeft && hasRight) {
                printNode(node.left, prefix + (isTail ? "    " : "│   "), false);
                printNode(node.right, prefix + (isTail ? "    " : "│   "), true);
            } else if (hasLeft) {
                printNode(node.left, prefix + (isTail ? "    " : "│   "), true);
            } else if (hasRight) {
                printNode(node.right, prefix + (isTail ? "    " : "│   "), true);
            }
        }
    }
}
