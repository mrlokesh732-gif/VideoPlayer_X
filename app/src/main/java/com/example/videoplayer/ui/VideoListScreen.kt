package com.example.videoplayer.ui

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.decode.VideoFrameDecoder
import com.example.videoplayer.data.PlayStatus
import com.example.videoplayer.data.PlaybackInfo
import com.example.videoplayer.data.VideoItem
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** একটি ফোল্ডারের সারসংক্ষেপ। unplayedCount = যেগুলো এখনো চালানো হয়নি (লাল সংখ্যা)। */
data class FolderSummary(
    val name: String,
    val count: Int,
    val totalBytes: Long,
    val totalDurationMs: Long,
    val newestDateSec: Long,
    val maxHeight: Int,
    val lastPlayedMs: Long,
    val unplayedCount: Int
)

private val ThumbBackground = Color(0xFF3A3F47)

// ---------- Folder ----------

@Composable
fun FolderListItem(folder: FolderSummary, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        FolderIcon(count = folder.unplayedCount)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = folder.name,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${folder.count} media files",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.width(8.dp))
                InfoChip(formatSize(folder.totalBytes))
            }
        }
    }
}

@Composable
fun FolderGridCard(folder: FolderSummary, onClick: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        FolderIcon(count = folder.unplayedCount)
        Spacer(Modifier.height(6.dp))
        Text(
            text = folder.name,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
        Text(
            text = "${folder.count} media files",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/** ফোল্ডার আইকন। count শূন্য হলে লাল সার্কেল দেখায় না। */
@Composable
private fun FolderIcon(count: Int) {
    Box(Modifier.size(72.dp), contentAlignment = Alignment.Center) {
        Icon(
            imageVector = Icons.Filled.Folder,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            modifier = Modifier.size(60.dp)
        )
        if (count > 0) {
            // accent রঙ (primary) — ব্যাজের লেখা onPrimary রঙে, যাতে সব থিমে পড়া যায়
            Text(
                text = count.toString(),
                color = MaterialTheme.colorScheme.onPrimary,
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .background(MaterialTheme.colorScheme.primary, CircleShape)
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }
    }
}

// ---------- Video ----------

@Composable
fun VideoListItem(item: VideoItem, info: PlaybackInfo, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Thumbnail(item = item, info = info, modifier = Modifier.size(width = 128.dp, height = 72.dp))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = item.name,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(6.dp))
            VideoChips(item = item, compact = false)
        }
        IconButton(onClick = {}) {
            Icon(
                imageVector = Icons.Filled.MoreVert,
                contentDescription = "More options",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun VideoGridCard(item: VideoItem, info: PlaybackInfo, onClick: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(6.dp)
    ) {
        Thumbnail(
            item = item,
            info = info,
            modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f)
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = item.name,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(4.dp))
        VideoChips(item = item, compact = true)
    }
}

@Composable
private fun VideoChips(item: VideoItem, compact: Boolean) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (item.height > 0) InfoChip("${item.height}p")
        InfoChip(formatSize(item.sizeBytes))
        if (!compact) InfoChip(formatShortDate(item.dateAddedSec))
    }
}

@Composable
private fun Thumbnail(item: VideoItem, info: PlaybackInfo, modifier: Modifier) {
    val context = LocalContext.current
    val style = LocalAppStyle.current
    // NEW: অ্যাপ প্রথম চালুর পরে যোগ হওয়া এবং একবারও না চালানো ভিডিও
    val installSec = LocalFirstInstallSec.current
    val isNew = item.dateAddedSec > installSec &&
        info.lastPlayedMs == 0L &&
        info.status == PlayStatus.UNWATCHED

    Box(
        modifier
            .clip(RoundedCornerShape(style.cornerDp.dp))
            .background(ThumbBackground)
    ) {
        AsyncImage(
            model = item.uri,
            imageLoader = videoImageLoader(context),
            contentDescription = item.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        if (isNew) {
            Text(
                text = "NEW",
                color = MaterialTheme.colorScheme.onPrimary,
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(4.dp)
                    .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(3.dp))
                    .padding(horizontal = 4.dp, vertical = 1.dp)
            )
        }

        if (info.status == PlayStatus.WATCHED) {
            Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = "Watched",
                tint = Color.White,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
                    .size(18.dp)
            )
        }

        Text(
            text = formatTime(item.durationMs),
            color = Color.White,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(4.dp)
                .background(Color.Black.copy(alpha = 0.7f), RoundedCornerShape(3.dp))
                .padding(horizontal = 4.dp, vertical = 1.dp)
        )

        if (info.status == PlayStatus.IN_PROGRESS && item.durationMs > 0) {
            val fraction = (info.positionMs.toFloat() / item.durationMs).coerceIn(0f, 1f)
            Box(
                Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth(fraction)
                    .height(3.dp)
                    .background(MaterialTheme.colorScheme.primary)
            )
        }
    }
}

// ---------- Shared small pieces ----------

@Composable
fun InfoChip(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier
            // থিম অনুযায়ী রঙ: হালকা থিমে হালকা ব্যাকগ্রাউন্ড, তাই লেখা পড়া যায়
            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(4.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    )
}

/** স্টোরেজ পারমিশন না থাকলে এই স্ক্রিন দেখানো হয়। */
@Composable
fun PermissionScreen(onRequest: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Permission is needed to find the videos on your phone.",
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(Modifier.height(16.dp))
        Button(onClick = onRequest) {
            Text("Grant permission")
        }
    }
}

// ---------- Helpers ----------

private var sharedImageLoader: ImageLoader? = null

/** ভিডিও ফাইল থেকে প্রথম ফ্রেম তুলে থাম্বনেইল বানানোর ImageLoader (একবারই তৈরি হয়)। */
private fun videoImageLoader(context: Context): ImageLoader =
    sharedImageLoader ?: ImageLoader.Builder(context.applicationContext)
        .components { add(VideoFrameDecoder.Factory()) }
        .build()
        .also { sharedImageLoader = it }

private fun formatShortDate(epochSec: Long): String =
    SimpleDateFormat("MMM d", Locale.ENGLISH).format(Date(epochSec * 1000))
