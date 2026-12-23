package org.koitharu.kotatsu.core.os

import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.pm.PackageInfoCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import org.koitharu.kotatsu.BuildConfig
import org.koitharu.kotatsu.parsers.util.suspendlazy.suspendLazy
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppValidator @Inject constructor(
	@ApplicationContext private val context: Context,
) {
	@SuppressLint("InlinedApi")
	val isOriginalApp = suspendLazy(Dispatchers.Default) {
		when {
			BuildConfig.DEBUG -> true
			// No fingerprint configured: we cannot validate, so do not block updates
			BuildConfig.FUKURO_CERT_SHA256.isEmpty() -> true
			else -> isSignedWith(BuildConfig.FUKURO_CERT_SHA256)
		}
	}

	private fun isSignedWith(certSha256: String): Boolean = runCatching {
		val certificates = mapOf(certSha256.hexToByteArray() to PackageManager.CERT_INPUT_SHA256)
		PackageInfoCompat.hasSignatures(context.packageManager, context.packageName, certificates, false)
	}.getOrDefault(true) // Malformed fingerprint: treat as unknown rather than locking out updates
}
