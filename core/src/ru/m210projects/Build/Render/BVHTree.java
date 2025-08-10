package ru.m210projects.Build.Render;

import java.util.*;

public abstract class BVHTree<T> {

    public static class BVHNode<T> {
        public AABB bounds;
        public BVHNode<T> left;
        public BVHNode<T> right;
        public T object; // only for leafs

        public boolean isLeaf() {
            return object != null;
        }
    }

    private BVHNode<T> root;

    protected abstract AABB getBounds(T object);
    protected abstract void onLeafFound(T object);

    public void build(List<T> objects) {
        this.root = buildRecursive(objects);
    }

    private BVHNode<T> buildRecursive(List<T> objects) {
        if (objects.isEmpty())
            return null;

        BVHNode<T> node = new BVHNode<>();

        if (objects.size() == 1) {
            node.object = objects.getFirst();
            node.bounds = new AABB(getBounds(node.object));
            return node;
        }

        AABB combined = new AABB(getBounds(objects.getFirst()));
        for (int i = 1; i < objects.size(); i++) {
            combined.merge(getBounds(objects.get(i)));
        }
        node.bounds = combined;

        float dx = combined.getMax().x - combined.getMin().x;
        float dy = combined.getMax().y - combined.getMin().y;
        float dz = combined.getMax().z - combined.getMin().z;
        int axis = dx > dy ? (dx > dz ? 0 : 2) : (dy > dz ? 1 : 2);

        objects.sort(Comparator.comparingDouble(o -> {
            var center = getBounds(o).getCenter();
            return axis == 0 ? center.x : axis == 1 ? center.y : center.z;
        }));

        int mid = objects.size() / 2;
        List<T> leftList = objects.subList(0, mid);
        List<T> rightList = objects.subList(mid, objects.size());

        node.left = buildRecursive(leftList);
        node.right = buildRecursive(rightList);

        return node;
    }

    public void traverse(float[] bounds) {
        if (bounds == null || bounds.length != 6) {
            throw new IllegalArgumentException("Bounds must be float[6]");
        }
        traverseRecursive(root, bounds);
    }

    private void traverseRecursive(BVHNode<T> node, float[] box) {
        if (node == null || !intersects(node.bounds, box)) return;

        if (node.isLeaf()) {
            onLeafFound(node.object);
        } else {
            traverseRecursive(node.left, box);
            traverseRecursive(node.right, box);
        }
    }

    private boolean intersects(AABB aabb, float[] box) {
        return !(aabb.getMax().x < box[0] || aabb.getMin().x > box[3] ||
                aabb.getMax().y < box[1] || aabb.getMin().y > box[4] ||
                aabb.getMax().z < box[2] || aabb.getMin().z > box[5]);
    }

    public void refit() {
        if (root != null) {
            refitRecursive(root);
        }
    }

    private void refitRecursive(BVHNode<T> node) {
        if (node.isLeaf()) {
            node.bounds.set(getBounds(node.object));
        } else {
            refitRecursive(node.left);
            refitRecursive(node.right);

            AABB combined = new AABB(node.left.bounds);
            combined.merge(node.right.bounds);
            node.bounds = combined;
        }
    }

    public BVHNode<T> getRoot() {
        return root;
    }

    public void printTree() {
        printNode(root, "", true);
    }

    private void printNode(BVHNode<T> node, String prefix, boolean isTail) {
        if (node == null) return;

        var center = node.bounds.getCenter();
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
