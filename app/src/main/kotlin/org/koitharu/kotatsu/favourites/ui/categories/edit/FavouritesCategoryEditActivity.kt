package org.koitharu.kotatsu.favourites.ui.categories.edit

import android.content.Context
import android.os.Bundle
import android.text.Editable
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Filter
import androidx.activity.OnBackPressedCallback
import androidx.activity.viewModels
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import dagger.hilt.android.AndroidEntryPoint
import org.koitharu.kotatsu.R
import org.koitharu.kotatsu.core.model.FavouriteCategory
import org.koitharu.kotatsu.core.ui.BaseActivity
import org.koitharu.kotatsu.core.ui.dialog.buildAlertDialog
import org.koitharu.kotatsu.core.ui.util.DefaultTextWatcher
import org.koitharu.kotatsu.core.util.ext.consumeAllSystemBarsInsets
import org.koitharu.kotatsu.core.util.ext.getDisplayMessage
import org.koitharu.kotatsu.core.util.ext.getSerializableCompat
import org.koitharu.kotatsu.core.util.ext.observe
import org.koitharu.kotatsu.core.util.ext.observeEvent
import org.koitharu.kotatsu.core.util.ext.setChecked
import org.koitharu.kotatsu.core.util.ext.sortedByOrdinal
import org.koitharu.kotatsu.core.util.ext.systemBarsInsets
import org.koitharu.kotatsu.databinding.ActivityCategoryEditBinding
import org.koitharu.kotatsu.list.domain.ListSortOrder

