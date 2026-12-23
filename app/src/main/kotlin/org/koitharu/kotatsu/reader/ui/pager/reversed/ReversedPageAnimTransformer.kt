package org.koitharu.kotatsu.reader.ui.pager.reversed

import android.view.View
import androidx.viewpager2.widget.ViewPager2

class ReversedPageAnimTransformer : ViewPager2.PageTransformer {

	override fun transformPage(page: View, position: Float) = with(page) {
		translationX = -position * width
		pivotX = width.toFloat()
		pivotY = height / 2f
		cameraDistance = 20000f
		when {
			position < -1f || position > 1f -> {
				alpha = 0f
				rotationY = 0f
				translationZ = -1f
			}
			position <= 0f -> {
				alpha = 1f
				rotationY = 0f
				translationZ = 0f
			}
			position > 0f -> {
				// Never turn a page past 90 degrees, otherwise its mirrored back side becomes visible
				rotationY = (120f * position).coerceIn(0f, 90f)
				// Fade out the edge-on page to avoid a hairline artifact at the very end of the turn
				alpha = ((1f - position) * 4f).coerceIn(0f, 1f)
				translationZ = 2f
			}
		}
	}
}