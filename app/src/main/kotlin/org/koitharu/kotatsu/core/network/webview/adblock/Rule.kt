package org.koitharu.kotatsu.core.network.webview.adblock

import okhttp3.HttpUrl

sealed interface Rule {

	operator fun invoke(url: HttpUrl, baseUrl: HttpUrl?): Boolean

	data class Domain(private val domain: String, private val path: String? = null) : Rule {

		override fun invoke(url: HttpUrl, baseUrl: HttpUrl?): Boolean {
			val host = url.host
			if (host != domain && !host.endsWith(".$domain")) {
				return false
			}
			if (path == null) {
				return true
			}
			val urlPath = url.encodedPath
			return urlPath.startsWith(path, ignoreCase = true) || urlPath.endsWith(path, ignoreCase = true)
		}
	}

	data class ExactUrl(private val url: HttpUrl) : Rule {

		override operator fun invoke(url: HttpUrl, baseUrl: HttpUrl?): Boolean =
			url.toString().equals(this.url.toString(), ignoreCase = true)
	}

	data class Path(private val path: String, private val contains: Boolean) : Rule {

		override fun invoke(url: HttpUrl, baseUrl: HttpUrl?): Boolean {
			val fullPath = url.host + "/" + url.encodedPath
			return if (contains) {
				fullPath.contains(path, ignoreCase = true)
			} else {
				fullPath.endsWith(path, ignoreCase = true)
			}
		}
	}

	data class WithModifiers(
		private val baseRule: Rule,
		private val script: Boolean?,
		private val thirdParty: Boolean?,
		private val domains: Set<String>?,
		private val domainsNot: Set<String>?,
	) : Rule {

		override fun invoke(url: HttpUrl, baseUrl: HttpUrl?): Boolean {
			if (!baseRule.invoke(url, baseUrl)) {
				return false
			}
			if (baseUrl == null) {
				return true
			}
			thirdParty?.let {
				val isThirdPartyRequest = url.registrableDomain() != baseUrl.registrableDomain()
				if (isThirdPartyRequest != it) {
					return false
				}
			}
			// TODO check other modifiers
			return true
		}
	}
}

private fun HttpUrl.registrableDomain(): String =
	runCatching { topPrivateDomain() }.getOrNull() ?: host
