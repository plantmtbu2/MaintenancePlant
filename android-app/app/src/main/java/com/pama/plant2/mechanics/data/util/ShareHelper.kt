package com.pama.plant2.mechanics.data.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Base64
import androidx.core.content.FileProvider
import com.pama.plant2.mechanics.domain.usecase.WhatsAppFormatter
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.net.URLEncoder
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ShareHelper @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val authority: String
        get() = "${context.packageName}.fileprovider"

    fun copyToClipboard(label: String, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
        clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
    }

    fun getUriForFile(file: File): Uri =
        FileProvider.getUriForFile(context, authority, file)

    private fun resolveShareableImageFiles(photoPaths: List<String>): List<File> {
        val tempDir = File(context.cacheDir, "wa_share").apply { if (!exists()) mkdirs() }
        return photoPaths.mapIndexedNotNull { idx, raw ->
            val p = raw.trim()
            if (p.isEmpty()) return@mapIndexedNotNull null
            if (p.startsWith("data:image/")) {
                runCatching {
                    val base64Part = p.substringAfter("base64,", "")
                    if (base64Part.isBlank()) return@runCatching null
                    val bytes = Base64.decode(base64Part, Base64.DEFAULT)
                    val tmp = File(tempDir, "wa_img_${System.currentTimeMillis()}_$idx.jpg")
                    tmp.writeBytes(bytes)
                    tmp
                }.getOrNull()
            } else {
                File(p).takeIf { it.exists() && it.isFile }
            }
        }
    }

    fun shareTextAndPhotosToWhatsApp(
        activityContext: Context,
        text: String,
        phone: String = "",
        photoPaths: List<String> = emptyList(),
        chooserTitle: String = "Kirim Laporan via WhatsApp"
    ) {
        copyToClipboard("Laporan Plant 2", text)
        val localFiles = resolveShareableImageFiles(photoPaths)

        if (localFiles.isNotEmpty()) {
            val uris = ArrayList(localFiles.map { getUriForFile(it) })
            val clipData = ClipData.newRawUri("photo", uris.first()).apply {
                uris.drop(1).forEach { addItem(ClipData.Item(it)) }
            }
            val intent = if (uris.size == 1) {
                Intent(Intent.ACTION_SEND).apply {
                    type = "image/*"
                    putExtra(Intent.EXTRA_STREAM, uris.first())
                    putExtra(Intent.EXTRA_TEXT, text)
                }
            } else {
                Intent(Intent.ACTION_SEND_MULTIPLE).apply {
                    type = "image/*"
                    putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris)
                    putExtra(Intent.EXTRA_TEXT, text)
                }
            }
            intent.clipData = clipData
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            tryOpenWhatsAppOrChooser(activityContext, intent, chooserTitle)
            return
        }

        val cleanPhone = WhatsAppFormatter.normalizeWhatsAppPhone(phone)
        val encoded = URLEncoder.encode(text, "UTF-8")
        val deepLink = if (cleanPhone.isNotEmpty()) {
            "https://api.whatsapp.com/send?phone=$cleanPhone&text=$encoded"
        } else {
            "https://api.whatsapp.com/send?text=$encoded"
        }
        val viewIntent = Intent(Intent.ACTION_VIEW, Uri.parse(deepLink))
        runCatching { activityContext.startActivity(viewIntent) }
    }

    fun shareFile(
        activityContext: Context,
        file: File,
        mimeType: String,
        captionText: String? = null,
        preferWhatsApp: Boolean = false,
        chooserTitle: String = "Bagikan Dokumen"
    ) {
        if (!captionText.isNullOrBlank()) {
            copyToClipboard("Laporan Plant 2", captionText)
        }
        val uri = getUriForFile(file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            clipData = ClipData.newRawUri("document", uri)
            if (!captionText.isNullOrBlank()) {
                putExtra(Intent.EXTRA_TEXT, captionText)
            }
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        if (preferWhatsApp) {
            tryOpenWhatsAppOrChooser(activityContext, intent, chooserTitle)
        } else {
            runCatching { activityContext.startActivity(Intent.createChooser(intent, chooserTitle)) }
        }
    }

    fun openWhatsAppGroupInvite(activityContext: Context, inviteLink: String, textToCopy: String? = null) {
        if (!textToCopy.isNullOrBlank()) {
            copyToClipboard("Laporan Group WA", textToCopy)
        }
        val normalized = WhatsAppFormatter.normalizeWhatsAppGroupLink(inviteLink)
        if (normalized.isNotBlank()) {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(normalized))
            runCatching { activityContext.startActivity(intent) }
        }
    }

    fun openExternalUrl(activityContext: Context, url: String) {
        if (url.isBlank()) return
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        runCatching { activityContext.startActivity(intent) }
    }

    fun saveImageToGallery(photoPath: String, displayName: String): Boolean {
        val file = File(photoPath)
        if (!file.exists()) return false
        return runCatching {
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, "$displayName.jpg")
                put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/Plant2MTBU")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return false
            resolver.openOutputStream(uri)?.use { out ->
                file.inputStream().use { input -> input.copyTo(out) }
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
            }
            true
        }.getOrDefault(false)
    }

    private fun tryOpenWhatsAppOrChooser(activityContext: Context, baseIntent: Intent, chooserTitle: String) {
        val pm = activityContext.packageManager
        val waIntent = Intent(baseIntent).setPackage("com.whatsapp")
        val waBizIntent = Intent(baseIntent).setPackage("com.whatsapp.w4b")
        runCatching {
            when {
                waIntent.resolveActivity(pm) != null -> activityContext.startActivity(waIntent)
                waBizIntent.resolveActivity(pm) != null -> activityContext.startActivity(waBizIntent)
                else -> activityContext.startActivity(Intent.createChooser(baseIntent, chooserTitle))
            }
        }.onFailure {
            runCatching { activityContext.startActivity(Intent.createChooser(baseIntent, chooserTitle)) }
        }
    }
}
