package org.koitharu.kotatsu.reader.ui.pager.standard

import android.view.View
import androidx.viewpager2.widget.ViewPager2

class PageAnimTransformer : ViewPager2.PageTransformer {

	override fun transformPage(page: View, position: Float) {
		if (page.width == 0 || page.height == 0) {
			return
		}
		with(page) {
			translationX = -position * width
			pivotX = 0f
			pivotY = height / 2f
			cameraDistance = 20000f
			when {
				position < -1f || position > 1f -> {
					alpha = 0f
					rotationY = 0f
					translationZ = -1f
				}

				position > 0f -> {
					alpha = 1f
					rotationY = 0f
					translationZ = 0f
				}

				else -> {
					// Never turn a page past 90 degrees, otherwise its mirrored back side becomes visible
					rotationY = (120f * position).coerceIn(-90f, 0f)
					// Fade out the edge-on page to avoid a hairline artifact at the very end of the turn
					alpha = ((position + 1f) * 4f).coerceIn(0f, 1f)
					translationZ = 2f
				}
			}
		}
	}
}
