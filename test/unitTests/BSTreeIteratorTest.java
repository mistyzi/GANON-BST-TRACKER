package unitTests;

import static org.junit.Assert.*;

import java.util.NoSuchElementException;

import org.junit.Before;
import org.junit.Test;

import implementations.BSTree;
import utilities.Iterator;

/**
 * JUnit 4 tests for the in-order, pre-order and post-order iterators of
 * {@link BSTree}.
 *
 * <p>Most tests use this tree:</p>
 * <pre>
 *       M
 *      / \
 *     F   T
 *    / \ / \
 *   C  I P  W
 * </pre>
 */
public class BSTreeIteratorTest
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
	 * Adds the given elements to the tree in order.
	 *
	 * @param elements the elements to add
	 */
	private void addAll(String... elements)
	{
		for (String element : elements)
		{
			tree.add(element);
		}
	}

	/**
	 * Builds the seven-element tree shown in the class description.
	 */
	private void populateTree()
	{
		addAll("M", "F", "T", "C", "I", "P", "W");
	}

	/**
	 * Checks that the iterator returns exactly the expected elements, in order,
	 * and then has nothing left.
	 *
	 * @param iterator the iterator to read
	 * @param expected the elements it should return
	 */
	private void assertVisits(Iterator iterator, String... expected)
	{
		for (String element : expected)
		{
			assertTrue(iterator.hasNext());
			assertEquals(element, iterator.next());
		}
		assertFalse(iterator.hasNext());
	}

	/** In-order visits left, root, right. */
	@Test
	public void testInorder_populatedTree_ascendingOrder()
	{
		populateTree();
		assertVisits(tree.inorderIterator(), "C", "F", "I", "M", "P", "T", "W");
	}

	/** Pre-order visits root, left, right. */
	@Test
	public void testPreorder_populatedTree_rootFirst()
	{
		populateTree();
		assertVisits(tree.preorderIterator(), "M", "F", "C", "I", "T", "P", "W");
	}

	/** Post-order visits left, right, root. */
	@Test
	public void testPostorder_populatedTree_rootLast()
	{
		populateTree();
		assertVisits(tree.postorderIterator(), "C", "I", "F", "P", "W", "T", "M");
	}

	/** All three orders are correct for an uneven, zig-zag tree. */
	@Test
	public void testAllOrders_zigZagTree()
	{
		addAll("A", "E", "B", "D", "C");
		assertVisits(tree.inorderIterator(), "A", "B", "C", "D", "E");
		assertVisits(tree.preorderIterator(), "A", "E", "B", "D", "C");
		assertVisits(tree.postorderIterator(), "C", "D", "B", "E", "A");
	}

	/** Iterators of an empty tree have no elements. */
	@Test
	public void testAllOrders_emptyTree_noElements()
	{
		assertFalse(tree.inorderIterator().hasNext());
		assertFalse(tree.preorderIterator().hasNext());
		assertFalse(tree.postorderIterator().hasNext());
	}

	/** A single-element tree is visited once by every iterator. */
	@Test
	public void testAllOrders_singleElement()
	{
		tree.add("M");
		assertVisits(tree.inorderIterator(), "M");
		assertVisits(tree.preorderIterator(), "M");
		assertVisits(tree.postorderIterator(), "M");
	}

	/** Calling next on an exhausted in-order iterator throws. */
	@Test(expected = NoSuchElementException.class)
	public void testInorder_nextPastEnd_throws()
	{
		tree.add("M");
		Iterator iterator = tree.inorderIterator();
		iterator.next();
		iterator.next();
	}

	/** Calling next on an empty pre-order iterator throws. */
	@Test(expected = NoSuchElementException.class)
	public void testPreorder_emptyTree_nextThrows()
	{
		tree.preorderIterator().next();
	}

	/** Calling next on an empty post-order iterator throws. */
	@Test(expected = NoSuchElementException.class)
	public void testPostorder_emptyTree_nextThrows()
	{
		tree.postorderIterator().next();
	}

	/** Calling hasNext repeatedly does not skip any element. */
	@Test
	public void testHasNext_doesNotAdvance()
	{
		populateTree();
		Iterator iterator = tree.inorderIterator();
		assertTrue(iterator.hasNext());
		assertTrue(iterator.hasNext());
		assertEquals("C", iterator.next());
	}

	/** Adding to the tree does not change an existing iterator. */
	@Test
	public void testSnapshot_unaffectedByAdd()
	{
		addAll("M", "F");
		Iterator iterator = tree.inorderIterator();
		tree.add("A");
		assertVisits(iterator, "F", "M");
	}

	/** Removing from the tree does not change an existing iterator. */
	@Test
	public void testSnapshot_unaffectedByRemove()
	{
		addAll("M", "F", "T");
		Iterator iterator = tree.preorderIterator();
		tree.removeMin();
		tree.removeMax();
		assertVisits(iterator, "M", "F", "T");
	}

	/** Clearing the tree does not change an existing iterator. */
	@Test
	public void testSnapshot_unaffectedByClear()
	{
		addAll("M", "F", "T");
		Iterator iterator = tree.postorderIterator();
		tree.clear();
		assertVisits(iterator, "F", "T", "M");
	}

	/** Two iterators over the same tree keep separate positions. */
	@Test
	public void testIterators_areIndependent()
	{
		populateTree();
		Iterator first = tree.inorderIterator();
		Iterator second = tree.inorderIterator();
		first.next();
		first.next();
		assertEquals("C", second.next());
	}

	/** Removing the minimum keeps that node's right subtree. */
	@Test
	public void testInorder_afterRemoveMin_keepsRightSubtree()
	{
		addAll("M", "C", "F", "D");
		assertEquals("C", tree.removeMin().getElement());
		assertVisits(tree.inorderIterator(), "D", "F", "M");
	}

	/** Removing the maximum keeps that node's left subtree. */
	@Test
	public void testInorder_afterRemoveMax_keepsLeftSubtree()
	{
		addAll("M", "T", "P", "R");
		assertEquals("T", tree.removeMax().getElement());
		assertVisits(tree.inorderIterator(), "M", "P", "R");
	}

	/** A very deep, one-sided tree can be traversed without overflowing. */
	@Test
	public void testAllOrders_deepChain()
	{
		int count = 20000;
		for (int i = 0; i < count; i++)
		{
			tree.add(String.format("ERR-%05d", i));
		}
		assertEquals("ERR-00000", tree.inorderIterator().next());
		assertEquals("ERR-00000", tree.preorderIterator().next());
		assertEquals("ERR-19999", tree.postorderIterator().next());
	}
}
