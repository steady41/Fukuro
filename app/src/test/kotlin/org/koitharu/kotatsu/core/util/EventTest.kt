package org.koitharu.kotatsu.core.util

import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class EventTest {

	@Test
	fun testConsumeOnce() = runBlocking {
		val event = Event("payload")
		val collected = mutableListOf<String>()
		val collector = object : FlowCollector<String> {
			override suspend fun emit(value: String) {
				collected += value
			}
		}
		event.consume(collector)
		event.consume(collector)
		assertEquals(listOf("payload"), collected)
	}

	@Test
	fun testConsumedEventNotEqualToFresh() = runBlocking {
		val consumed = Event(42)
		val fresh = Event(42)
		assertEquals(consumed, fresh)
		consumed.consume(object : FlowCollector<Int> {
			override suspend fun emit(value: Int) = Unit
		})
		assertNotEquals(consumed, fresh)
	}

	@Test
	fun testEqualsAndHashCode() {
		assertEquals(Event(42), Event(42))
		assertEquals(Event(42).hashCode(), Event(42).hashCode())
		assertNotEquals(Event(42), Event(43))
		assertNotEquals(Event(42), Event("42"))
	}

	@Test
	fun testToString() {
		assertEquals("Event(data=42, isConsumed=false)", Event(42).toString())
	}
}
