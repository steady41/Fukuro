package org.koitharu.kotatsu.details.ui.model

import androidx.annotation.StringRes
import org.koitharu.kotatsu.R

/**
 * Quick filters for the chapter list. Every option is backed by a flag
 * that already exists on [ChapterListItem], so no extra DB queries are needed.
 */
enum class ChapterFilter(@StringRes val titleResId: Int) {
	UNREAD(R.string.unread),
	READ(R.string.read),
	DOWNLOADED(R.string.downloaded),
	BOOKMARKED(R.string.bookmarks),
}
