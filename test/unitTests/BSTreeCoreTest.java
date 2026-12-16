package unitTests;

import static org.junit.Assert.*;

import org.junit.Before;
import org.junit.Test;

import implementations.BSTree;
import implementations.BSTreeNode;

/**
 * Additional JUnit 4 tests for the core operations of {@link BSTree}:
 * adding elements, searching, and checking BST ordering. These tests
 * use error-code style strings like the ones the Tracker application stores.
 */
public class BSTreeCoreTest
{
	/** The tree under test, re-created before every test. */
	private BSTree tree;

	/**
	 * Creates a fresh, empty tree before each test.
	 */
	@Before
	public void setUp()
	{
		tree = new BSTree();
	}

	/**
	 * The first element added becomes the root, and size becomes 1.
	 */
	@Test
	public void testAdd_emptyTree_becomesRoot()
	{
		assertTrue(tree.add("ABC-1234"));
		assertEquals("ABC-1234", tree.getRoot().getElement());
		assertEquals(1, tree.size());
	}

	/**
	 * Smaller codes go to the left of the root and larger codes go to the right.
	 */
	@Test
	public void testAdd_errorCodes_keepBstOrder()
	{
		tree.add("MNO-5000");
		tree.add("ABC-0001");
		tree.add("XYZ-9999");
		assertEquals("ABC-0001", tree.getRoot().getLeft().getElement());
		assertEquals("XYZ-9999", tree.getRoot().getRight().getElement());
	}

	/**
	 * Codes with the same letters are ordered by their digits.
	 */
	@Test
	public void testAdd_sameLettersDifferentDigits_orderedByDigits()
	{
		tree.add("ERR-5000");
		tree.add("ERR-0100");
		tree.add("ERR-9000");
		assertEquals("ERR-0100", tree.findMin().getElement());
		assertEquals("ERR-9000", tree.findMax().getElement());
	}

	/**
	 * Adding the same error code twice is rejected and the size stays the same,
	 * so each unique code has only one node.
	 */
	@Test
	public void testAdd_duplicateErrorCode_onlyOneNode()
	{
		tree.add("ZLD-1934");
		assertFalse(tree.add("ZLD-1934"));
		assertEquals(1, tree.size());
	}

	/**
	 * Adding elements in sorted order builds a chain, so height equals size.
	 */
	@Test
	public void testAdd_sortedOrder_heightEqualsSize()
	{
		tree.add("A");
		tree.add("B");
		tree.add("C");
		tree.add("D");
		assertEquals(4, tree.size());
		assertEquals(4, tree.getHeight());
	}

	/**
	 * Search returns the exact node stored in the tree, so the Tracker can
	 * look up an existing error code.
	 */
	@Test
	public void testSearch_returnsSameNodeAsTree()
	{
		tree.add("MNO-5000");
		tree.add("ABC-0001");
		BSTreeNode found = tree.search("ABC-0001");
		assertSame(tree.getRoot().getLeft(), found);
	}

	/**
	 * Search is case-sensitive: a code with different letter case is not found.
	 */
	@Test
	public void testSearch_isCaseSensitive()
	{
		tree.add("ABC-0001");
		assertNull(tree.search("abc-0001"));
		assertFalse(tree.contains("abc-0001"));
	}

	/**
	 * Search finds an element several levels down the tree.
	 */
	@Test
	public void testSearch_deepElement_found()
	{
		tree.add("M");
		tree.add("F");
		tree.add("C");
		tree.add("A");
		assertEquals("A", tree.search("A").getElement());
	}

	/**
	 * The single-element constructor creates a tree whose root holds that element.
	 */
	@Test
	public void testConstructor_withElement_setsRoot()
	{
		BSTree single = new BSTree("ABC-1234");
		assertEquals("ABC-1234", single.getRoot().getElement());
		assertEquals(1, single.size());
	}

	/**
	 * The single-element constructor rejects null.
	 */
	@Test(expected = NullPointerException.class)
	public void testConstructor_withNull_throwsNullPointerException()
	{
		new BSTree(null);
	}
}