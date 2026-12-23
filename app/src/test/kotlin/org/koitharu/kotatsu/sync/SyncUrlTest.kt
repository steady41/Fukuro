package org.koitharu.kotatsu.sync

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.koitharu.kotatsu.sync.domain.SyncUrl

class SyncUrlTest {

	@Test
	fun testBlankBaseUrl() {
		assertNull(SyncUrl.resourceUrl("", "favourites"))
		assertNull(SyncUrl.resourceUrl("   ", "history"))
	}

	@Test
	fun testInvalidBaseUrl() {
		assertNull(SyncUrl.resourceUrl("not an url", "favourites"))
		assertNull(SyncUrl.resourceUrl("ftp://example.com", "favourites"))
		assertNull(SyncUrl.resourceUrl("http://", "favourites"))
	}

	@Test
	fun testValidBaseUrl() {
		assertEquals(
			"https://example.com/resource/favourites",
			SyncUrl.resourceUrl("https://example.com", "favourites"),
		)
		assertEquals(
			"https://example.com/sync/resource/history",
			SyncUrl.resourceUrl("https://example.com/sync/", "history"),
		)
	}
}