@AndroidEntryPoint
class FavouritesCategoryEditActivity :
	BaseActivity<ActivityCategoryEditBinding>(),
	AdapterView.OnItemClickListener,
	View.OnClickListener,
	DefaultTextWatcher {

	private val viewModel by viewModels<FavouritesCategoryEditViewModel>()
	private var selectedSortOrder: ListSortOrder? = null
	private val sortOrders = ListSortOrder.FAVORITES.sortedByOrdinal()

	private var originalTitle: String = ""
	private var originalSortOrder: ListSortOrder = ListSortOrder.NEWEST
	private var originalTrackerEnabled: Boolean = true
	private var originalShelfVisible: Boolean = true
	private var isDiscardDialogShown = false

	private val backCallback = object : OnBackPressedCallback(true) {
		override fun handleOnBackPressed() {
			if (hasUnsavedChanges()) {
				confirmDiscardChanges()
			} else {
				isEnabled = false
				onBackPressedDispatcher.onBackPressed()
			}
		}
	}

	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)
		setContentView(ActivityCategoryEditBinding.inflate(layoutInflater))
		setDisplayHomeAsUp(isEnabled = true, showUpAsClose = true)
		initSortSpinner()
		viewBinding.buttonDone.setOnClickListener(this)
		viewBinding.editName.addTextChangedListener(this)
		viewBinding.editName.setOnEditorActionListener { _, actionId, _ ->
			if (actionId == EditorInfo.IME_ACTION_DONE) {
				save()
				true
			} else {
				false
			}
		}
		afterTextChanged(viewBinding.editName.text)
		onBackPressedDispatcher.addCallback(this, backCallback)

		viewModel.onSaved.observeEvent(this) { finishAfterTransition() }
		viewModel.category.observe(this, ::onCategoryChanged)
		viewModel.isLoading.observe(this, ::onLoadingStateChanged)
		viewModel.onError.observeEvent(this, ::onError)
		viewModel.isTrackerEnabled.observe(this) {
			viewBinding.switchTracker.isVisible = it
		}
	}

	override fun onApplyWindowInsets(
		v: View,
		insets: WindowInsetsCompat
	): WindowInsetsCompat {
		val barsInsets = insets.systemBarsInsets
		viewBinding.root.setPadding(
			barsInsets.left,
			barsInsets.top,
			barsInsets.right,
			barsInsets.bottom,
		)
		return insets.consumeAllSystemBarsInsets()
	}

	override fun onSaveInstanceState(outState: Bundle) {
		super.onSaveInstanceState(outState)
		outState.putSerializable(KEY_SORT_ORDER, selectedSortOrder)
	}

	override fun onRestoreInstanceState(savedInstanceState: Bundle) {
		super.onRestoreInstanceState(savedInstanceState)
		savedInstanceState.getSerializableCompat<ListSortOrder>(KEY_SORT_ORDER)?.let {
			selectedSortOrder = it
		}
	}

	override fun onClick(v: View) {
		when (v.id) {
			R.id.button_done -> save()
		}
	}

	override fun dispatchNavigateUp() {
		if (hasUnsavedChanges()) {
			confirmDiscardChanges()
		} else {
			super.dispatchNavigateUp()
		}
	}

	override fun afterTextChanged(s: Editable?) {
		viewBinding.buttonDone.isEnabled = !s.isNullOrBlank() && !viewModel.isLoading.value
	}

	override fun onItemClick(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
		selectedSortOrder = sortOrders.getOrNull(position)
	}

	private fun onCategoryChanged(category: FavouriteCategory?) {
		setTitle(if (category == null) R.string.create_category else R.string.edit_category)
		originalTitle = category?.title.orEmpty()
		originalSortOrder = category?.order ?: ListSortOrder.NEWEST
		originalTrackerEnabled = category?.isTrackingEnabled != false
		originalShelfVisible = category?.isVisibleInLibrary != false
		if (selectedSortOrder != null) {
			return
		}
		viewBinding.editName.setText(category?.title)
		selectedSortOrder = category?.order
		val sortText = getString((category?.order ?: ListSortOrder.NEWEST).titleResId)
		viewBinding.editSort.setText(sortText, false)
		viewBinding.switchTracker.setChecked(category?.isTrackingEnabled != false, false)
		viewBinding.switchShelf.setChecked(category?.isVisibleInLibrary != false, false)
	}

	private fun save() {
		if (viewModel.isLoading.value) {
			return
		}
		val title = viewBinding.editName.text?.toString()?.trim().orEmpty()
		if (title.isEmpty()) {
			return
		}
		viewModel.save(
			title = title,
			sortOrder = getSelectedSortOrder(),
			isTrackerEnabled = viewBinding.switchTracker.isChecked,
			isVisibleOnShelf = viewBinding.switchShelf.isChecked,
		)
	}

	private fun hasUnsavedChanges(): Boolean {
		val title = viewBinding.editName.text?.toString()?.trim().orEmpty()
		return title != originalTitle ||
			getSelectedSortOrder() != originalSortOrder ||
			viewBinding.switchTracker.isChecked != originalTrackerEnabled ||
			viewBinding.switchShelf.isChecked != originalShelfVisible
	}

	private fun confirmDiscardChanges() {
		if (isDiscardDialogShown) {
			return
		}
		isDiscardDialogShown = true
		buildAlertDialog(this, isCentered = true) {
			setMessage(R.string.text_unsaved_changes_prompt)
			setNegativeButton(android.R.string.cancel, null)
			setNeutralButton(R.string.discard) { _, _ -> finishAfterTransition() }
			if (!viewBinding.editName.text.isNullOrBlank() && !viewModel.isLoading.value) {
				setPositiveButton(R.string.save) { _, _ -> save() }
			}
			setOnDismissListener { isDiscardDialogShown = false }
		}.show()
	}

	private fun onError(e: Throwable) {
		viewBinding.textViewError.text = e.getDisplayMessage(resources)
		viewBinding.textViewError.isVisible = true
	}

	private fun onLoadingStateChanged(isLoading: Boolean) {
		viewBinding.buttonDone.isEnabled = !isLoading && !viewBinding.editName.text.isNullOrBlank()
		viewBinding.editSort.isEnabled = !isLoading
		viewBinding.editName.isEnabled = !isLoading
		viewBinding.switchTracker.isEnabled = !isLoading
		viewBinding.switchShelf.isEnabled = !isLoading
		if (isLoading) {
			viewBinding.textViewError.isVisible = false
		}
	}

	private fun initSortSpinner() {
		val entries = sortOrders.map { getString(it.titleResId) }
		val adapter = SortAdapter(this, entries)
		viewBinding.editSort.setAdapter(adapter)
		viewBinding.editSort.onItemClickListener = this
	}

	private fun getSelectedSortOrder(): ListSortOrder {
		selectedSortOrder?.let { return it }
		val entries = sortOrders.map { getString(it.titleResId) }
		val index = entries.indexOf(viewBinding.editSort.text.toString())
		return sortOrders.getOrNull(index) ?: ListSortOrder.NEWEST
	}

	private class SortAdapter(
		context: Context,
		entries: List<String>,
	) : ArrayAdapter<String>(context, android.R.layout.simple_spinner_dropdown_item, entries) {

		override fun getFilter(): Filter = EmptyFilter

		private object EmptyFilter : Filter() {
			override fun performFiltering(constraint: CharSequence?) = FilterResults()
			override fun publishResults(constraint: CharSequence?, results: FilterResults?) = Unit
		}
	}

	companion object {

		const val NO_ID = -1L
		private const val KEY_SORT_ORDER = "sort"
	}
}
