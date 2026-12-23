package org.koitharu.kotatsu.reader.ui

import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import androidx.core.view.MenuProvider
import org.koitharu.kotatsu.R
import org.koitharu.kotatsu.reader.ui.ReaderControlDelegate.OnInteractionListener

class ReaderMenuProvider(
	private val viewModel: ReaderViewModel,
	private val listener: OnInteractionListener,
) : MenuProvider {

	override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
		menuInflater.inflate(R.menu.opt_reader, menu)
		// onPrepareMenu is not called for a menu hosted in a Toolbar on creation
		onPrepareMenu(menu)
	}

	override fun onPrepareMenu(menu: Menu) {
		super.onPrepareMenu(menu)
		menu.findItem(R.id.action_reader_bookmark)?.apply {
			val isBookmarkAdded = viewModel.isBookmarkAdded.value
			setIcon(
				if (isBookmarkAdded) R.drawable.ic_bookmark_added else R.drawable.ic_bookmark,
			)
			setTitle(
				if (isBookmarkAdded) R.string.bookmark_remove else R.string.bookmark_add,
			)
			isEnabled = viewModel.content.value.pages.isNotEmpty()
		}
	}

	override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
		return when (menuItem.itemId) {
			R.id.action_reader_bookmark -> {
				listener.onBookmarkClick()
				true
			}

			R.id.action_reader_pages -> {
				listener.openPagesSheet()
				true
			}

			R.id.action_reader_save_page -> {
				listener.onSavePageClick()
				true
			}

			R.id.action_reader_rotation -> {
				listener.toggleScreenOrientation()
				true
			}

			R.id.action_reader_timer -> {
				listener.onScrollTimerClick(isLongClick = false)
				true
			}

			R.id.action_reader_settings -> {
				listener.openMenu()
				true
			}

			R.id.action_info -> true // TODO
			else -> false
		}
	}
}
