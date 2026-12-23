package org.koitharu.kotatsu.suggestions.ui

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.plus
import org.koitharu.kotatsu.R
import org.koitharu.kotatsu.core.parser.MangaDataRepository
import org.koitharu.kotatsu.core.prefs.AppSettings
import org.koitharu.kotatsu.core.prefs.observeAsFlow
import org.koitharu.kotatsu.core.util.ext.onFirst
import org.koitharu.kotatsu.list.domain.MangaListMapper
import org.koitharu.kotatsu.list.domain.QuickFilterListener
import org.koitharu.kotatsu.list.ui.MangaListViewModel
import org.koitharu.kotatsu.list.ui.model.EmptyState
import org.koitharu.kotatsu.list.ui.model.LoadingState
import org.koitharu.kotatsu.list.ui.model.toErrorState
import org.koitharu.kotatsu.suggestions.domain.SuggestionRepository
import org.koitharu.kotatsu.suggestions.domain.SuggestionsListQuickFilter
import javax.inject.Inject
import org.koitharu.kotatsu.local.data.LocalStorageChanges
import org.koitharu.kotatsu.local.domain.model.LocalManga
import kotlinx.coroutines.flow.SharedFlow

@HiltViewModel
class SuggestionsViewModel @Inject constructor(
	repository: SuggestionRepository,
	settings: AppSettings,
	private val mangaListMapper: MangaListMapper,
	private val quickFilter: SuggestionsListQuickFilter,
	private val suggestionsScheduler: SuggestionsWorker.Scheduler,
	mangaDataRepository: MangaDataRepository,
	@LocalStorageChanges localStorageChanges: SharedFlow<LocalManga?>,
) : MangaListViewModel(settings, mangaDataRepository, localStorageChanges), QuickFilterListener by quickFilter {

	override val listMode = settings.observeAsFlow(AppSettings.KEY_LIST_MODE_SUGGESTIONS) { suggestionsListMode }
		.stateIn(viewModelScope + Dispatchers.Default, SharingStarted.Eagerly, settings.suggestionsListMode)

	private val retryTrigger = MutableStateFlow(0)

	private val suggestionsEnabledFlow = settings.observeAsFlow(AppSettings.KEY_SUGGESTIONS) {
		isSuggestionsEnabled
	}

	override val content = retryTrigger.flatMapLatest {
		combine(
			quickFilter.appliedOptions.combineWithSettings().flatMapLatest { repository.observeAll(0, it) },
			quickFilter.appliedOptions,
			observeListModeWithTriggers(),
			suggestionsEnabledFlow,
		) { list, filters, mode, suggestionsEnabled ->
			when {
				list.isEmpty() -> if (filters.isEmpty()) {
					listOf(
						EmptyState(
							icon = R.drawable.ic_empty_common,
							textPrimary = R.string.nothing_found,
							textSecondary = R.string.text_suggestion_holder,
							actionStringRes = if (suggestionsEnabled) R.string.update else 0,
						),
					)
				} else {
					listOfNotNull(
						quickFilter.filterItem(filters),
						EmptyState(
							icon = R.drawable.ic_empty_common,
							textPrimary = R.string.nothing_found,
							textSecondary = R.string.text_empty_holder_secondary_filtered,
							actionStringRes = R.string.reset_filter,
						),
					)
				}

				else -> buildList(list.size + 1) {
					quickFilter.filterItem(filters)?.let(::add)
					mangaListMapper.toListModelList(this, list, mode)
				}
			}
		}.onStart {
			loadingCounter.increment()
		}.catch {
			emit(listOf(it.toErrorState(canRetry = true)))
		}.onFirst {
			loadingCounter.decrement()
		}
	}.stateIn(viewModelScope + Dispatchers.Default, SharingStarted.Eagerly, listOf(LoadingState))

	override fun onRefresh() = Unit

	override fun onRetry() {
		retryTrigger.update { it + 1 }
	}

	fun clearFiltersIfAny(): Boolean {
		if (quickFilter.appliedOptions.value.isEmpty()) {
			return false
		}
		quickFilter.clearFilter()
		return true
	}

	fun updateSuggestions() {
		launchJob(Dispatchers.Default) {
			suggestionsScheduler.startNow()
		}
	}
}
