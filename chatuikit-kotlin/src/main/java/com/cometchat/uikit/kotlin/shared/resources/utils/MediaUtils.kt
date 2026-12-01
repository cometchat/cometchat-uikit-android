package com.cometchat.uikit.kotlin.shared.resources.utils

import android.content.ComponentName
import android.content.ContentResolver
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.database.Cursor
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.Parcelable
import android.provider.DocumentsContract
import android.provider.MediaStore
import android.provider.OpenableColumns
import android.view.View
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import com.cometchat.uikit.core.utils.CometChatLogger
import com.cometchat.uikit.kotlin.R
import com.cometchat.uikit.kotlin.presentation.shared.snackbar.showKitSnackbar
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Utility object for media-related operations including creating intents for
 * camera, file pickers, and handling file URIs.
 */
public object MediaUtils {
    
    private const val TAG = "MediaUtils"
    
    /**
     * Stores the path of the captured image from camera.
     * Used to retrieve the file after camera capture completes.
     */
    @JvmStatic
    public var pictureImagePath: String? = null
        private set
    
    /**
     * Stores the URI of the captured image (for Android 10+).
     */
    @JvmStatic
    public var uri: Uri? = null
        private set
    
    /**
     * Creates an intent to open the device camera for capturing a photo.
     * 
     * @param context The context to use for creating the intent
     * @return Intent configured to launch the camera
     */
    @JvmStatic
    public fun openCamera(context: Context): Intent {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val imageFileName = "$timeStamp.jpg"
        val storageDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)
        pictureImagePath = "${storageDir.absolutePath}/$imageFileName"
        val file = File(pictureImagePath!!)
        
        var outputFileUri: Uri?
        
        // Use the app's package name for FileProvider authority
        val authority = context.cometchatFileProviderAuthority
        outputFileUri = FileProvider.getUriForFile(context, authority, file)
        
