package org.koitharu.kotatsu.backups.domain

import org.koitharu.kotatsu.backups.data.model.BackupIndex
import org.koitharu.kotatsu.core.db.DATABASE_VERSION

/**
 * Versioning rules for the JSON backup format.
 *
 * A backup is compatible when its version is between [LEGACY_VERSION] and [CURRENT_VERSION].
 * Backups created by a newer app (version greater than [CURRENT_VERSION]) may contain data
 * this app cannot handle, so restoring them is refused.
 */
object BackupFormat {

	/**
	 * Version written to every new backup. The backup is a JSON representation of the
	 * database, so it follows the database schema version.
	 */
	const val CURRENT_VERSION: Int = DATABASE_VERSION

	/** Version assumed for backups created before the version field existed. */
	const val LEGACY_VERSION: Int = 1

	fun versionOf(index: BackupIndex?): Int = index?.formatVersion ?: LEGACY_VERSION

	fun isSupported(version: Int): Boolean = version in LEGACY_VERSION..CURRENT_VERSION

	fun requireSupported(version: Int) {
		if (!isSupported(version)) {
			throw UnsupportedBackupVersionException(version, CURRENT_VERSION)
		}
	}
}
