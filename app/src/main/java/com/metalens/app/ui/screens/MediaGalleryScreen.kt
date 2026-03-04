package com.metalens.app.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Deselect
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Label
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.rememberAsyncImagePainter
import com.metalens.app.R
import com.metalens.app.pictureanalysis.AutoTaggingService
import com.metalens.app.settings.AppSettings
import com.metalens.app.ui.theme.PurpleDeep
import com.metalens.app.ui.theme.PurpleGlow
import com.metalens.app.ui.theme.BlackElevated
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MediaGalleryScreen(
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val viewModel: MediaGalleryViewModel = viewModel(
        factory = MediaGalleryViewModel.Factory(context),
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val selectedCount = uiState.items.count { it.isSelected }

    var previewItem by remember { mutableStateOf<MediaItem?>(null) }

    /**
     * ╔══════════════════════════════════════════════════════════╗
     * ║  PROTOTYPE ONLY: Import from device gallery             ║
     * ║  Replace with glasses SDK media listing when connected  ║
     * ╚══════════════════════════════════════════════════════════╝
     */
    val mediaPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents(),
    ) { uris ->
        if (uris.isNotEmpty()) {
            // Take persistent read permission so thumbnails survive app restarts
            uris.forEach { uri ->
                try {
                    context.contentResolver.takePersistableUriPermission(
                        uri, Intent.FLAG_GRANT_READ_URI_PERMISSION,
                    )
                } catch (_: Throwable) { }
            }
            viewModel.importMedia(uris)
        }
    }

    // ── Preview Dialog ──
    previewItem?.let { item ->
        AlertDialog(
            onDismissRequest = { previewItem = null },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = item.displayName,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            },
            text = {
                Column {
                    Image(
                        painter = rememberAsyncImagePainter(model = item.uri),
                        contentDescription = item.displayName,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(12.dp)),
                        contentScale = ContentScale.Crop,
                    )
                    if (item.tags.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            item.tags.forEach { tag ->
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = PurpleDeep.copy(alpha = 0.4f),
                                    contentColor = PurpleGlow,
                                ) {
                                    Text(
                                        text = tag,
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    )
                                }
                            }
                        }
                    }
                    if (!item.aiDescription.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = item.aiDescription,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { previewItem = null }) {
                    Text(stringResource(R.string.common_close))
                }
            },
        )
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(PaddingValues(horizontal = 16.dp, vertical = 16.dp)),
        ) {
            // ── Header ──
            Text(
                text = stringResource(R.string.tab_gallery),
                style = MaterialTheme.typography.headlineLarge,
            )

            Spacer(modifier = Modifier.height(8.dp))

            // ── Action bar ──
            AnimatedVisibility(visible = selectedCount > 0) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = BlackElevated,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.media_gallery_selected_count, selectedCount),
                            style = MaterialTheme.typography.labelLarge,
                            color = PurpleGlow,
                        )
                        Spacer(modifier = Modifier.weight(1f))

                        // Select All
                        IconButton(onClick = { viewModel.selectAll() }) {
                            Icon(
                                Icons.Filled.SelectAll,
                                contentDescription = stringResource(R.string.media_gallery_select_all),
                                tint = PurpleGlow,
                            )
                        }
                        // Clear Selection
                        IconButton(onClick = { viewModel.clearSelection() }) {
                            Icon(
                                Icons.Filled.Deselect,
                                contentDescription = stringResource(R.string.media_gallery_clear_selection),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        // Upload / Share
                        IconButton(onClick = {
                            val uris = viewModel.getSelectedUris()
                            if (uris.isNotEmpty()) {
                                val shareIntent = if (uris.size == 1) {
                                    Intent(Intent.ACTION_SEND).apply {
                                        type = "image/*"
                                        putExtra(Intent.EXTRA_STREAM, uris.first())
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                } else {
                                    Intent(Intent.ACTION_SEND_MULTIPLE).apply {
                                        type = "image/*"
                                        putParcelableArrayListExtra(Intent.EXTRA_STREAM, ArrayList(uris))
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                }
                                context.startActivity(Intent.createChooser(shareIntent, context.getString(R.string.media_gallery_upload_to_cloud)))
                            }
                        }) {
                            Icon(
                                Icons.Filled.CloudUpload,
                                contentDescription = stringResource(R.string.media_gallery_upload_to_cloud),
                                tint = PurpleGlow,
                            )
                        }
                        // Auto-Tag
                        IconButton(
                            onClick = {
                                scope.launch {
                                    val apiKey = AppSettings.getOpenAiApiKey(context).trim()
                                    if (apiKey.isBlank()) {
                                        Toast.makeText(context, context.getString(R.string.media_gallery_api_key_needed), Toast.LENGTH_SHORT).show()
                                        return@launch
                                    }
                                    viewModel.setTagging(true)
                                    val selected = viewModel.getSelectedItems()
                                    val service = AutoTaggingService(apiKey)
                                    for (item in selected) {
                                        try {
                                            val result = service.analyzeImage(context, item.uri)
                                            viewModel.updateItemTags(item.uri, result.tags, result.description)
                                        } catch (e: Throwable) {
                                            viewModel.setError("Tag error: ${e.message}")
                                        }
                                    }
                                    viewModel.setTagging(false)
                                    Toast.makeText(context, context.getString(R.string.media_gallery_tagging_done), Toast.LENGTH_SHORT).show()
                                }
                            },
                            enabled = !uiState.isTagging,
                        ) {
                            if (uiState.isTagging) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp,
                                    color = PurpleGlow,
                                )
                            } else {
                                Icon(
                                    Icons.Filled.Label,
                                    contentDescription = stringResource(R.string.media_gallery_auto_tag),
                                    tint = PurpleGlow,
                                )
                            }
                        }
                        // Delete
                        IconButton(onClick = { viewModel.deleteSelected() }) {
                            Icon(
                                Icons.Filled.Delete,
                                contentDescription = stringResource(R.string.media_gallery_delete),
                                tint = MaterialTheme.colorScheme.error,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            uiState.errorMessage?.let { error ->
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            // ── Grid or Empty State ──
            if (uiState.items.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(
                        Icons.Filled.Image,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = stringResource(R.string.media_gallery_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.media_gallery_empty_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    )
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    items(
                        items = uiState.items,
                        key = { it.uri.toString() },
                    ) { item ->
                        MediaGridItem(
                            item = item,
                            onToggleSelect = { viewModel.toggleSelection(item.uri) },
                            onPreview = { previewItem = item },
                        )
                    }
                }
            }
        }

        // ── FAB to import ──
        FloatingActionButton(
            onClick = {
                /**
                 * ╔══════════════════════════════════════════════════════════╗
                 * ║  PROTOTYPE: Opens device gallery picker.               ║
                 * ║  REPLACE with glasses media browser when connected.    ║
                 * ╚══════════════════════════════════════════════════════════╝
                 */
                mediaPickerLauncher.launch("image/*")
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp),
            containerColor = PurpleDeep,
            contentColor = Color.White,
        ) {
            Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.media_gallery_import))
        }
    }
}

