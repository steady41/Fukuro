package org.koitharu.kotatsu.main.ui.shelf

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import org.koitharu.kotatsu.R
import org.koitharu.kotatsu.databinding.ItemContinueReadingBinding
import org.koitharu.kotatsu.list.domain.ReadingProgress
import kotlin.math.roundToInt

class ContinueReadingAdapter(
	private val onClick: (ContinueReadingItem, View) -> Unit,
) : ListAdapter<ContinueReadingItem, ContinueReadingAdapter.Holder>(DiffCallback) {

	override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
		val binding = ItemContinueReadingBinding.inflate(
			LayoutInflater.from(parent.context),
			parent,
			false,
		)
		return Holder(binding, onClick)
	}

	override fun onBindViewHolder(holder: Holder, position: Int) {
		holder.bind(getItem(position))
	}

	class Holder(
		private val binding: ItemContinueReadingBinding,
		private val onClick: (ContinueReadingItem, View) -> Unit,
	) : RecyclerView.ViewHolder(binding.root) {

		private var item: ContinueReadingItem? = null

		init {
			binding.root.setOnClickListener {
				item?.let { onClick(it, binding.root) }
			}
		}

		fun bind(value: ContinueReadingItem) {
			item = value
			val context = binding.root.context
			binding.imageViewCover.setImageAsync(value.manga.coverUrl, value.manga)
			binding.textViewTitle.text = value.manga.title
			binding.textViewProgress.text = context.getProgressText(value)
			binding.progressIndicator.setProgressCompat((value.percent * 100).roundToInt(), false)
		}

		private fun Context.getProgressText(value: ContinueReadingItem): CharSequence {
			val chaptersCount = value.history.chaptersCount
			if (chaptersCount <= 0) {
				return getString(R.string.percent_string_pattern, ReadingProgress.percentToString(value.percent))
			}
			val chapter = if (ReadingProgress.isCompleted(value.percent)) {
				chaptersCount
			} else {
				(chaptersCount * value.percent).toInt().coerceIn(0, chaptersCount - 1) + 1
			}
			return getString(R.string.chapter_d_of_d, chapter, chaptersCount)
		}
	}

	private object DiffCallback : DiffUtil.ItemCallback<ContinueReadingItem>() {

		override fun areItemsTheSame(oldItem: ContinueReadingItem, newItem: ContinueReadingItem): Boolean {
			return oldItem.id == newItem.id
		}

		override fun areContentsTheSame(oldItem: ContinueReadingItem, newItem: ContinueReadingItem): Boolean {
			return oldItem == newItem
		}
	}
}
