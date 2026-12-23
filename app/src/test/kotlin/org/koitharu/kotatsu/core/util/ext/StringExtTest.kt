package org.koitharu.kotatsu.core.util.ext

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.UUID

class StringExtTest {

	@Test
	fun testToUUIDOrNull() {
		val uuid = UUID.fromString("550e8400-e29b-41d4-a716-446655440000")
		assertEquals(uuid, uuid.toString().toUUIDOrNull())
	}

	@Test
	fun testIsHttpUrl() {
		assertTrue("https://example.com".isHttpUrl())
		assertTrue("http://example.com/path".isHttpUrl())
		assertTrue("HTTPS://example.com".isHttpUrl())
		assertFalse("ftp://example.com".isHttpUrl())
		assertFalse("example.com".isHttpUrl())
		assertFalse("".isHttpUrl())
	}

	@Test
	fun testSanitize() {
		assertEquals("abc", "abc\uFFFF\uFFF0".sanitize().toString())
		assertEquals("", "\uFFFF".sanitize().toString())
		assertTrue('\uFFFF'.isReplacement())
		assertFalse('a'.isReplacement())
	}

	@Test
	fun testTransliterate() {
		assertEquals("privet", "привет".transliterate(false))
		assertEquals("Privet", "Привет".transliterate(false))
		assertEquals("kotatsu", "kotatsu".transliterate(false))
	}

	@Test
	fun testToFileNameSafe() {
		assertEquals("My_Manga_Chapter_1", "My Manga: Chapter 1".toFileNameSafe())
		assertEquals("Privet_mir", "Привет мир".toFileNameSafe())
	}
}
