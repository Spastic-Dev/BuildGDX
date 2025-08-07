package ru.m210projects.Build.Render;

import com.badlogic.gdx.math.Vector3;

import java.util.*;
import java.util.function.Function;

public class BVHTree<T> {

    public static class BVHNode<T> {
        public AABB bounds;
        public BVHNode<T> left;
        public BVHNode<T> right;
        public T object; // только у листа

        public boolean isLeaf() {
            return object != null;
        }
    }

    private BVHNode<T> root;
    private Function<T, AABB> getBounds;

    public void build(List<T> objects, Function<T, AABB> getBounds) {
        this.getBounds = getBounds;
        this.root = buildRecursive(objects);
    }

    private BVHNode<T> buildRecursive(List<T> objects) {
        if (objects.isEmpty())
            return null;

        BVHNode<T> node = new BVHNode<>();

        if (objects.size() == 1) {
            node.object = objects.getFirst();
            node.bounds = new AABB(getBounds.apply(node.object));
            return node;
        }

        AABB combined = new AABB(getBounds.apply(objects.getFirst()));
        for (int i = 1; i < objects.size(); i++) {
            combined.merge(getBounds.apply(objects.get(i)));
        }
        node.bounds = combined;

        Vector3 size = combined.getMax().cpy().sub(combined.getMin());
        int axis = size.x > size.y
                ? (size.x > size.z ? 0 : 2)
                : (size.y > size.z ? 1 : 2);

        objects.sort(Comparator.comparingDouble(o -> {
            Vector3 center = getBounds.apply(o).getCenter();
            return axis == 0 ? center.x : axis == 1 ? center.y : center.z;
        }));

        int mid = objects.size() / 2;
        List<T> leftList = objects.subList(0, mid);
        List<T> rightList = objects.subList(mid, objects.size());

        node.left = buildRecursive(leftList);
        node.right = buildRecursive(rightList);

        return node;
    }

    public List<T> query(AABB box) {
        List<T> result = new ArrayList<>();
        queryRecursiveBox(root, box, result);
        return result;
    }

    private void queryRecursiveBox(BVHNode<T> node, AABB box, List<T> result) {
        if (node == null || !node.bounds.intersects(box)) return;

        if (node.isLeaf()) {
            result.add(node.object);
        } else {
            queryRecursiveBox(node.left, box, result);
            queryRecursiveBox(node.right, box, result);
        }
    }

    public List<T> query(Vector3 point) {
        List<T> result = new ArrayList<>();
        queryRecursivePoint(root, point, result);
        return result;
    }

    private void queryRecursivePoint(BVHNode<T> node, Vector3 point, List<T> result) {
        if (node == null || !node.bounds.contains(point)) return;

        if (node.isLeaf()) {
            result.add(node.object);
        } else {
            queryRecursivePoint(node.left, point, result);
            queryRecursivePoint(node.right, point, result);
        }
    }

    public void refit() {
        if (root != null) {
            refitRecursive(root);
        }
    }

    private void refitRecursive(BVHNode<T> node) {
        if (node.isLeaf()) {
            node.bounds.set(getBounds.apply(node.object));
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
