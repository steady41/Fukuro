package org.koitharu.kotatsu.main.ui.shelf

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.plus
import org.koitharu.kotatsu.core.model.isNsfw
import org.koitharu.kotatsu.core.prefs.AppSettings
import org.koitharu.kotatsu.core.ui.BaseViewModel
import org.koitharu.kotatsu.core.util.ext.MutableEventFlow
import org.koitharu.kotatsu.core.util.ext.call
import org.koitharu.kotatsu.history.data.HistoryRepository
import org.koitharu.kotatsu.list.domain.ListSortOrder
import javax.inject.Inject

@HiltViewModel
class ContinueReadingViewModel @Inject constructor(
	historyRepository: HistoryRepository,
	settings: AppSettings,
) : BaseViewModel() {

	val onOpenReader = MutableEventFlow<ContinueReadingItem>()

	val items: StateFlow<List<ContinueReadingItem>> = combine(
		settings.observe(AppSettings.KEY_INCOGNITO_MODE, AppSettings.KEY_INCOGNITO_NSFW),
		historyRepository.observeAllWithHistory(
			order = ListSortOrder.LAST_READ,
			filterOptions = emptySet(),
			limit = MAX_ITEMS,
		),
	) { _, list ->
		if (settings.isIncognitoModeEnabled) {
			emptyList<ContinueReadingItem>()
		} else {
			list.asSequence()
				.filterNot { settings.isIncognitoModeEnabled(it.manga.isNsfw()) }
				.map { ContinueReadingItem(it.manga, it.history) }
				.toList()
		}
	}.distinctUntilChanged()
		.withErrorHandling()
		.stateIn(
			scope = viewModelScope + Dispatchers.Default,
			started = SharingStarted.WhileSubscribed(5_000),
			initialValue = emptyList(),
		)

	fun openReader(item: ContinueReadingItem) {
		onOpenReader.call(item)
	}

	companion object {

		private const val MAX_ITEMS = 10
	}
}
