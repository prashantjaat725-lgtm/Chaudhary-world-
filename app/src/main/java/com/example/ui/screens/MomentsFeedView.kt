package com.example.ui.screens

import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppUiState
import com.example.data.MomentPost
import com.example.ui.theme.*
import java.io.File

@Composable
fun MomentsOverlay(
    state: AppUiState,
    onClose: () -> Unit,
    onPostMoment: (String, String, String) -> Unit,
    onToggleLike: (String) -> Unit,
    onAddComment: (String, String) -> Unit,
    onDeleteMoment: (String) -> Unit,
    onPickImagePath: (android.net.Uri, String, (String) -> Unit) -> Unit,
    onShowToast: (String) -> Unit
) {
    BackHandler { onClose() }
    MomentsFeedContent(
        state = state,
        onBack = onClose,
        backButtonTestTag = "moments_overlay_back_btn",
        onPostMoment = onPostMoment,
        onToggleLike = onToggleLike,
        onAddComment = onAddComment,
        onDeleteMoment = onDeleteMoment,
        onPickImagePath = onPickImagePath,
        onShowToast = onShowToast
    )
}

@Composable
fun MomentsFeedContent(
    state: AppUiState,
    onBack: () -> Unit,
    backButtonTestTag: String = "discover_sub_back_btn",
    onPostMoment: (String, String, String) -> Unit,
    onToggleLike: (String) -> Unit,
    onAddComment: (String, String) -> Unit,
    onDeleteMoment: (String) -> Unit,
    onPickImagePath: (android.net.Uri, String, (String) -> Unit) -> Unit,
    onShowToast: (String) -> Unit
) {
    var showComposer by remember { mutableStateOf(false) }
    var showNotifications by remember { mutableStateOf(false) }
    var commentTargetId by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("moments_feed_screen")
    ) {
        // Top Header (< | Moments | Bell + Camera Post button) matching Screenshots 9 & 10
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag(backButtonTestTag)) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color(0xFF1F2937))
            }
            Text(
                text = "Moments",
                color = Color(0xFF111827),
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = { showNotifications = true }) {
                Icon(Icons.Rounded.NotificationsNone, contentDescription = "Moment Activity", tint = Color(0xFF4B5563))
            }
            IconButton(
                onClick = { showComposer = true },
                modifier = Modifier.testTag("post_moment_btn")
            ) {
                Icon(Icons.Rounded.PhotoCamera, contentDescription = "Post Moment", tint = Color(0xFF1F2937))
            }
        }

        HorizontalDivider(color = Color(0xFFF3F4F6))

        if (state.moments.isEmpty()) {
            // Empty Moments State until user posts a moment
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(28.dp)
                    .testTag("moments_empty_state"),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(88.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color(0xFFF3F4F6)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, tint = Color(0xFF9CA3AF), modifier = Modifier.size(44.dp))
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    text = "No Moments Yet",
                    color = Color(0xFF111827),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Post a photo or update to share your Chaudhary World story. Moments you publish will appear here.",
                    color = Color(0xFF6B7280),
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 19.sp
                )
                Spacer(Modifier.height(18.dp))
                Button(
                    onClick = { showComposer = true },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8B5CF6)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.testTag("empty_post_moment_cta")
                ) {
                    Icon(Icons.Rounded.PhotoCamera, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Post First Moment", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                items(state.moments, key = { it.id }) { post ->
                    MomentFeedCard(
                        post = post,
                        authorAvatarPath = if (post.author == state.profile.playerName) state.profile.avatarPath else "",
                        authorFrame = state.profile.equippedFrame,
                        onToggleLike = { onToggleLike(post.id) },
                        onOpenComment = { commentTargetId = post.id },
                        onShare = {
                            if (state.profile.postsCannotBeShared) {
                                onShowToast("Sharing disabled by your Privacy setting ('This post cannot be shared').")
                            } else {
                                onShowToast("Moment link copied to share!")
                            }
                        },
                        onDelete = { onDeleteMoment(post.id) }
                    )
                    HorizontalDivider(color = Color(0xFFF3F4F6), thickness = 1.dp)
                }
            }
        }
    }

    if (showComposer) {
        MomentComposerDialog(
            onDismiss = { showComposer = false },
            onPickImagePath = onPickImagePath,
            onPublish = { text, tag, imgPath ->
                onPostMoment(text, tag, imgPath)
                showComposer = false
            }
        )
    }

    if (showNotifications) {
        val likedCount = state.moments.sumOf { it.likes }
        AlertDialog(
            onDismissRequest = { showNotifications = false },
            containerColor = BgCard,
            title = { Text("Moments Notifications", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    text = if (state.moments.isEmpty()) "No moment interactions yet."
                    else "You have ${state.moments.size} posted moment(s) with $likedCount total like(s).",
                    color = TextSecondary,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(onClick = { showNotifications = false }, colors = ButtonDefaults.buttonColors(containerColor = MagentaActive)) {
                    Text("Close")
                }
            }
        )
    }

    commentTargetId?.let { mid ->
        var commentText by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { commentTargetId = null },
            containerColor = BgCard,
            title = { Text("Add Comment", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = commentText,
                    onValueChange = { commentText = it },
                    label = { Text("Write a reply...") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAddComment(mid, commentText)
                        commentTargetId = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MagentaActive)
                ) { Text("Send") }
            },
            dismissButton = {
                TextButton(onClick = { commentTargetId = null }) { Text("Cancel", color = TextSecondary) }
            }
        )
    }
}

