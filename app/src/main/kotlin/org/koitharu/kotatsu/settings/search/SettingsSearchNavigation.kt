package org.koitharu.kotatsu.settings.search

import android.annotation.SuppressLint
import android.view.View
import androidx.preference.Preference
import androidx.preference.PreferenceFragmentCompat
import androidx.preference.PreferenceGroupAdapter
import androidx.recyclerview.widget.RecyclerView
import org.koitharu.kotatsu.core.util.ext.getThemeDrawable
import com.google.android.material.R as materialR

/**
 * Scrolls to the preference with the given [key] and briefly highlights it.
 *
 * Used after navigating from a settings search result. The preference list is laid out
 * asynchronously, so both the scroll and the highlight are posted to the next frames.
 */
@SuppressLint("RestrictedApi")
fun PreferenceFragmentCompat.scrollToAndHighlightPreference(key: String) {
	val preference = findPreference<Preference>(key) ?: return
	scrollToPreference(preference)
	val recyclerView = listView
	recyclerView.post {
		val position = (recyclerView.adapter as? PreferenceGroupAdapter)
			?.getPreferenceAdapterPosition(preference)
			?: RecyclerView.NO_POSITION
		if (position == RecyclerView.NO_POSITION) {
			return@post
		}
		recyclerView.scrollToPosition(position)
		recyclerView.post {
			recyclerView.findViewHolderForAdapterPosition(position)
				?.itemView
				?.flashHighlight()
		}
	}
}

private fun View.flashHighlight() {
	val highlight = context.getThemeDrawable(materialR.attr.colorTertiaryContainer) ?: return
	val original = background
	background = highlight
	postDelayed({
		if (background === highlight) {
			background = original
		}
	}, HIGHLIGHT_DURATION_MS)
}

private const val HIGHLIGHT_DURATION_MS = 1500L
