package org.koitharu.kotatsu.settings.sources.catalog

import androidx.annotation.WorkerThread
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.plus
import org.koitharu.kotatsu.R
import org.koitharu.kotatsu.core.prefs.AppSettings
import org.koitharu.kotatsu.core.prefs.observeAsFlow
import org.koitharu.kotatsu.core.ui.BaseViewModel
import org.koitharu.kotatsu.core.ui.util.ReversibleAction
import org.koitharu.kotatsu.core.util.ext.MutableEventFlow
import org.koitharu.kotatsu.core.util.ext.call
import org.koitharu.kotatsu.core.util.ext.mapSortedByCount
import org.koitharu.kotatsu.core.util.ext.toLocaleOrNull
import org.koitharu.kotatsu.explore.data.MangaSourcesRepository
import org.koitharu.kotatsu.explore.data.SourcesSortOrder
import org.koitharu.kotatsu.list.ui.model.EmptyHint
import org.koitharu.kotatsu.list.ui.model.ListModel
import org.koitharu.kotatsu.list.ui.model.LoadingState
import org.koitharu.kotatsu.parsers.model.ContentType
import org.koitharu.kotatsu.parsers.model.MangaParserSource
import org.koitharu.kotatsu.parsers.model.MangaSource
import java.util.EnumSet
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class SourcesCatalogViewModel @Inject constructor(
	private val repository: MangaSourcesRepository,
	private val settings: AppSettings,
) : BaseViewModel() {

	val onActionDone = MutableEventFlow<ReversibleAction>()
	val locales: Set<String?> = repository.allMangaSources.mapTo(HashSet<String?>()) { it.locale }.also {
		it.add(null)
	}

	private val searchQuery = MutableStateFlow<String?>(null)
	val appliedFilter = MutableStateFlow(
		SourcesCatalogFilter(
			types = emptySet(),
			locale = Locale.getDefault().language.takeIf { it in locales },
			isNewOnly = false,
		),
	)

	private val sourcesChanges = repository.observeAll().map { Unit }

	val hasNewSources = sourcesChanges
		.flatMapLatest { repository.observeHasNewSources() }
		.stateIn(viewModelScope + Dispatchers.Default, SharingStarted.Lazily, false)

	val contentTypes = MutableStateFlow<List<ContentType>>(emptyList())

	val content: StateFlow<List<ListModel>> = combine(
		searchQuery,
		appliedFilter,
		sourcesChanges,
		settings.observeAsFlow(AppSettings.KEY_SOURCES_ENABLED_ALL) { isAllSourcesEnabled },
		settings.observeAsFlow(AppSettings.KEY_DISABLE_NSFW) { isNsfwContentDisabled },
	) { query, filter, _, _, _ ->
		buildSourcesList(filter, query)
	}.stateIn(viewModelScope + Dispatchers.Default, SharingStarted.Eagerly, listOf(LoadingState))

	init {
		repository.clearNewSourcesBadge()
		launchJob(Dispatchers.Default) {
			contentTypes.value = getContentTypes(settings.isNsfwContentDisabled)
		}
	}

	fun performSearch(query: String?) {
		searchQuery.value = query?.trim()?.takeUnless { it.isEmpty() }
	}

	fun resetFilters() {
		searchQuery.value = null
		appliedFilter.value = SourcesCatalogFilter(
			types = emptySet(),
			locale = null,
			isNewOnly = false,
		)
	}

	fun setLocale(value: String?) {
		appliedFilter.value = appliedFilter.value.copy(locale = value)
	}

	fun addSource(source: MangaSource) {
		launchJob(Dispatchers.Default) {
			val rollback = repository.setSourcesEnabled(setOf(source), true)
			onActionDone.call(ReversibleAction(R.string.source_enabled, rollback))
		}
	}

	fun setContentType(value: ContentType, isAdd: Boolean) {
		val filter = appliedFilter.value
		val types = EnumSet.noneOf(ContentType::class.java)
		types.addAll(filter.types)
		if (isAdd) {
			types.add(value)
		} else {
			types.remove(value)
		}
		appliedFilter.value = filter.copy(types = types)
	}

	fun setNewOnly(value: Boolean) {
		appliedFilter.value = appliedFilter.value.copy(isNewOnly = value)
	}

	private suspend fun buildSourcesList(filter: SourcesCatalogFilter, query: String?): List<ListModel> {
		if (settings.isAllSourcesEnabled) {
			return listOf(
				EmptyHint(
					icon = R.drawable.ic_empty_feed,
					textPrimary = R.string.all_sources_enabled,
					textSecondary = R.string.no_manga_sources_catalog_text,
					actionStringRes = 0,
				),
			)
		}
		val sources = repository.queryParserSources(
			isDisabledOnly = true,
			isNewOnly = filter.isNewOnly,
			excludeBroken = false,
			types = filter.types,
			query = null, // filtered below to match locale and language as well
			locale = filter.locale,
			sortOrder = SourcesSortOrder.ALPHABETIC,
		)
		val result = if (query.isNullOrEmpty()) {
			sources
		} else {
			sources.filter { it.matchesQuery(query) }
		}
		return if (result.isEmpty()) {
			listOf(
				EmptyHint(
					icon = R.drawable.ic_empty_feed,
					textPrimary = if (query == null) R.string.no_manga_sources else R.string.nothing_found,
					textSecondary = if (query == null) {
						R.string.no_manga_sources_catalog_text
					} else {
						R.string.no_manga_sources_found
					},
					actionStringRes = if (query != null || filter.isActive) R.string.reset_filter else 0,
				),
			)
		} else {
			result.map {
				SourceCatalogItem.Source(source = it)
			}
		}
	}

	private fun MangaParserSource.matchesQuery(query: String): Boolean {
		if (title.contains(query, ignoreCase = true) || name.contains(query, ignoreCase = true)) {
			return true
		}
		val sourceLocale = locale.toLocaleOrNull() ?: return false
		return sourceLocale.language.contains(query, ignoreCase = true) ||
			sourceLocale.getDisplayLanguage(sourceLocale).contains(query, ignoreCase = true) ||
			sourceLocale.getDisplayLanguage(Locale.getDefault()).contains(query, ignoreCase = true)
	}

	@WorkerThread
	private fun getContentTypes(isNsfwDisabled: Boolean): List<ContentType> {
		val result = repository.allMangaSources.mapSortedByCount { it.contentType }
		return if (isNsfwDisabled) {
			result.filterNot { it == ContentType.HENTAI }
		} else {
			result
		}
	}
}