        if (Build.VERSION.SDK_INT >= 29) {
            val resolver: ContentResolver = context.contentResolver
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, timeStamp)
                put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
                put(MediaStore.MediaColumns.RELATIVE_PATH, "DCIM")
            }
            outputFileUri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
            uri = outputFileUri
        } else if (Build.VERSION.SDK_INT <= 23) {
            outputFileUri = Uri.fromFile(file)
            uri = outputFileUri
        }
        
        return Intent(MediaStore.ACTION_IMAGE_CAPTURE).apply {
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            putExtra(MediaStore.EXTRA_OUTPUT, outputFileUri)
        }
    }
    
    /**
     * Creates a capped visual-media picker intent — the Views counterpart of the Compose UIKit's
     * `MediaSelectionUtils` contract, built from the same AndroidX
     * [ActivityResultContracts.PickMultipleVisualMedia] so both UIKits behave identically: the
     * system photo picker physically limits the selection to [remaining] items, with AndroidX's
     * own fallbacks on devices without the photo picker.
     *
     * The contract requires a cap > 1 and the picker rejects values above the system limit, so a
     * remaining count of 1 still opens with limit 2 — the caller's staging guard trims the extra.
     *
     * @param context Context used to build the intent.
     * @param mimeType `image/…` for the image picker, `video/…` for the video picker.
     * @param remaining Selection cap — typically the tray's remaining attachment slots.
     */
    @JvmStatic
    public fun openVisualMediaPicker(context: Context, mimeType: String, remaining: Int): Intent {
        val systemMax = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            MediaStore.getPickImagesMaxLimit()
        } else {
            Int.MAX_VALUE
        }
        val mediaType = if (mimeType.startsWith("video")) {
            ActivityResultContracts.PickVisualMedia.VideoOnly
        } else {
            ActivityResultContracts.PickVisualMedia.ImageOnly
        }
        return ActivityResultContracts.PickMultipleVisualMedia(remaining.coerceIn(2, systemMax))
            .createIntent(context, PickVisualMediaRequest(mediaType))
    }

    /**
     * Image picker for the composer: multi-attachment mode opens the capped visual-media picker
     * ([openVisualMediaPicker], selection limited to [maxSelection]); otherwise the legacy
     * single-pick gallery intent.
     */
    @JvmStatic
    public fun openImagePicker(context: Context, allowMultiple: Boolean, maxSelection: Int): Intent =
        if (allowMultiple) openVisualMediaPicker(context, "image/*", maxSelection)
        else openImagePicker()

    /**
     * Video picker for the composer: multi-attachment mode opens the capped visual-media picker
     * ([openVisualMediaPicker], selection limited to [maxSelection]); otherwise the legacy
     * single-pick intent.
     */
    @JvmStatic
    public fun openVideoPicker(context: Context, allowMultiple: Boolean, maxSelection: Int): Intent =
        if (allowMultiple) openVisualMediaPicker(context, "video/*", maxSelection)
        else openVideoPicker()

    /**
     * Audio picker for the composer. The documents/audio picker UI can't be capped, so
     * [allowMultiple] only toggles multi-select — the caller's staging guard trims any
     * over-selection. The flag must ride the underlying ACTION_GET_CONTENT intent(s), not the
     * chooser wrapper (the chooser ignores extras that aren't its own).
     */
    @JvmStatic
    public fun openAudioPicker(context: Context, allowMultiple: Boolean): Intent =
        buildAudioPicker(context, allowMultiple)

    /**
     * File picker for the composer. The documents picker UI can't be capped, so [allowMultiple]
     * only toggles multi-select — the caller's staging guard trims any over-selection.
     */
    @JvmStatic
    public fun openFilePicker(allowMultiple: Boolean): Intent =
        openFilePicker().apply {
            if (allowMultiple) putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
        }

    /**
     * Creates an intent to open the image picker/gallery.
     *
     * @return Intent configured to pick images
     */
    @JvmStatic
    public fun openImagePicker(): Intent {
        return Intent(Intent.ACTION_GET_CONTENT).apply {
            type = "image/*"
            putExtra(Intent.EXTRA_ALLOW_MULTIPLE, false)
        }
    }
    
    /**
     * Creates an intent to open the video picker.
     * 
     * @return Intent configured to pick videos
     */
    @JvmStatic
    public fun openVideoPicker(): Intent {
        return Intent(Intent.ACTION_GET_CONTENT).apply {
            type = "video/*"
            putExtra(Intent.EXTRA_ALLOW_MULTIPLE, false)
        }
    }
    
    /**
     * Creates an intent to open the audio picker.
     * 
     * @param context The context to use for creating the intent
     * @return Intent configured to pick audio files
     */
    @JvmStatic
    public fun openAudioPicker(context: Context): Intent = buildAudioPicker(context, allowMultiple = false)

    private fun buildAudioPicker(context: Context, allowMultiple: Boolean): Intent {
        val allIntents = mutableListOf<Intent>()
        val packageManager = context.packageManager

        // The per-app clones below copy this intent, so the multi-select extra rides along.
        val audioIntent = Intent(Intent.ACTION_GET_CONTENT).apply {
            type = "audio/*"
            if (allowMultiple) putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
        }

        val listGallery = packageManager.queryIntentActivities(audioIntent, 0)
        for (res in listGallery) {
            val intent = Intent(audioIntent).apply {
                component = ComponentName(res.activityInfo.packageName, res.activityInfo.name)
                setPackage(res.activityInfo.packageName)
            }
            allIntents.add(intent)
        }
        
        if (allIntents.isEmpty()) {
            return audioIntent
        }
        
        var mainIntent = allIntents.last()
        for (intent in allIntents) {
            intent.component?.let { component ->
                if (component.className == "com.android.documentsui.DocumentsActivity") {
                    mainIntent = intent
                }
            }
        }
        allIntents.remove(mainIntent)
        
        return Intent.createChooser(mainIntent, "Select source").apply {
            putExtra(Intent.EXTRA_INITIAL_INTENTS, allIntents.toTypedArray<Parcelable>())
        }
    }
    
    /**
     * Creates an intent to open the file/document picker.
     * 
     * @return Intent configured to pick files
     */
    @JvmStatic
    public fun openFilePicker(): Intent {
        return Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
        }
    }
    
    /**
     * Handles the camera result and returns the captured image path.
     * 
     * @return The path to the captured image file
     */
    @JvmStatic
    public fun handleCameraImage(): String? {
        return pictureImagePath
    }
    
    /**
     * Gets the real file path from a URI.
     * 
     * @param context The context to use
     * @param fileUri The URI to resolve
     * @param isThirdParty Whether the URI is from a third-party app
     * @return The File object for the URI
     */
    @JvmStatic
    public fun getRealPath(context: Context, fileUri: Uri, isThirdParty: Boolean = false): File? {
        return when {
            isGoogleDrive(fileUri) || isThirdParty -> downloadFile(context, fileUri)
            Build.VERSION.SDK_INT < 28 -> {
                val path = getRealPathFromURI(context, fileUri)
                path?.let { File(it) }
            }
            else -> {
                val path = getFilePathForN(fileUri, context)
                path?.let { File(it) }
            }
        }
    }
    
    /**
     * Downloads a file from a URI to the cache directory.
     */
    private fun downloadFile(context: Context, imageUri: Uri?): File? {
        if (imageUri == null) return null
        
        return try {
            val fileName = getFileName(context, imageUri)
            val file = File(context.cacheDir, fileName)
            
            context.contentResolver.openInputStream(imageUri)?.use { inputStream ->
                FileOutputStream(file).use { output ->
                    val buffer = ByteArray(4 * 1024)
                    var read: Int
                    while (inputStream.read(buffer).also { read = it } != -1) {
                        output.write(buffer, 0, read)
                    }
                    output.flush()
                }
            }
            file
        } catch (e: Exception) {
            CometChatLogger.e(TAG, "Error downloading file: ${e.message}")
            null
        }
    }
    
    /**
     * Gets the file name from a URI.
     */
    @JvmStatic
    public fun getFileName(context: Context, uri: Uri): String {
        var result: String? = null
        if (uri.scheme == "content") {
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (index >= 0) {
                        result = cursor.getString(index)
                    }
                }
            }
        }
        if (result == null) {
            result = uri.path
            val cut = result?.lastIndexOf('/') ?: -1
            if (cut != -1) {
                result = result?.substring(cut + 1)
            }
        }
        return result ?: "unknown_file"
    }
    
    private fun getFilePathForN(uri: Uri, context: Context): String? {
        return try {
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                if (!cursor.moveToFirst()) return null
                
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (nameIndex == -1) return null
                
                val name = cursor.getString(nameIndex)
                val file = File(context.filesDir, name)
                
                context.contentResolver.openInputStream(uri)?.use { inputStream ->
                    FileOutputStream(file).use { outputStream ->
                        val buffer = ByteArray(1024 * 1024)
                        var bytesRead: Int
                        while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                            outputStream.write(buffer, 0, bytesRead)
                        }
                    }
                }
                file.path
            }
        } catch (e: Exception) {
            CometChatLogger.e(TAG, e.toString())
            null
        }
    }
    
    private fun getRealPathFromURI(context: Context, uri: Uri): String? {
        // DocumentProvider
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT && DocumentsContract.isDocumentUri(context, uri)) {
            when {
                isExternalStorageDocument(uri) -> {
                    val docId = DocumentsContract.getDocumentId(uri)
                    val split = docId.split(":")
                    val type = split[0]
                    if ("primary".equals(type, ignoreCase = true)) {
                        return "${Environment.getExternalStorageDirectory()}/${split[1]}"
                    }
                }
                isDownloadsDocument(uri) -> {
                    var id = DocumentsContract.getDocumentId(uri)
                    if (id.startsWith("raw:")) {
                        return id.substring(4)
                    }
                    if (id.startsWith("msf:")) {
                        id = id.substring(4)
                    }
                    // Try content URI
                    val contentUriPrefixes = arrayOf(
                        "content://downloads/public_downloads",
                        "content://downloads/my_downloads"
                    )
                    for (prefix in contentUriPrefixes) {
                        try {
                            val contentUri = android.content.ContentUris.withAppendedId(
                                Uri.parse(prefix),
                                id.toLong()
                            )
                            val path = getDataColumn(context, contentUri, null, null)
                            if (path != null) return path
                        } catch (e: Exception) {
                            // Continue to next prefix
                        }
                    }
                }
                isMediaDocument(uri) -> {
                    val docId = DocumentsContract.getDocumentId(uri)
                    val split = docId.split(":")
                    val type = split[0]
                    val contentUri = when (type) {
                        "image" -> MediaStore.Images.Media.EXTERNAL_CONTENT_URI
                        "video" -> MediaStore.Video.Media.EXTERNAL_CONTENT_URI
                        "audio" -> MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
                        else -> null
                    }
                    contentUri?.let {
                        val selection = MediaStore.Images.Media._ID + "=?"
                        val selectionArgs = arrayOf(split[1])
                        return getDataColumn(context, it, selection, selectionArgs)
                    }
                }
            }
        } else if ("content".equals(uri.scheme, ignoreCase = true)) {
            if (isGooglePhotosUri(uri)) return uri.lastPathSegment
            return getDataColumn(context, uri, null, null)
        } else if ("file".equals(uri.scheme, ignoreCase = true)) {
            return uri.path
        }
        return null
    }
    
    private fun getDataColumn(
        context: Context,
        uri: Uri,
        selection: String?,
        selectionArgs: Array<String>?
    ): String? {
        val column = "_data"
        val projection = arrayOf(column)
        
        return try {
            context.contentResolver.query(uri, projection, selection, selectionArgs, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val index = cursor.getColumnIndexOrThrow(column)
                    cursor.getString(index)
                } else null
            }
        } catch (e: Exception) {
            null
        }
    }
    
    private fun isExternalStorageDocument(uri: Uri): Boolean {
        return "com.android.externalstorage.documents" == uri.authority
    }
    
    private fun isGoogleDrive(uri: Uri): Boolean {
        return uri.authority?.contains("com.google.android.apps.docs.storage") == true
    }
    
    private fun isDownloadsDocument(uri: Uri): Boolean {
        return "com.android.providers.downloads.documents" == uri.authority
    }
    
    private fun isMediaDocument(uri: Uri): Boolean {
        return "com.android.providers.media.documents" == uri.authority
    }
    
    private fun isGooglePhotosUri(uri: Uri): Boolean {
        return "com.google.android.apps.photos.content" == uri.authority
    }
    
    /**
     * Opens a file using the appropriate application.
     *
     * @param context The context to use
     * @param file The file to open
     */
    @JvmStatic
    public fun openFile(context: Context, file: File) {
        try {
            val authority = context.cometchatFileProviderAuthority
            val uri = FileProvider.getUriForFile(context, authority, file)
            val mimeType = context.contentResolver.getType(uri) 
                ?: getMimeType(file.name)
            
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, mimeType)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            CometChatLogger.e(TAG, "Error opening file: ${e.message}")
        }
    }
    
    /**
     * Opens media in an appropriate player application.
     *
     * @param context The context to use
     * @param url The URL of the media
     * @param mimeType The MIME type of the media
     */
    @JvmStatic
    public fun openMediaInPlayer(context: Context, url: String?, mimeType: String?) {
        if (url.isNullOrEmpty()) return
        
        try {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(Uri.parse(url), mimeType ?: "*/*")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            CometChatLogger.e(TAG, "Error opening media: ${e.message}")
        }
    }
    
    /**
     * Downloads a file from a URL.
     *
     * @param context The context to use
     * @param url The URL of the file
     * @param fileName The name to save the file as
     * @param extension The file extension
     */
    @JvmStatic
    public fun downloadFile(context: Context, url: String, fileName: String, extension: String) {
        try {
            val downloadManager = context.getSystemService(Context.DOWNLOAD_SERVICE) as android.app.DownloadManager
            val request = android.app.DownloadManager.Request(Uri.parse(url))
            request.setTitle(fileName)
            request.setDescription("Downloading...")
            request.setNotificationVisibility(android.app.DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            request.setDestinationInExternalPublicDir(
                Environment.DIRECTORY_DOWNLOADS,
                "$fileName$extension"
            )
            downloadManager.enqueue(request)
        } catch (e: Exception) {
            CometChatLogger.e(TAG, "Error downloading file: ${e.message}")
        }
    }
    
    /**
     * Gets the MIME type from a file name.
     */
    private fun getMimeType(fileName: String): String {
        val extension = fileName.substringAfterLast('.', "").lowercase()
        return android.webkit.MimeTypeMap.getSingleton().getMimeTypeFromExtension(extension)
            ?: "application/octet-stream"
    }
    
    /**
     * Gets the content type from a URI.
     * 
     * @param context The context to use
     * @param uri The URI to check
     * @return The content type string (image, video, audio, or file)
     */
    @JvmStatic
    public fun getContentType(context: Context, uri: Uri?): String {
        if (uri == null) return "file"
        
        val mimeType = context.contentResolver.getType(uri)
        return when {
            mimeType?.startsWith("image/") == true -> "image"
            mimeType?.startsWith("video/") == true -> "video"
            mimeType?.startsWith("audio/") == true -> "audio"
            else -> "file"
        }
    }
    
    /**
     * Downloads a file from a URL in a background thread and shares it after download completes.
     * 
     * This method downloads the file to the Downloads directory and then launches a share intent
     * with the downloaded file using FileProvider.
     *
     * @param context The context to use
     * @param fileUrl The URL of the file to download
     * @param fileName The name to save the file as
     * @param mimeType The MIME type of the file
     * @param onComplete Optional callback invoked on the main thread when download and share completes
     * @param onError Optional callback invoked on the main thread if download fails
     */
    @JvmStatic
    public fun downloadFileAndShare(
        context: Context,
        fileUrl: String,
        fileName: String,
        mimeType: String,
        onComplete: (() -> Unit)? = null,
        onError: ((Exception) -> Unit)? = null
    ) {
        val file = File(
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
            fileName
        )
        
        Thread {
            try {
                if (!file.exists()) {
                    val url = java.net.URL(fileUrl)
                    val connection = url.openConnection() as java.net.HttpURLConnection
                    connection.connect()
                    
                    if (connection.responseCode != java.net.HttpURLConnection.HTTP_OK) {
                        throw Exception("HTTP error: ${connection.responseCode}")
                    }
                    
                    connection.inputStream.use { input ->
                        java.io.FileOutputStream(file).use { output ->
                            val buffer = ByteArray(4096)
                            var bytesRead: Int
                            while (input.read(buffer).also { bytesRead = it } != -1) {
                                output.write(buffer, 0, bytesRead)
                            }
                            output.flush()
                        }
                    }
                }
                
                // Share the file on the main thread
                android.os.Handler(android.os.Looper.getMainLooper()).post {
                    try {
                        shareFile(context, file, mimeType)
                        onComplete?.invoke()
                    } catch (e: Exception) {
                        CometChatLogger.e(TAG, "Error sharing file: ${e.message}")
                        onError?.invoke(e)
                    }
                }
            } catch (e: Exception) {
                CometChatLogger.e(TAG, "Error downloading file: ${e.message}")
                android.os.Handler(android.os.Looper.getMainLooper()).post {
                    onError?.invoke(e)
                }
            }
        }.start()
    }
    
    /**
     * Shares a file using the system share intent.
     *
     * @param context The context to use
     * @param file The file to share
     * @param mimeType The MIME type of the file
     */
    @JvmStatic
    public fun shareFile(context: Context, file: File, mimeType: String) {
        try {
            val authority = context.cometchatFileProviderAuthority
            val fileUri = FileProvider.getUriForFile(context, authority, file)
            
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                putExtra(Intent.EXTRA_STREAM, fileUri)
                type = mimeType
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(
                Intent.createChooser(shareIntent, context.getString(R.string.cometchat_share))
            )
        } catch (e: Exception) {
            CometChatLogger.e(TAG, "Error sharing file: ${e.message}")
            throw e
        }
    }

    // ---- Viewer sources (D-324, BEH-MEDIA-18) -------------------------------------------------
    // A viewer source is what [MediaViewerSource.of] produced: a local `file://` copy, a URL, or "".
    // A local copy is used without any network call; anything else runs today's path unchanged.

    private val backgroundRunner: (() -> Unit) -> Unit = { work -> Thread(work).start() }

    /**
     * Download for a viewer [source]: a local copy is copied into Downloads (no network);
     * otherwise today's [downloadFile].
     */
    internal fun downloadViewerSource(
        context: Context,
        source: String,
        fileName: String,
        mimeType: String?,
        anchor: View? = null,
        runInBackground: (() -> Unit) -> Unit = backgroundRunner
    ) {
        if (!saveLocalCopy(context, source, fileName, mimeType, anchor, runInBackground)) {
            downloadFile(context = context, url = source, fileName = fileName, extension = "")
        }
    }

    /**
     * Share for a viewer [source]: a local copy is shared through the kit's FileProvider (no
     * network); otherwise today's [downloadFileAndShare].
     */
    internal fun shareViewerSource(
        context: Context,
        source: String,
        fileName: String,
        mimeType: String,
        runInBackground: (() -> Unit) -> Unit = backgroundRunner
    ) {
        if (!shareLocalCopy(context, source, fileName, mimeType, runInBackground)) {
            downloadFileAndShare(context = context, fileUrl = source, fileName = fileName, mimeType = mimeType)
        }
    }

    /**
     * Download button of a file or audio bubble (D-324): saves [attachment]'s local copy into
     * Downloads with no network call. @return false when there is none (offline off, or no local
     * copy) — the caller then runs today's download.
     */
    internal fun downloadLocalAttachment(
        context: Context,
        attachment: com.cometchat.chat.models.Attachment?,
        fileName: String,
        anchor: View? = null,
        runInBackground: (() -> Unit) -> Unit = backgroundRunner
    ): Boolean = attachment != null && saveLocalCopy(
        context, com.cometchat.uikit.core.utils.MediaViewerSource.of(attachment), fileName,
        attachment.fileMimeType, anchor, runInBackground
    )

    /**
     * Share option of the message long-press menu (D-324): shares [attachment]'s local copy through
     * the kit's FileProvider with no network call. @return false when there is none — the caller
     * then runs today's share.
     */
    internal fun shareLocalAttachment(
        context: Context,
        attachment: com.cometchat.chat.models.Attachment?,
        runInBackground: (() -> Unit) -> Unit = backgroundRunner
    ): Boolean = attachment != null && shareLocalCopy(
        context, com.cometchat.uikit.core.utils.MediaViewerSource.of(attachment),
        attachment.fileName.orEmpty(), attachment.fileMimeType.orEmpty(), runInBackground
    )

    /**
     * Opens a file bubble's local copy [local] (D-330). The SDK keeps it in `noBackupFilesDir`,
     * which no FileProvider path covers, so it is copied off the main thread into the kit's cache
     * as [fileName] and that copy is opened like [openFile] (content URI + read grant; an unhandled
     * type is logged, as today), typed with [mimeType] when known. The SDK file is only read.
     */
    internal fun openLocalCopy(
        context: Context,
        local: File,
        fileName: String,
        mimeType: String? = null,
        runInBackground: (() -> Unit) -> Unit = backgroundRunner
    ) {
        runInBackground {
            val copy = runCatching {
                com.cometchat.uikit.core.utils.MediaViewerSource.copyForShare(context.applicationContext, local, fileName)
            }.onFailure { CometChatLogger.e(TAG, "Error preparing the local copy to open: ${it.message}") }.getOrNull()
            if (copy != null) {
                android.os.Handler(android.os.Looper.getMainLooper()).post {
                    try {
                        val uri = FileProvider.getUriForFile(context, context.cometchatFileProviderAuthority, copy)
                        val type = mimeType?.takeIf { it.isNotEmpty() }
                            ?: context.contentResolver.getType(uri)
                            ?: getMimeType(copy.name)
                        context.startActivity(Intent(Intent.ACTION_VIEW).apply {
                            setDataAndType(uri, type)
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        })
                    } catch (e: Exception) {
                        CometChatLogger.e(TAG, "Error opening the local copy: ${e.message}")
                    }
                }
            }
        }
    }

    /** Saves the local copy behind [source] into Downloads, off the main thread. @return false when there is none. */
    private fun saveLocalCopy(
        context: Context,
        source: String,
        fileName: String,
        mimeType: String?,
        anchor: View?,
        runInBackground: (() -> Unit) -> Unit
    ): Boolean {
        val local = com.cometchat.uikit.core.utils.MediaViewerSource.localFile(context, source) ?: return false
        val app = context.applicationContext
        notifyDownload(context, anchor, R.string.cometchat_downloading)
        runInBackground {
            val saved = com.cometchat.uikit.core.utils.MediaViewerSource.saveToDownloads(app, local, fileName, mimeType)
            if (!saved) {
                android.os.Handler(android.os.Looper.getMainLooper()).post {
                    notifyDownload(app, anchor, R.string.cometchat_file_download_failed)
                }
            }
        }
        return true
    }

    /**
     * Download progress messages: a kit snackbar in [anchor]'s direction (RTL developer-experience
     * doc §1), or a toast when the caller has no view to anchor it to.
     */
    private fun notifyDownload(context: Context, anchor: View?, @androidx.annotation.StringRes message: Int) {
        if (anchor != null) {
            anchor.showKitSnackbar(anchor.context.getString(message))
        } else {
            android.widget.Toast.makeText(context, message, android.widget.Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Shares the local copy behind [source] as a FileProvider `content://` URI (never a `file://`
     * URI), copying it off the main thread. @return false when there is none.
     */
    private fun shareLocalCopy(
        context: Context,
        source: String,
        fileName: String,
        mimeType: String,
        runInBackground: (() -> Unit) -> Unit
    ): Boolean {
        val local = com.cometchat.uikit.core.utils.MediaViewerSource.localFile(context, source) ?: return false
        runInBackground {
            val copy = runCatching {
                com.cometchat.uikit.core.utils.MediaViewerSource.copyForShare(context.applicationContext, local, fileName)
            }.onFailure { CometChatLogger.e(TAG, "Error preparing the local copy to share: ${it.message}") }.getOrNull()
            if (copy != null) {
                android.os.Handler(android.os.Looper.getMainLooper()).post {
                    runCatching { shareFile(context, copy, mimeType.ifEmpty { "*/*" }) }
                }
            }
        }
        return true
    }
}

/**
 * ENG-38657 (T3): the single source of truth for this toolkit's FileProvider
 * authority. Must match android:authorities in the manifest. Namespaced so it
 * cannot collide with a host app's own provider or the compose toolkit's.
 * (One legacy call site used ".fileprovider", which matched no declared
 * provider at all and crashed when reached - fixed by this constant.)
 */
internal val android.content.Context.cometchatFileProviderAuthority: String
    get() = "$packageName.cometchat.kotlin.provider"
