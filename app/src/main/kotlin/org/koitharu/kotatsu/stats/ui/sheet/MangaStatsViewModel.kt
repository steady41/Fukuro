package org.koitharu.kotatsu.stats.ui.sheet

import androidx.collection.MutableIntList
import androidx.collection.emptyIntList
import androidx.lifecycle.SavedStateHandle
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import org.koitharu.kotatsu.core.model.parcelable.ParcelableManga
import org.koitharu.kotatsu.core.nav.AppRouter
import org.koitharu.kotatsu.core.ui.BaseViewModel
import org.koitharu.kotatsu.core.ui.model.DateTimeAgo
import org.koitharu.kotatsu.core.util.ext.calculateTimeAgo
import org.koitharu.kotatsu.core.util.ext.require
import org.koitharu.kotatsu.stats.data.StatsRepository
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.TreeMap
import javax.inject.Inject

@HiltViewModel
class MangaStatsViewModel @Inject constructor(
	savedStateHandle: SavedStateHandle,
	private val repository: StatsRepository,
) : BaseViewModel() {

	val manga = savedStateHandle.require<ParcelableManga>(AppRouter.KEY_MANGA).manga

	val stats = MutableStateFlow(emptyIntList())
	val startDate = MutableStateFlow<DateTimeAgo?>(null)
	val totalPagesRead = MutableStateFlow(0)

	init {
		launchLoadingJob(Dispatchers.Default) {
			val timeline = repository.getMangaTimeline(manga.id)
			if (timeline.isEmpty()) {
				startDate.value = null
				stats.value = emptyIntList()
				totalPagesRead.value = 0
				return@launchLoadingJob
			}
			// Group by local calendar day instead of UTC day: TimeUnit.MILLISECONDS.toDays()
			// would attribute late-evening reading to the previous day in most time zones
			val zone = ZoneId.systemDefault()
			val pagesByDay = TreeMap<LocalDate, Int>()
			for ((timestamp, pages) in timeline) {
				val date = Instant.ofEpochMilli(timestamp).atZone(zone).toLocalDate()
				pagesByDay[date] = (pagesByDay[date] ?: 0) + pages
			}
			val today = LocalDate.now(zone)
			val lastEntryDay = pagesByDay.lastKey()
			val lastDay = if (lastEntryDay.isAfter(today)) lastEntryDay else today
			val res = MutableIntList(pagesByDay.size)
			var day = pagesByDay.firstKey()
			while (!day.isAfter(lastDay)) {
				res.add(pagesByDay[day] ?: 0)
				day = day.plusDays(1)
			}
			stats.value = res
			startDate.value = calculateTimeAgo(Instant.ofEpochMilli(timeline.firstKey()))
			totalPagesRead.value = timeline.values.sum()
		}
	}
}
