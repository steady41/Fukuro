package org.koitharu.kotatsu.backups.domain

import java.io.IOException

class UnsupportedBackupVersionException(
	val backupVersion: Int,
	val supportedVersion: Int,
) : IOException(
	"Unsupported backup format version $backupVersion (this app supports up to $supportedVersion). Please update the app.",
)
