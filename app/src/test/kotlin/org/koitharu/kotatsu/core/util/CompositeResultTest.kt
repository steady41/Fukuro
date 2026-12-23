package org.koitharu.kotatsu.core.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class CompositeResultTest {

	@Test
	fun testEmpty() {
		val empty = CompositeResult.EMPTY
		assertEquals(0, empty.size)
		assertTrue(empty.isEmpty)
		assertTrue(empty.isAllSuccess)
		assertFalse(empty.isAllFailed)
		assertTrue(empty.failures.isEmpty())
	}

	@Test
	fun testSuccess() {
		val result = CompositeResult.success()
		assertEquals(1, result.size)
		assertFalse(result.isEmpty)
		assertTrue(result.isAllSuccess)
		assertFalse(result.isAllFailed)
		assertTrue(result.failures.isEmpty())
	}

	@Test
	fun testFailure() {
		val error = IllegalStateException("boom")
		val result = CompositeResult.failure(error)
		assertEquals(1, result.size)
		assertFalse(result.isEmpty)
		assertFalse(result.isAllSuccess)
		assertTrue(result.isAllFailed)
		assertEquals(listOf(error), result.failures)
		assertSame(error, result.failures.first())
	}

	@Test
	fun testPlusResult() {
		val error = IllegalArgumentException()
		val result = CompositeResult.EMPTY + Result.success(1) + Result.failure<Int>(error)
		assertEquals(2, result.size)
		assertEquals(listOf(error), result.failures)
		assertFalse(result.isAllSuccess)
		assertFalse(result.isAllFailed)
	}

	@Test
	fun testPlusCompositeResult() {
		val combined = CompositeResult.success() + CompositeResult.failure(RuntimeException())
		assertEquals(2, combined.size)
		assertEquals(1, combined.failures.size)
		assertFalse(combined.isAllSuccess)
		assertFalse(combined.isAllFailed)
	}

	@Test
	fun testEqualsAndHashCode() {
		val a = CompositeResult.EMPTY + Result.success(1)
		val b = CompositeResult.success()
		assertEquals(a, b)
		assertEquals(a.hashCode(), b.hashCode())
		assertEquals(CompositeResult.EMPTY, CompositeResult.EMPTY + CompositeResult.EMPTY)
	}
}
