package org.koitharu.kotatsu.core.network.webview.adblock


class CSSRuleBuilder {

	private val selectors = LinkedHashSet<String>()

	fun add(selector: String) {
		selectors.add(selector)
	}

	fun build() = buildString {
		append("<style>")
		for (selector in selectors) {
			append(selector)
			append("{display: none !important;}")
		}
		append("</style>")
	}
}
