package org.koitharu.kotatsu.core.network.webview.adblock

import org.junit.Assert.assertEquals
import org.junit.Test

class CSSRuleBuilderTest {

	@Test
	fun testEmptyBuilder() {
		assertEquals("<style></style>", CSSRuleBuilder().build())
	}

	@Test
	fun testSingleSelector() {
		val builder = CSSRuleBuilder()
		builder.add(".ad-banner")
		assertEquals("<style>.ad-banner{display: none !important;}</style>", builder.build())
	}

	@Test
	fun testSelectorsPreserveInsertionOrder() {
		val builder = CSSRuleBuilder()
		builder.add("#ad")
		builder.add(".banner")
		builder.add("div[data-ad]")
		assertEquals(
			"<style>#ad{display: none !important;}.banner{display: none !important;}" +
				"div[data-ad]{display: none !important;}</style>",
			builder.build(),
		)
	}

	@Test
	fun testDuplicateSelectorsAreIgnored() {
		val builder = CSSRuleBuilder()
		builder.add(".ad")
		builder.add(".ad")
		builder.add("#ad")
		assertEquals(
			"<style>.ad{display: none !important;}#ad{display: none !important;}</style>",
			builder.build(),
		)
	}
}
