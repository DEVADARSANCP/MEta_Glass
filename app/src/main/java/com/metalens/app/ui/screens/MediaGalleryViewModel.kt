package com.metalens.app.ui.screens

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.json.JSONArray
import org.json.JSONObject

/**
 * Represents a single media item in the gallery.
 *
 * When glasses are connected, replace the device-gallery import flow
 * with the glasses storage SDK calls. The MediaItem structure stays the same.
 */
data class MediaItem(
    val uri: Uri,
    val displayName: String,
    val timestamp: Long = System.currentTimeMillis(),
    val tags: List<String> = emptyList(),
    val isSelected: Boolean = false,
    val aiDescription: String? = null,
)

data class MediaGalleryUiState(
    val items: List<MediaItem> = emptyList(),
    val isLoading: Boolean = false,
    val isTagging: Boolean = false,
    val errorMessage: String? = null,
)

class MediaGalleryViewModel(
    private val appContext: Context,
) : ViewModel() {

    private val _uiState = MutableStateFlow(MediaGalleryUiState())
    val uiState: StateFlow<MediaGalleryUiState> = _uiState.asStateFlow()

    private val prefs by lazy {
        appContext.getSharedPreferences("media_gallery", Context.MODE_PRIVATE)
    }

    init {
        loadPersistedMedia()
    }

    // ── Public Actions ────────────────────────────────────────────────

    /**
     * Import new media from device gallery (PROTOTYPE ONLY).
     *
     * ╔══════════════════════════════════════════════════════════╗
     * ║  TO REMOVE WHEN CONNECTING GLASSES:                     ║
     * ║  Replace this function body with glasses SDK calls to   ║
     * ║  list media from glasses storage.                       ║
     * ║  E.g.: Wearables.listMedia() or similar Meta SDK call   ║
     * ╚══════════════════════════════════════════════════════════╝
     */
    fun importMedia(uris: List<Uri>) {
        val existingUris = _uiState.value.items.map { it.uri }.toSet()
        val newItems = uris
            .filter { it !in existingUris }
            .map { uri ->
                MediaItem(
                    uri = uri,
                    displayName = resolveDisplayName(uri),
                )
            }
        if (newItems.isNotEmpty()) {
            _uiState.update { current ->
                current.copy(items = current.items + newItems)
            }
            persistMedia()
        }
    }

    fun toggleSelection(uri: Uri) {
        _uiState.update { current ->
            current.copy(
                items = current.items.map { item ->
                    if (item.uri == uri) item.copy(isSelected = !item.isSelected) else item
                },
            )
        }
    }

    fun selectAll() {
        _uiState.update { current ->
            current.copy(items = current.items.map { it.copy(isSelected = true) })
        }
    }

    fun clearSelection() {
        _uiState.update { current ->
            current.copy(items = current.items.map { it.copy(isSelected = false) })
        }
    }

    fun deleteSelected() {
        _uiState.update { current ->
            current.copy(items = current.items.filter { !it.isSelected })
        }
        persistMedia()
    }

    fun getSelectedItems(): List<MediaItem> =
        _uiState.value.items.filter { it.isSelected }

    fun getSelectedUris(): List<Uri> =
        getSelectedItems().map { it.uri }

    fun updateItemTags(uri: Uri, tags: List<String>, description: String? = null) {
        _uiState.update { current ->
            current.copy(
                items = current.items.map { item ->
                    if (item.uri == uri) item.copy(tags = tags, aiDescription = description) else item
                },
            )
        }
        persistMedia()
    }

    fun setTagging(tagging: Boolean) {
        _uiState.update { it.copy(isTagging = tagging) }
    }

    fun setError(msg: String?) {
        _uiState.update { it.copy(errorMessage = msg) }
    }

    // ── Persistence ───────────────────────────────────────────────────

    /**
     * Persist imported media URIs + tags to SharedPreferences.
     *
     * ╔══════════════════════════════════════════════════════════╗
     * ║  TO REMOVE WHEN CONNECTING GLASSES:                     ║
     * ║  You may not need local persistence once the gallery    ║
     * ║  always reads from glasses storage. Or keep it for      ║
     * ║  caching tags/descriptions only.                        ║
     * ╚══════════════════════════════════════════════════════════╝
     */
    private fun persistMedia() {
        val jsonArray = JSONArray()
        _uiState.value.items.forEach { item ->
            val obj = JSONObject().apply {
                put("uri", item.uri.toString())
                put("displayName", item.displayName)
                put("timestamp", item.timestamp)
                put("tags", JSONArray(item.tags))
                put("aiDescription", item.aiDescription ?: "")
            }
            jsonArray.put(obj)
        }
        prefs.edit().putString("items", jsonArray.toString()).apply()
    }

    private fun loadPersistedMedia() {
        val raw = prefs.getString("items", null) ?: return
        try {
            val jsonArray = JSONArray(raw)
            val items = mutableListOf<MediaItem>()
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                val tagsArray = obj.optJSONArray("tags")
                val tags = mutableListOf<String>()
                if (tagsArray != null) {
                    for (j in 0 until tagsArray.length()) {
                        tags.add(tagsArray.getString(j))
                    }
                }
                items.add(
                    MediaItem(
                        uri = Uri.parse(obj.getString("uri")),
                        displayName = obj.optString("displayName", "Unknown"),
                        timestamp = obj.optLong("timestamp", System.currentTimeMillis()),
                        tags = tags,
                        aiDescription = obj.optString("aiDescription", "").ifBlank { null },
                    ),
                )
            }
            _uiState.update { it.copy(items = items) }
        } catch (_: Throwable) {
            // Ignore corrupt data
        }
    }

    /**
     * Resolve a human-readable filename from a content:// URI.
     *
     * ╔══════════════════════════════════════════════════════════╗
     * ║  TO REMOVE WHEN CONNECTING GLASSES:                     ║
     * ║  When pulling from glasses storage, the file name will  ║
     * ║  come directly from the SDK metadata.                   ║
     * ╚══════════════════════════════════════════════════════════╝
     */
    private fun resolveDisplayName(uri: Uri): String {
        try {
            appContext.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (nameIndex >= 0 && cursor.moveToFirst()) {
                    return cursor.getString(nameIndex)
                }
            }
        } catch (_: Throwable) { }
        return uri.lastPathSegment ?: "Unknown"
    }

    // ── Factory ───────────────────────────────────────────────────────

    class Factory(private val context: Context) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            MediaGalleryViewModel(context.applicationContext) as T
    }
}
