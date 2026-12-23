package org.koitharu.kotatsu.stats.domain

import androidx.annotation.StringRes
import org.koitharu.kotatsu.R
import java.time.LocalDate
import java.time.ZoneId

enum class StatsPeriod(
	@StringRes val titleResId: Int,
	val days: Int,
) {

	DAY(R.string.day, 1),
	WEEK(R.string.week, 7),
	MONTH(R.string.month, 30),
	MONTHS_3(R.string.three_months, 90),
	ALL(R.string.all_time, Int.MAX_VALUE);

	/**
	 * Start of the period as epoch millis, aligned to local calendar days.
	 * The current day is included, so [DAY] starts at midnight today.
	 */
	fun startTimestamp(zone: ZoneId = ZoneId.systemDefault()): Long {
		if (this == ALL) {
			return 0L
		}
		return LocalDate.now(zone)
			.minusDays(days - 1L)
			.atStartOfDay(zone)
			.toInstant()
			.toEpochMilli()
	}
}