@Composable
private fun MomentFeedCard(
    post: MomentPost,
    authorAvatarPath: String,
    authorFrame: String,
    onToggleLike: () -> Unit,
    onOpenComment: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }
    val postBmp: ImageBitmap? = remember(post.imagePath) {
        if (post.imagePath.isBlank()) null
        else runCatching {
            val file = File(post.imagePath)
            if (file.exists()) BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap() else null
        }.getOrNull()
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag("moment_card_${post.id}")
    ) {
        // Author Row
        Row(verticalAlignment = Alignment.CenterVertically) {
            ProfileAvatarCircle(
                name = post.author,
                avatarPath = authorAvatarPath,
                frameName = authorFrame,
                size = 44.dp
            )
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(post.author, color = Color(0xFF111827), fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(post.timeAgo, color = Color(0xFF9CA3AF), fontSize = 12.sp)
                    Icon(Icons.Rounded.Public, contentDescription = null, tint = Color(0xFF9CA3AF), modifier = Modifier.size(13.dp))
                    Text("Public", color = Color(0xFF9CA3AF), fontSize = 12.sp)
                }
            }
            Box {
                IconButton(onClick = { showMenu = true }) {
                    Icon(Icons.Rounded.MoreHoriz, contentDescription = "More options", tint = Color(0xFF6B7280))
                }
                DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                    DropdownMenuItem(
                        text = { Text("Delete Moment") },
                        onClick = {
                            showMenu = false
                            onDelete()
                        }
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        // Post Body Card (matching Screenshot 9 card style)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFFF9FAFB))
                .border(1.dp, Color(0xFFF3F4F6), RoundedCornerShape(14.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(post.gameTag, color = Color(0xFF6D28D9), fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
            Text(post.content, color = Color(0xFF1F2937), fontSize = 14.sp, lineHeight = 20.sp)
            if (postBmp != null) {
                Image(
                    bitmap = postBmp,
                    contentDescription = "Moment photo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        // Heart + Comment + Share Row
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onToggleLike)
                    .padding(vertical = 4.dp, horizontal = 4.dp)
            ) {
                Icon(
                    imageVector = if (post.likedByMe) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = "Like",
                    tint = if (post.likedByMe) MagentaActive else Color(0xFF6B7280),
                    modifier = Modifier.size(20.dp)
                )
                if (post.likes > 0) {
                    Spacer(Modifier.width(5.dp))
                    Text("${post.likes}", color = Color(0xFF4B5563), fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
            }
            Icon(
                imageVector = Icons.Rounded.ChatBubbleOutline,
                contentDescription = "Comment",
                tint = Color(0xFF6B7280),
                modifier = Modifier
                    .size(20.dp)
                    .clickable(onClick = onOpenComment)
            )
            Icon(
                imageVector = Icons.Rounded.Share,
                contentDescription = "Share",
                tint = Color(0xFF6B7280),
                modifier = Modifier
                    .size(20.dp)
                    .clickable(onClick = onShare)
            )
        }

        if (post.likedByNames.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.FavoriteBorder, contentDescription = null, tint = Color(0xFF6B7280), modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(6.dp))
                Text(post.likedByNames.joinToString(", "), color = Color(0xFF374151), fontSize = 13.sp, fontWeight = FontWeight.Medium)
            }
        }

        if (post.comments.isNotEmpty()) {
            Spacer(Modifier.height(6.dp))
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                post.comments.forEach { c ->
                    Text(c, color = Color(0xFF4B5563), fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun MomentComposerDialog(
    onDismiss: () -> Unit,
    onPickImagePath: (android.net.Uri, String, (String) -> Unit) -> Unit,
    onPublish: (String, String, String) -> Unit
) {
    var text by remember { mutableStateOf("") }
    var tag by remember { mutableStateOf("Chaudhary World") }
    var imagePath by remember { mutableStateOf("") }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            onPickImagePath(uri, "moment_img") { path -> imagePath = path }
        }
    }

    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = BgCard,
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .border(1.dp, BgBorderSubtle, RoundedCornerShape(24.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Post a Moment", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text("What's happening in Chaudhary World?") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth().testTag("moment_composer_input")
                )
                OutlinedButton(
                    onClick = {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.PhotoCamera, contentDescription = null, tint = GoldBright, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (imagePath.isBlank()) "Attach Photo (Optional)" else "Photo Attached ✓", color = TextPrimary, fontSize = 12.sp)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Chaudhary World", "Ludo", "Jackaroo").forEach { t ->
                        val selected = tag == t
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (selected) MagentaActive else BgCardElevated)
                                .border(1.dp, if (selected) MagentaActive else BgBorderSubtle, RoundedCornerShape(14.dp))
                                .clickable { tag = t }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(t, color = if (selected) Color.White else TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = TextSecondary)
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = {
                            onPublish(text.ifBlank { "Having an awesome time in Chaudhary World!" }, tag, imagePath)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MagentaActive),
                        modifier = Modifier.testTag("moment_publish_confirm_btn")
                    ) {
                        Text("Publish")
                    }
                }
            }
        }
    }
}
