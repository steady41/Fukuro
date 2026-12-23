package org.koitharu.kotatsu.core.network.webview.adblock

import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrl
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class RulesListTest {

	@Test
	fun testEmptyList() {
		assertNull(rulesOf()[url("https://example.com/"), null])
	}

	@Test
	fun testCommentsAndMetadataAreIgnored() {
		val rules = rulesOf(
			"! Title: EasyList",
			"[Adblock Plus 2.0]",
		)
		assertNull(rules[url("https://example.com/"), null])
	}

	@Test
	fun testBlankLinesAreIgnored() {
		val rules = rulesOf(
			"",
			"   ",
			"\t",
		)
		assertNull(rules[url("https://example.com/"), null])
	}

	@Test
	fun testModifierOnlyLineIsIgnored() {
		val rules = rulesOf("\$third-party")
		assertNull(rules[url("https://example.com/"), url("https://other.org/")])
	}

	@Test
	fun testDomainRuleMatchesDomainAndSubdomains() {
		val rules = rulesOf("||example.com^")
		assertNotNull(rules[url("https://example.com/"), null])
		assertNotNull(rules[url("https://ads.example.com/banner.png"), null])
		assertNull(rules[url("https://example.org/"), null])
	}

	@Test
	fun testDomainRuleIsCaseInsensitive() {
		val rules = rulesOf("||Example.COM^")
		assertNotNull(rules[url("https://example.com/"), null])
	}

	@Test
	fun testDomainRuleForSubdomainMatches() {
		val rules = rulesOf("||ads.example.com^")
		assertNotNull(rules[url("https://ads.example.com/banner.png"), null])
		assertNull(rules[url("https://example.com/banner.png"), null])
	}

	@Test
	fun testDomainRuleWithPathMatches() {
		val rules = rulesOf("||example.com/ads^")
		assertNotNull(rules[url("https://example.com/ads/banner.png"), null])
		assertNotNull(rules[url("https://sub.example.com/ads/banner.png"), null])
		assertNull(rules[url("https://example.com/banner.png"), null])
	}

	@Test
	fun testExactUrlRule() {
		val rules = rulesOf("|https://example.com/ads")
		assertNotNull(rules[url("https://example.com/ads"), null])
		assertNull(rules[url("https://example.com/ads/banner"), null])
		assertNull(rules[url("https://example.com/"), null])
	}

	@Test
	fun testExactUrlRuleWithSeparator() {
		val rules = rulesOf("|https://example.com^")
		assertNotNull(rules[url("https://example.com/"), null])
		assertNull(rules[url("https://example.com/ads"), null])
	}

	@Test
	fun testInvalidExactUrlRuleDoesNotMatch() {
		val rules = rulesOf(
			"|not a url",
			"|https://example.com/ads|",
		)
		assertNull(rules[url("https://example.com/ads"), null])
	}

	@Test
	fun testFilterMatchingIsCaseInsensitive() {
		val rules = rulesOf("|https://example.com/Banner.js")
		assertNotNull(rules[url("https://example.com/Banner.js"), null])
		assertNotNull(rules[url("https://example.com/banner.js"), null])
		assertNull(rules[url("https://example.com/other.js"), null])
	}

	@Test
	fun testPathSuffixRule() {
		val rules = rulesOf("banner.js")
		assertNotNull(rules[url("https://example.com/ads/banner.js"), null])
		assertNull(rules[url("https://example.com/ads/banner.css"), null])
	}

	@Test
	fun testPathRuleIsCaseInsensitive() {
		val rules = rulesOf("banner.js")
		assertNotNull(rules[url("https://example.com/ads/Banner.JS"), null])
	}

	@Test
	fun testPathContainsRule() {
		val rules = rulesOf("/ads/*")
		assertNotNull(rules[url("https://example.com/ads/banner.png"), null])
		assertNull(rules[url("https://example.com/content/banner.png"), null])
	}

	@Test
	fun testWildcardInMiddleIsNotSupported() {
		val rules = rulesOf("/ads/*/banner")
		assertNull(rules[url("https://example.com/ads/123/banner"), null])
	}

	@Test
	fun testCosmeticRuleIsIgnored() {
		val rules = rulesOf("##.ad-banner")
		assertNull(rules[url("https://example.com/"), null])
	}

	@Test
	fun testElementHidingRulesAreIgnored() {
		val rules = rulesOf(
			"example.com##.ad-banner",
			"#@#.ad-banner",
		)
		assertNull(rules[url("https://example.com/"), null])
	}

	@Test
	fun testWhitelistOverridesBlockRule() {
		val rules = rulesOf(
			"||example.com^",
			"@@|https://example.com/allowed",
		)
		assertNotNull(rules[url("https://example.com/ads"), null])
		assertNull(rules[url("https://example.com/allowed"), null])
	}

	@Test
	fun testWhitelistDomainOverridesBlockRule() {
		val rules = rulesOf(
			"||example.com^",
			"@@||example.com^",
		)
		assertNull(rules[url("https://example.com/ads"), null])
	}

	@Test
	fun testWhitelistDomainMatchesSubdomains() {
		val rules = rulesOf(
			"||example.com^",
			"@@||ads.example.com^",
		)
		assertNotNull(rules[url("https://www.example.com/ads"), null])
		assertNull(rules[url("https://ads.example.com/banner"), null])
	}

	@Test
	fun testThirdPartyModifier() {
		val rules = rulesOf("||example.com^\$third-party")
		val request = url("https://example.com/ad.js")
		assertNotNull(rules[request, url("https://other.org/page")])
		assertNull(rules[request, url("https://sub.example.com/page")])
	}

	@Test
	fun testNegatedThirdPartyModifier() {
		val rules = rulesOf("||example.com^\$~third-party")
		val request = url("https://example.com/ad.js")
		assertNull(rules[request, url("https://other.org/page")])
		assertNotNull(rules[request, url("https://sub.example.com/page")])
	}

	@Test
	fun testUnknownModifiersAreIgnored() {
		val rules = rulesOf("||example.com^\$script,unknown")
		assertNotNull(rules[url("https://example.com/"), null])
	}

	@Test
	fun testDomainModifierIsNotApplied() {
		// Documents current behavior: domain= restrictions are accepted but not enforced
		val rules = rulesOf("||example.com^\$domain=foo.com")
		assertNotNull(rules[url("https://example.com/"), url("https://bar.com/")])
	}

	private fun rulesOf(vararg lines: String): RulesList {
		val rules = RulesList()
		lines.forEach(rules::add)
		rules.trimToSize()
		return rules
	}

	private fun url(value: String): HttpUrl = value.toHttpUrl()
}
