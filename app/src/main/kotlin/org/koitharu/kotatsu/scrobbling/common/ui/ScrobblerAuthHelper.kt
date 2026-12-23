package org.koitharu.kotatsu.scrobbling.common.ui

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import androidx.core.net.toUri
import org.koitharu.kotatsu.R
import org.koitharu.kotatsu.scrobbling.common.domain.ScrobblerRepositoryMap
import org.koitharu.kotatsu.scrobbling.common.domain.model.ScrobblerService
import org.koitharu.kotatsu.scrobbling.common.domain.model.ScrobblerUser
import org.koitharu.kotatsu.scrobbling.kitsu.ui.KitsuAuthActivity
import javax.inject.Inject

class ScrobblerAuthHelper @Inject constructor(
	private val repositoriesMap: ScrobblerRepositoryMap,
) {

	fun isConfigured(scrobbler: ScrobblerService) = repositoriesMap[scrobbler].isConfigured

	fun isAuthorized(scrobbler: ScrobblerService) = repositoriesMap[scrobbler].isAuthorized

	fun getCachedUser(scrobbler: ScrobblerService): ScrobblerUser? {
		return repositoriesMap[scrobbler].cachedUser
	}

	suspend fun getUser(scrobbler: ScrobblerService): ScrobblerUser {
		return repositoriesMap[scrobbler].loadUser()
	}

	@SuppressLint("UnsafeImplicitIntentLaunch")
	fun startAuth(context: Context, scrobbler: ScrobblerService): Result<Unit> {
		if (!isConfigured(scrobbler)) {
			return Result.failure(IllegalStateException(context.getString(R.string.not_available)))
		}
		return runCatching {
			if (scrobbler == ScrobblerService.KITSU) {
				launchKitsuAuth(context)
			} else {
				val repository = repositoriesMap[scrobbler]
				val intent = Intent(Intent.ACTION_VIEW)
				intent.data = repository.oauthUrl.toUri()
				context.startActivity(intent)
			}
		}
	}

	private fun launchKitsuAuth(context: Context) {
		context.startActivity(Intent(context, KitsuAuthActivity::class.java))
	}
}
