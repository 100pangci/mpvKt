package live.mehiz.mpvkt.ui.player

import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.DocumentsContract
import android.provider.MediaStore
import androidx.core.net.toUri
import live.mehiz.mpvkt.ui.utils.canAccessAllFiles
import java.io.File

internal val mediaMimeTypes = setOf(
  "application/octet-stream",
  "application/x-matroska",
  "application/mp4",
  "application/ogg",
)

internal fun String?.isMediaMime(): Boolean {
  if (this == null) return false
  return startsWith("video/") || startsWith("audio/") || startsWith("image/") || startsWith("text/") ||
    this in mediaMimeTypes
}

/**
 * Resolves [Intent]s into something mpv can open: real paths, fd:// handles
 * or network uris. Stateless; the context is only used for content resolver
 * queries.
 */
internal class IntentResolver(private val context: Context) {

  fun getPlayableUri(intent: Intent): String? {
    val data = intent.data
    if (intent.action == Intent.ACTION_VIEW) return data?.resolvePlayableUri()
    val contentPath = data?.takeIf { it.scheme == "content" }?.resolvePlayableUri()
    return when (intent.action) {
      Intent.ACTION_SEND -> contentPath ?: resolveSharedUri(intent)
      else -> contentPath ?: intent.getStringExtra("uri")?.let {
        if (it.startsWith("content://")) it.toUri().resolvePlayableUri() else it
      }
    }
  }

  private fun resolveSharedUri(intent: Intent): String? {
    if (intent.hasExtra(Intent.EXTRA_STREAM)) {
      @Suppress("DEPRECATION")
      return intent.getParcelableExtra<Uri>(Intent.EXTRA_STREAM)?.resolvePlayableUri()
    }
    return intent.getStringExtra(Intent.EXTRA_TEXT)?.trim()?.toUri()
      ?.takeIf { it.isHierarchical && !it.isRelative }?.resolvePlayableUri()
  }

  private fun Uri.resolvePlayableUri(): String? {
    if (scheme != "content") return resolveUri(context)
    // mpv needs the video filename and parent directory to find sidecar subtitles.
    val localFile = if (context.canAccessAllFiles()) realVideoFileFromContentUri(this) else null
    return localFile?.absolutePath ?: openContentFd(context)
      ?: documentStoragePath(this)?.takeIf { it.isFile && it.canRead() }?.absolutePath
  }

  fun getFileName(intent: Intent): String {
    @Suppress("DEPRECATION")
    val stream = runCatching { intent.getParcelableExtra<Uri>(Intent.EXTRA_STREAM) }.getOrNull()
    val uri = chooseIntentMediaSource(
      intent.dataString,
      stream?.toString(),
      intent.getStringExtra(Intent.EXTRA_TEXT) ?: intent.getStringExtra("uri"),
    )?.toUri()
    if (uri?.scheme == "content") {
      uri.queryDisplayName(context)?.let { return it }
    }
    return uri?.lastPathSegment?.substringAfterLast("/") ?: uri?.path ?: ""
  }

  fun isSupportedPlayable(intent: Intent): Boolean {
    @Suppress("DEPRECATION")
    val dataUri = intent.data ?: intent.getParcelableExtra(Intent.EXTRA_STREAM)
    val mime = intent.type
      ?: dataUri?.let { uri -> runCatching { context.contentResolver.getType(uri) }.getOrNull() }
    val name = runCatching { getFileName(intent) }.getOrNull()
      ?: dataUri?.lastPathSegment
      ?: intent.getStringExtra("uri")?.substringBefore('?')?.substringAfterLast('/')
    val extension = name?.substringBefore('?')?.substringAfterLast('.')?.lowercase()
    if (!extension.isNullOrEmpty() && extension != name) {
      return extension in videoExtensions || extension in audioExtensions ||
        extension in imageExtensions || mime.isMediaMime()
    }
    return mime == null || mime.isMediaMime()
  }

  /**
   * Resolves a content URI to the real video file on disk: direct document
   * paths first, then the provider's DATA column (MediaStore uris from file
   * managers and gallery apps have no document path at all).
   */
  fun realVideoFileFromContentUri(uri: Uri?): File? {
    val source = uri?.takeIf { it.scheme == "content" && it.authority in LOCAL_STORAGE_PROVIDERS } ?: return null
    return documentStoragePath(source)?.takeIf { it.isFile && it.canRead() }
      ?: queryDataFile(source)
      ?: mediaStoreDataFile(source)
  }

  private fun mediaStoreDataFile(uri: Uri): File? {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q || !DocumentsContract.isDocumentUri(context, uri)) return null
    val mediaUri = runCatching {
      if (uri.authority == DOWNLOADS_DOCUMENTS_AUTHORITY) {
        // The Downloads picker uses msf:<id> for files indexed by MediaStore.
        val id = DocumentsContract.getDocumentId(uri)
        id.takeIf { it.startsWith("msf:") }?.removePrefix("msf:")?.toLongOrNull()
          ?.let { ContentUris.withAppendedId(MediaStore.Downloads.EXTERNAL_CONTENT_URI, it) }
      } else {
        MediaStore.getMediaUri(context, uri)
      }
    }.getOrNull()
    return mediaUri?.let(::queryDataFile)
  }

  private fun queryDataFile(uri: Uri): File? = runCatching {
    context.contentResolver.query(uri, arrayOf(MediaStore.MediaColumns.DATA), null, null)
      ?.use { cursor -> cursor.takeIf { it.moveToFirst() }?.getString(0) }
  }.getOrNull()?.let { File(it).takeIf { file -> file.isAbsolute && file.isFile && file.canRead() } }

  /** Maps known local document IDs even when the file is not yet readable. */
  fun documentStoragePath(uri: Uri?): File? {
    val id = uri?.let { runCatching { DocumentsContract.getDocumentId(it) }.getOrNull() } ?: return null
    return when (uri.authority) {
      "com.android.externalstorage.documents" -> externalStorageDocumentFile(id)
      DOWNLOADS_DOCUMENTS_AUTHORITY -> id.takeIf {
        it.startsWith("raw:/storage/") && ".." !in it.split('/')
      }
        ?.removePrefix("raw:")?.let(::File)
      else -> null
    }
  }

  private fun externalStorageDocumentFile(id: String): File? {
    val relative = id.substringAfter(':', "")
    val root = when (val volume = id.substringBefore(':')) {
      "primary" -> Environment.getExternalStorageDirectory()
      else -> volume.takeIf(STORAGE_VOLUME_ID::matches)?.let { File("/storage", it) }
    }
    return root?.let { File(it, relative) }?.takeIf {
      relative.isNotBlank() && !relative.startsWith('/') && ".." !in relative.split('/')
    }
  }

  private companion object {
    const val DOWNLOADS_DOCUMENTS_AUTHORITY = "com.android.providers.downloads.documents"
    val LOCAL_STORAGE_PROVIDERS = setOf(
      "media",
      "com.android.externalstorage.documents",
      DOWNLOADS_DOCUMENTS_AUTHORITY,
      "com.android.providers.media.documents",
    )
    val STORAGE_VOLUME_ID = Regex("[0-9A-Fa-f]{4}-[0-9A-Fa-f]{4}")
  }
}
