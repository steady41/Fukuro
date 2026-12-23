package org.koitharu.kotatsu.backups

import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.koitharu.kotatsu.backups.data.model.BackupIndex
import org.koitharu.kotatsu.backups.domain.BackupFormat
import org.koitharu.kotatsu.backups.domain.UnsupportedBackupVersionException

class BackupFormatTest {

	private val json = Json {
		ignoreUnknownKeys = true
		coerceInputValues = true
		encodeDefaults = true
	}

	@Test
	fun legacyIndexWithoutVersionIsTreatedAsV1() {
		val index = json.decodeFromString<BackupIndex>(
			"""{"app_id":"org.koitharu.kotatsu","app_version":1,"created_at":0}""",
		)
		assertEquals(BackupFormat.LEGACY_VERSION, index.formatVersion)
		assertEquals(1, index.formatVersion)
		assertTrue(BackupFormat.isSupported(BackupFormat.versionOf(index)))
	}

	@Test
	fun missingIndexIsTreatedAsLegacy() {
		assertEquals(BackupFormat.LEGACY_VERSION, BackupFormat.versionOf(null))
		assertTrue(BackupFormat.isSupported(BackupFormat.versionOf(null)))
	}

	@Test
	fun newBackupIsWrittenWithCurrentVersion() {
		val index = BackupIndex()
		assertEquals(BackupFormat.CURRENT_VERSION, index.formatVersion)
		val encoded = json.encodeToString(index)
		assertTrue(encoded.contains("\"format_version\":${BackupFormat.CURRENT_VERSION}"))
	}

	@Test
	fun sameAndOlderVersionsAreSupported() {
		for (version in 1..BackupFormat.CURRENT_VERSION) {
			assertTrue("version $version should be supported", BackupFormat.isSupported(version))
		}
	}

	@Test
	fun newerOrInvalidVersionsAreRejected() {
		assertFalse(BackupFormat.isSupported(BackupFormat.CURRENT_VERSION + 1))
		assertFalse(BackupFormat.isSupported(Int.MAX_VALUE))
		assertFalse(BackupFormat.isSupported(0))
		assertFalse(BackupFormat.isSupported(-1))
	}

	@Test
	fun indexFromNewerBackupIsRejected() {
		val index = json.decodeFromString<BackupIndex>(
			"""{"app_id":"org.koitharu.kotatsu","app_version":1,"created_at":0,"format_version":${BackupFormat.CURRENT_VERSION + 1}}""",
		)
		val version = BackupFormat.versionOf(index)
		assertFalse(BackupFormat.isSupported(version))
		assertThrows(UnsupportedBackupVersionException::class.java) {
			BackupFormat.requireSupported(version)
		}
	}

	@Test
	fun requireSupportedThrowsForNewerVersion() {
		val version = BackupFormat.CURRENT_VERSION + 1
		val error = assertThrows(UnsupportedBackupVersionException::class.java) {
			BackupFormat.requireSupported(version)
		}
		assertEquals(version, error.backupVersion)
		assertEquals(BackupFormat.CURRENT_VERSION, error.supportedVersion)
		assertTrue(error.message.orEmpty().contains(version.toString()))
	}

	@Test
	fun requireSupportedAcceptsLegacyVersion() {
		BackupFormat.requireSupported(BackupFormat.LEGACY_VERSION)
	}
}
