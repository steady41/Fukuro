package org.koitharu.kotatsu.core.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AlphanumComparatorTest {

	private val comparator = AlphanumComparator()

	@Test
	fun testNumericChunks() {
		assertTrue(comparator.compare("file2", "file10") < 0)
		assertTrue(comparator.compare("file10", "file2") > 0)
		assertTrue(comparator.compare("file1", "file2") < 0)
	}

	@Test
	fun testMixedChunks() {
		assertTrue(comparator.compare("a1b2", "a1b10") < 0)
		assertTrue(comparator.compare("a2b1", "a10b1") < 0)
	}

	@Test
	fun testTextChunks() {
		assertTrue(comparator.compare("abc", "abd") < 0)
		assertTrue(comparator.compare("abc", "abcd") < 0)
	}

	@Test
	fun testEqualValues() {
		assertEquals(0, comparator.compare("chapter-42", "chapter-42"))
		assertEquals(0, comparator.compare("", ""))
	}

	@Test
	fun testEmptyString() {
		assertTrue(comparator.compare("", "a") < 0)
		assertTrue(comparator.compare("a", "") > 0)
	}

	@Test
	fun testNulls() {
		assertEquals(0, comparator.compare(null, null))
		assertEquals(0, comparator.compare(null, "abc"))
		assertEquals(0, comparator.compare("abc", null))
	}

	@Test
	fun testSorting() {
		val input = listOf("item10", "item2", "item1")
		assertEquals(listOf("item1", "item2", "item10"), input.sortedWith(comparator))
	}
}
