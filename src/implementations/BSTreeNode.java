package implementations;

import java.io.Serializable;

/**
 * A single node in a Binary Search Tree (BST), used as the building block
 * for BST implementations in CPRG 304 at SAIT.
 * <p>
 * Each node stores a {@link String} element and maintains references to its
 * left and right child nodes. The left child holds a value that is
 * lexicographically less than this node's element, and the right child holds
 * a value that is lexicographically greater, consistent with BST ordering
 * via {@link String#compareTo(String)}.
 * </p>
 *
 * <p><strong>Design Note – String-Specific Implementation:</strong><br>
 * This class is intentionally designed to store {@link String} elements only.
 * A fully reusable, type-safe design would use Java generics (e.g.,
 * {@code BSTreeNode<E extends Comparable<? super E>>}), allowing any
 * {@link Comparable} type to be stored in the node. Generic programming is
 * outside the scope of CPRG 304 and has therefore been omitted. All element
 * fields, parameters, and return types are fixed as {@link String} throughout
 * this class and its usages.
 * </p>
 */
public class BSTreeNode implements Serializable
{
	/** Version identifier used to keep serialized repository files compatible. */
	private static final long serialVersionUID = 1L;

	/** The value stored in this node. */
	private String element;

	/** Reference to the left child (smaller elements), or null if none. */
	private BSTreeNode left;

	/** Reference to the right child (greater elements), or null if none. */
	private BSTreeNode right;

	/**
	 * Creates a new leaf node holding the given element, with no children.
	 *
	 * @param element the value to store in this node
	 */
	public BSTreeNode(String element)
	{
		this.element = element;
	}

	/**
	 * Returns the element stored in this node.
	 *
	 * @return the element stored in this node
	 */
	public String getElement()
	{
		return element;
	}

	/**
	 * Replaces the element stored in this node.
	 *
	 * @param element the new value to store in this node
	 */
	public void setElement(String element)
	{
		this.element = element;
	}

	/**
	 * Returns the left child of this node.
	 *
	 * @return the left child node, or {@code null} if there is no left child
	 */
	public BSTreeNode getLeft()
	{
		return left;
	}

	/**
	 * Sets the left child of this node.
	 *
	 * @param left the node to attach as the left child, or {@code null} to remove it
	 */
	public void setLeft(BSTreeNode left)
	{
		this.left = left;
	}

	/**
	 * Returns the right child of this node.
	 *
	 * @return the right child node, or {@code null} if there is no right child
	 */
	public BSTreeNode getRight()
	{
		return right;
	}

	/**
	 * Sets the right child of this node.
	 *
	 * @param right the node to attach as the right child, or {@code null} to remove it
	 */
	public void setRight(BSTreeNode right)
	{
		this.right = right;
	}

	/**
	 * Checks whether this node has a left child.
	 *
	 * @return {@code true} if a left child exists, {@code false} otherwise
	 */
	public boolean hasLeftChild()
	{
		return left != null;
	}

	/**
	 * Checks whether this node has a right child.
	 *
	 * @return {@code true} if a right child exists, {@code false} otherwise
	 */
	public boolean hasRightChild()
	{
		return right != null;
	}

	/**
	 * Checks whether this node is a leaf, meaning it has no children.
	 *
	 * @return {@code true} if this node has no left or right child,
	 *         {@code false} otherwise
	 */
	public boolean isLeaf()
	{
		return left == null && right == null;
	}
}