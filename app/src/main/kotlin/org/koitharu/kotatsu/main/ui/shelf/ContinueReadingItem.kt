package org.koitharu.kotatsu.main.ui.shelf

import org.koitharu.kotatsu.core.model.MangaHistory
import org.koitharu.kotatsu.parsers.model.Manga

data class ContinueReadingItem(
	val manga: Manga,
	val history: MangaHistory,
) {

	val id: Long
		get() = manga.id

	val percent: Float
		get() = history.percent.coerceIn(0f, 1f)
}
