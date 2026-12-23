package org.koitharu.kotatsu.settings.about

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.os.Environment
import androidx.core.net.toUri
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.isActive
import org.koitharu.kotatsu.R
import org.koitharu.kotatsu.core.github.AppUpdateRepository
import org.koitharu.kotatsu.core.ui.BaseViewModel
import org.koitharu.kotatsu.core.util.ext.MutableEventFlow
import org.koitharu.kotatsu.core.util.ext.call
import org.koitharu.kotatsu.core.util.ext.requireValue
import javax.inject.Inject

@HiltViewModel
class AppUpdateViewModel @Inject constructor(
	private val repository: AppUpdateRepository,
	@ApplicationContext context: Context,
) : BaseViewModel() {

	val nextVersion = repository.observeAvailableUpdate()
	val downloadProgress = MutableStateFlow(-1f)
	val downloadState = MutableStateFlow(DownloadManager.STATUS_PENDING)
	val installIntent = MutableStateFlow<Intent?>(null)
	val onDownloadDone = MutableEventFlow<Intent>()

	private val downloadManager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
	private val appName = context.getString(R.string.app_name)

	@Volatile
	private var downloadId: Long? = null

	init {
		if (nextVersion.value == null) {
			fetchUpdate()
		}
	}

	fun fetchUpdate() {
		if (isLoading.value) {
			return
		}
		launchLoadingJob(Dispatchers.Default, CoroutineStart.UNDISPATCHED) {
			repository.fetchUpdate()
		}
	}

	fun startDownload() {
		launchLoadingJob(Dispatchers.Default) {
			val version = nextVersion.requireValue()
			val url = version.apkUrl.toUri()
			val request = DownloadManager.Request(url)
				.setTitle("$appName v${version.name}")
				.setDestinationInExternalPublicDir(
					Environment.DIRECTORY_DOWNLOADS,
					url.lastPathSegment ?: "fukuro-${version.name}.apk",
				)
				.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
				.setMimeType("application/vnd.android.package-archive")
			downloadProgress.value = -1f
			downloadState.value = DownloadManager.STATUS_PENDING
			val id = downloadManager.enqueue(request)
			downloadId = id
			observeDownload(id)
		}
	}

	fun onDownloadComplete(intent: Intent) {
		launchLoadingJob(Dispatchers.Default) {
			val id = intent.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, 0L)
			if (id == 0L || id != downloadId) {
				return@launchLoadingJob
			}
			val uri = downloadManager.getUriForDownloadedFile(id)
			if (uri == null) {
				downloadState.value = DownloadManager.STATUS_FAILED
				return@launchLoadingJob
			}
			@Suppress("DEPRECATION")
			val installerIntent = Intent(Intent.ACTION_INSTALL_PACKAGE)
			installerIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
			installerIntent.setDataAndType(
				uri,
				downloadManager.getMimeTypeForDownloadedFile(id) ?: "application/vnd.android.package-archive",
			)
			installerIntent.putExtra(Intent.EXTRA_NOT_UNKNOWN_SOURCE, true)
			installIntent.value = installerIntent
			onDownloadDone.call(installerIntent)
		}
	}

	private suspend fun observeDownload(id: Long) {
		val query = DownloadManager.Query()
		query.setFilterById(id)
		var emptyChecks = 0
		while (currentCoroutineContext().isActive) {
			downloadManager.query(query).use { cursor ->
				if (cursor.moveToFirst()) {
					emptyChecks = 0
					val bytesDownloaded = cursor.getLong(
						cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR),
					)
					val bytesTotal = cursor.getLong(
						cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_TOTAL_SIZE_BYTES),
					)
					downloadProgress.value = if (bytesTotal > 0L) {
						(bytesDownloaded.toFloat() / bytesTotal).coerceIn(0f, 1f)
					} else {
						-1f
					}
					val state = cursor.getInt(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS))
					downloadState.value = state
					if (state == DownloadManager.STATUS_SUCCESSFUL) {
						downloadProgress.value = 1f
						return
					}
					if (state == DownloadManager.STATUS_FAILED) {
						return
					}
				} else if (++emptyChecks > 50) {
					// the download entry is gone, stop polling
					return
				}
			}
			delay(100)
		}
	}
}