@Composable
private fun MediaGridItem(
    item: MediaItem,
    onToggleSelect: () -> Unit,
    onPreview: () -> Unit,
) {
    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onPreview)
            .then(
                if (item.isSelected) {
                    Modifier.border(2.dp, PurpleGlow, RoundedCornerShape(12.dp))
                } else {
                    Modifier
                },
            ),
    ) {
        Image(
            painter = rememberAsyncImagePainter(model = item.uri),
            contentDescription = item.displayName,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
        )

        // Selection overlay
        AnimatedVisibility(
            visible = item.isSelected,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(PurpleDeep.copy(alpha = 0.3f)),
            )
        }

        // Selection indicator (top-right corner)
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(6.dp)
                .size(24.dp)
                .clip(CircleShape)
                .background(
                    if (item.isSelected) PurpleGlow else Color.Black.copy(alpha = 0.5f),
                )
                .clickable(onClick = onToggleSelect),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = if (item.isSelected) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = Color.White,
            )
        }

        // Tags indicator (bottom)
        if (item.tags.isNotEmpty()) {
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(4.dp),
                shape = RoundedCornerShape(8.dp),
                color = Color.Black.copy(alpha = 0.7f),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        Icons.Filled.Label,
                        contentDescription = null,
                        modifier = Modifier.size(12.dp),
                        tint = PurpleGlow,
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "${item.tags.size}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                    )
                }
            }
        }
    }
}
