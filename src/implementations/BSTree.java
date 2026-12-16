package implementations;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.EmptyStackException;
import java.util.NoSuchElementException;
import java.util.Stack;
import utilities.*;

/**
 * A concrete Binary Search Tree (BST) implementation for use in CPRG 304
 * at SAIT.
 * <p>
 * This class implements {@link BSTreeADT} and provides full functionality
 * for all standard BST operations, including insertion, search, removal of
 * minimum and maximum nodes, and three styles of tree traversal via
 * iterators. Elements are ordered using the natural lexicographic ordering
 * of {@link String} via {@link String#compareTo(String)}.
 * </p>
 *
 * <p><strong>Design Note – String-Specific Implementation:</strong><br>
 * This class is intentionally designed to store {@link String} elements only.
 * A fully reusable, type-safe design would use Java generics (e.g.,
 * {@code BSTree<E extends Comparable<? super E>>}), allowing any
 * {@link Comparable} type to be stored in the tree. Generic programming is
 * outside the scope of CPRG 304 and has therefore been omitted. All element
 * fields, parameters, and return types are fixed as {@link String} throughout
 * this class and its implementations.
 * </p>
 */
public class BSTree implements BSTreeADT, Serializable
{
    /** Version identifier used to keep serialized repository files compatible. */
    private static final long serialVersionUID = 1L;

    /** The root node of the tree, or null if the tree is empty. */
    private BSTreeNode root;

    /** The number of elements currently stored in the tree. */
    private int size;

    /**
     * Creates an empty binary search tree.
     */
    public BSTree() {
        root = null;
        size = 0;
    }

    /**
     * Creates a binary search tree containing a single element as its root.
     *
     * @param element the element to store in the root node
     * @throws NullPointerException if element is null
     */
    public BSTree(String element) {
        this();
        add(element);
    }

    /**
     * Returns the root node of the tree.
     *
     * @return the root node of the tree
     * @throws NullPointerException if the tree is empty
     */
    @Override
    public BSTreeNode getRoot() throws NullPointerException {
        if (root == null) {
            throw new NullPointerException("The tree is empty.");
        }
        return root;
    }

    /**
     * Returns the number of elements currently stored in the tree.
     *
     * @return the number of elements in the tree
     */
    @Override
    public int size() {
        return size;
    }

    /**
     * Checks whether the tree contains no elements.
     *
     * @return {@code true} if the tree is empty, {@code false} otherwise
     */
    @Override
    public boolean isEmpty() {
        return root == null;
    }

    /**
     * Removes all elements from the tree, leaving it empty.
     */
    @Override
    public void clear() {
        root = null;
        size = 0;
    }
    
    /**
     * Adds a new element to the tree in its correct position, keeping the
     * BST ordering property. Elements smaller than a node go to its left,
     * larger elements go to its right. Duplicates are not added.
     *
     * @param newEntry the element to add to the tree
     * @return {@code true} if the element was added, {@code false} if it
     *         was already in the tree
     * @throws NullPointerException if newEntry is null
     */
    @Override
    public boolean add(String newEntry) throws NullPointerException {
        if (newEntry == null) {
            throw new NullPointerException("Cannot add a null element.");
        }

        if (root == null) {
            root = new BSTreeNode(newEntry);
            size++;
            return true;
        }

        BSTreeNode current = root;
        while (true) {
            int cmp = newEntry.compareTo(current.getElement());
            if (cmp == 0) {
                return false; // duplicate, not added
            }
            else if (cmp < 0) {
                if (!current.hasLeftChild()) {
                    current.setLeft(new BSTreeNode(newEntry));
                    size++;
                    return true;
                }
                current = current.getLeft();
            }
            else {
                if (!current.hasRightChild()) {
                    current.setRight(new BSTreeNode(newEntry));
                    size++;
                    return true;
                }
                current = current.getRight();
            }
        }
    }

    /**
     * Searches the tree for the node holding the given element.
     *
     * @param entry the element to search for
     * @return the node containing the element, or {@code null} if it is
     *         not in the tree
     * @throws NullPointerException if entry is null
     */
    @Override
    public BSTreeNode search(String entry) throws NullPointerException {
        if (entry == null) {
            throw new NullPointerException("Cannot search for a null element.");
        }
        BSTreeNode current = root;
        while (current != null) {
            int cmp = entry.compareTo(current.getElement());
            if (cmp == 0) {
                return current;
            }
            current = (cmp < 0) ? current.getLeft() : current.getRight();
        }
        return null;
    }

    /**
     * Checks whether the given element is stored in the tree.
     *
     * @param entry the element to look for
     * @return {@code true} if the element is in the tree, {@code false} otherwise
     * @throws NullPointerException if entry is null
     */
    @Override
    public boolean contains(String entry) throws NullPointerException {
        return search(entry) != null;
    }

    /**
     * Returns the height of the tree, counted as the number of levels from
     * the root down to the deepest leaf. An empty tree has a height of 0.
     *
     * @return the height of the tree
     */
    @Override
    public int getHeight() {
        return height(root);
    }

