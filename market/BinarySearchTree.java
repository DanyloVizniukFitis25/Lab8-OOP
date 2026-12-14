package shop;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.function.Function;

public class BinarySearchTree<T> implements Iterable<T> {
    private static final class Node<E> {
        private E value;
        private Node<E> left;
        private Node<E> right;

        private Node(E value) {
            this.value = value;
        }
    }

    private final Comparator<? super T> comparator;
    private Node<T> root;
    private int size;
    private boolean changed;

    public BinarySearchTree(Comparator<? super T> comparator) {
        this.comparator = comparator;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public boolean insert(T value) {
        changed = false;
        root = insert(root, value);
        return changed;
    }

    private Node<T> insert(Node<T> node, T value) {
        if (node == null) {
            changed = true;
            size++;
            return new Node<>(value);
        }
        int cmp = comparator.compare(value, node.value);
        if (cmp < 0) {
            node.left = insert(node.left, value);
        } else if (cmp > 0) {
            node.right = insert(node.right, value);
        }
        return node;
    }

    public Optional<T> find(T value) {
        Node<T> node = root;
        while (node != null) {
            int cmp = comparator.compare(value, node.value);
            if (cmp == 0) {
                return Optional.of(node.value);
            }
            node = cmp < 0 ? node.left : node.right;
        }
        return Optional.empty();
    }

    public boolean contains(T value) {
        return find(value).isPresent();
    }

    public boolean remove(T value) {
        changed = false;
        root = remove(root, value);
        return changed;
    }

    private Node<T> remove(Node<T> node, T value) {
        if (node == null) {
            return null;
        }
        int cmp = comparator.compare(value, node.value);
        if (cmp < 0) {
            node.left = remove(node.left, value);
        } else if (cmp > 0) {
            node.right = remove(node.right, value);
        } else {
            changed = true;
            size--;
            if (node.left == null) {
                return node.right;
            }
            if (node.right == null) {
                return node.left;
            }
            Node<T> successor = node.right;
            while (successor.left != null) {
                successor = successor.left;
            }
            node.value = successor.value;
            size++;
            node.right = remove(node.right, successor.value);
        }
        return node;
    }

    public Optional<T> min() {
        if (root == null) {
            return Optional.empty();
        }
        Node<T> node = root;
        while (node.left != null) {
            node = node.left;
        }
        return Optional.of(node.value);
    }

    public Optional<T> max() {
        if (root == null) {
            return Optional.empty();
        }
        Node<T> node = root;
        while (node.right != null) {
            node = node.right;
        }
        return Optional.of(node.value);
    }

    public Optional<T> rootValue() {
        return root == null ? Optional.empty() : Optional.of(root.value);
    }

    public int height() {
        return height(root);
    }

    private int height(Node<T> node) {
        if (node == null) {
            return 0;
        }
        return 1 + Math.max(height(node.left), height(node.right));
    }

    public List<T> inOrder() {
        List<T> result = new ArrayList<>();
        inOrder(root, result);
        return result;
    }

    private void inOrder(Node<T> node, List<T> result) {
        if (node == null) {
            return;
        }
        inOrder(node.left, result);
        result.add(node.value);
        inOrder(node.right, result);
    }

    public List<T> preOrder() {
        List<T> result = new ArrayList<>();
        preOrder(root, result);
        return result;
    }

    private void preOrder(Node<T> node, List<T> result) {
        if (node == null) {
            return;
        }
        result.add(node.value);
        preOrder(node.left, result);
        preOrder(node.right, result);
    }

    public List<T> postOrder() {
        List<T> result = new ArrayList<>();
        postOrder(root, result);
        return result;
    }

    private void postOrder(Node<T> node, List<T> result) {
        if (node == null) {
            return;
        }
        postOrder(node.left, result);
        postOrder(node.right, result);
        result.add(node.value);
    }

    public String toTreeString(Function<? super T, String> label) {
        StringBuilder sb = new StringBuilder();
        render(root, 0, label, sb);
        return sb.toString();
    }

    private void render(Node<T> node, int depth, Function<? super T, String> label, StringBuilder sb) {
        if (node == null) {
            return;
        }
        render(node.right, depth + 1, label, sb);
        sb.append("    ".repeat(depth)).append(label.apply(node.value)).append('\n');
        render(node.left, depth + 1, label, sb);
    }

    @Override
    public Iterator<T> iterator() {
        return new InOrderIterator();
    }

    private final class InOrderIterator implements Iterator<T> {
        private final Deque<Node<T>> stack = new ArrayDeque<>();

        private InOrderIterator() {
            pushLeft(root);
        }

        private void pushLeft(Node<T> node) {
            while (node != null) {
                stack.push(node);
                node = node.left;
            }
        }

        @Override
        public boolean hasNext() {
            return !stack.isEmpty();
        }

        @Override
        public T next() {
            if (stack.isEmpty()) {
                throw new NoSuchElementException("Дерево більше не містить елементів");
            }
            Node<T> node = stack.pop();
            pushLeft(node.right);
            return node.value;
        }
    }
}
