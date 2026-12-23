package org.koitharu.kotatsu.settings.about.changelog

import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import org.koitharu.kotatsu.core.github.AppUpdateRepository
import org.koitharu.kotatsu.core.ui.BaseViewModel
import javax.inject.Inject

@HiltViewModel
class ChangelogViewModel @Inject constructor(
	private val appUpdateRepository: AppUpdateRepository,
) : BaseViewModel() {

	val changelog = MutableStateFlow<String?>(null)

	init {
		loadChangelog()
	}

	fun retry() {
		if (!isLoading.value) {
			loadChangelog()
		}
	}

	private fun loadChangelog() {
		launchLoadingJob(Dispatchers.Default, CoroutineStart.UNDISPATCHED) {
			val versions = appUpdateRepository.getAvailableVersions()
			changelog.value = versions.joinToString(separator = "\n\n\n") { version ->
				buildString {
					append("# ")
					append(version.name)
					append("\n\n")
					append(version.description.trim())
				}
			}
		}
	}
}