    /**
     * Recursively calculates the height of the subtree rooted at the given node.
     *
     * @param node the root of the subtree
     * @return the number of levels in the subtree, or 0 if node is null
     */
    private int height(BSTreeNode node) {
        if (node == null) {
            return 0;
        }
        return 1 + Math.max(height(node.getLeft()), height(node.getRight()));
    }

    /**
     * Returns the node holding the smallest element in the tree, found by
     * following left children from the root as far as possible.
     *
     * @return the node with the smallest element, or {@code null} if the
     *         tree is empty
     */
    @Override
    public BSTreeNode findMin() {
        if (root == null) {
            return null;
        }
        BSTreeNode current = root;
        while (current.hasLeftChild()) {
            current = current.getLeft();
        }
        return current;
    }

    /**
     * Returns the node holding the largest element in the tree, found by
     * following right children from the root as far as possible.
     *
     * @return the node with the largest element, or {@code null} if the
     *         tree is empty
     */
    @Override
    public BSTreeNode findMax() {
        if (root == null) {
            return null;
        }
        BSTreeNode current = root;
        while (current.hasRightChild()) {
            current = current.getRight();
        }
        return current;
    }

    // ===== Simon: removeMin, removeMax and the iterators =====
    // Remember: removeMin/removeMax must decrease size (size--).

    /**
     * Removes the node holding the smallest element from the tree.
     *
     * @return the removed node, or {@code null} if the tree is empty
     */
    @Override
    public BSTreeNode removeMin() {
        if (root == null) {
            return null;
        }

        BSTreeNode parent = null;
        BSTreeNode current = root;

        while (current.hasLeftChild()) {
            parent = current;
            current = current.getLeft();
        }

        if (parent == null) {
            root = current.getRight();
        }
        else {
            parent.setLeft(current.getRight());
        }

        current.setRight(null);
        size--;

        return current;
    }

    /**
     * Removes the node holding the largest element from the tree.
     *
     * @return the removed node, or {@code null} if the tree is empty
     */
    @Override
    public BSTreeNode removeMax() {
        // just copy pasted removeMin and switched from checking left node to checking the right. (min vs max obv)
        if (root == null) {
            return null;
        }

        BSTreeNode parent = null;
        BSTreeNode current = root;

        while (current.hasRightChild()) {
            parent = current;
            current = current.getRight();
        }

        if (parent == null) {
            root = current.getLeft();
        }
        else {
            parent.setRight(current.getLeft());
        }

        current.setLeft(null);
        size--;

        return current;
    }

    /**
     * Returns an iterator that visits the elements in in-order
     * (left, root, right), which gives ascending order.
     *
     * @return an in-order iterator over the tree's elements
     */
    @Override
    public Iterator inorderIterator() {
        // left, root, right. 
        ArrayList<String> els = new ArrayList<>(size);
        Stack<BSTreeNode> stack = new Stack<>();
        BSTreeNode current = root;

        while (current != null || !stack.isEmpty()) {
            // go left far as possible
            while (current != null) {
                stack.push(current);
                current = current.getLeft();
            }

            current = stack.pop();
            elements.add(current.getElement());
            current = current.getRight();
        }
        return new SnapshotIterator(els);
    }

    /**
     * Returns an iterator that visits the elements in pre-order
     * (root, left, right).
     *
     * @return a pre-order iterator over the tree's elements
     */
    @Override
    public Iterator preorderIterator() {
        // root, left, right. So I used a stack for the LIFO structure, push the right child first, then the left.
        ArrayList<String> els = new ArrayList<>(size);
        Stack<BSTreeNode> stack = new Stack<>();

        if (root != null) {
            stack.push(root);
        }

        while (!stack.isEmpty()) {
            BSTreeNode current = stack.pop();
            els.add(current.getElement());

            if (current.hasRightChild()) {
                stack.push(current.getRight());
            }

            if (current.hasLeftChild()) {
                stack.push(current.getLeft());
            }
        }
        return new SnapshotIterator(els);
    }

    /**
     * Returns an iterator that visits the elements in post-order
     * (left, right, root).
     *
     * @return a post-order iterator over the tree's elements
     */
    @Override
    public Iterator postorderIterator() {
        // root, right, left. then I can just reverse. 
        Stack<BSTreeNode> stack = new Stack<>();
        Stack<String> reversed = new Stack<>();

        if (root != null) {
            stack.push(root);
        }

        while (!stack.isEmpty()) {
            BSTreeNode current = stack.pop();
            reversed.push(current.getElement());
            if (current.hasLeftChild()) {
                stack.push(current.getLeft());
            }
            if (current.hasRightChild()) {
                stack.push(current.getRight());
            }
        }

        ArrayList<String> els = new ArrayList<>(size);
        while (!reversed.isEmpty()) {
            els.add(reversed.pop());
        }
        return new SnapshotIterator(els);
    }

    private static class SnapshotIterator implements Iterator {
        private final ArrayList<String> elements;

        private int position;

        private SnapshotIterator(ArrayList<String> source) {
            elements = new ArrayList<>(source);
            position = 0;
        }

        @Override
        public boolean hasNext() {
            return position < elements.size();
        }

        @Override
        public String next() throws NoSuchElementException {
            if (!hasNext()) {
                throw new NoSuchElementException("No more elements in the iterator");
            }

            return elements.get(position++);
        }
    }
}
