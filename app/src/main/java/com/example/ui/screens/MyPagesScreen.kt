package com.example.ui.screens

import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.*
import com.example.ui.theme.*
import java.io.File

@Composable
fun MyPagesOverlay(
    state: AppUiState,
    onClose: () -> Unit,
    onCreatePage: (String, String, String, String, String) -> Unit,
    onAddPageStory: (String, String) -> Unit,
    onDeletePage: (String) -> Unit,
    onPickImagePath: (android.net.Uri, String, (String) -> Unit) -> Unit,
    onShowToast: (String) -> Unit
) {
    var selectedPageId by remember { mutableStateOf<String?>(null) }
    var showCreateSheet by remember { mutableStateOf(false) }

    val activePage = state.profile.userPages.firstOrNull { it.id == selectedPageId }

    BackHandler {
        when {
            showCreateSheet -> showCreateSheet = false
            activePage != null -> selectedPageId = null
            else -> onClose()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF13111C))
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("my_pages_overlay")
    ) {
        // Top Header (< Back | My Pages)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF211E2E))
                    .clickable {
                        if (activePage != null) selectedPageId = null else onClose()
                    }
                    .testTag("my_pages_back_btn"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.width(14.dp))
            Text(
                text = activePage?.name ?: "My Pages",
                color = Color.White,
                fontSize = 21.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (activePage != null) {
                IconButton(onClick = {
                    onDeletePage(activePage.id)
                    selectedPageId = null
                }) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete Page", tint = Color(0xFFFCA5A5))
                }
            }
        }

        if (activePage == null) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Hero Sakura Promo Card (matching Screenshot 1)
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(0xFFFDE2EE), Color(0xFFF2AFCF), Color(0xFFB86B97))
                                )
                            )
                    ) {
                        PageThemeCanvasArtwork(
                            theme = ChaudharyPageThemes.first(),
                            modifier = Modifier.matchParentSize()
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp)
                        ) {
                            Text(
                                text = "Pages 🌸",
                                color = Color.White,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "For writers, poets & storytellers. Make your page, write in colour or tell it in your own voice — and let people follow you.",
                                color = Color(0xFF1F1627),
                                fontSize = 15.sp,
                                lineHeight = 22.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(Modifier.height(18.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(Color(0xFF9381FF), Color(0xFFA78BFA))
                                        )
                                    )
                                    .clickable {
                                        if (state.profile.userPages.size >= 3) {
                                            onShowToast("You can have up to 3 pages.")
                                        } else {
                                            showCreateSheet = true
                                        }
                                    }
                                    .testTag("my_pages_create_cta")
                                    .padding(horizontal = 20.dp, vertical = 12.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Create page", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                }
                            }
                        }
                    }
                }

                if (state.profile.userPages.isNotEmpty()) {
                    item {
                        Text(
                            text = "YOUR PAGES (${state.profile.userPages.size}/3)",
                            color = TextMuted,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp
                        )
                    }

                    items(state.profile.userPages, key = { it.id }) { page ->
                        val theme = ChaudharyPageThemes.firstOrNull { it.id == page.themeId } ?: ChaudharyPageThemes.first()
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(22.dp))
                                .background(Color(0xFF1E1B2B))
                                .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(22.dp))
                                .clickable { selectedPageId = page.id }
                                .testTag("user_page_card_${page.id}")
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(106.dp)
                            ) {
                                PageCoverVisual(
                                    theme = theme,
                                    coverImagePath = page.coverImagePath,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(start = 14.dp, bottom = 10.dp)
                                        .size(52.dp)
                                        .clip(CircleShape)
                                        .background(Color.White)
                                        .border(2.5.dp, Color(0xFF8B5CF6), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(page.sticker, fontSize = 26.sp)
                                }
                            }
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(page.name, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                                    Text("${page.posts.size} stories", color = Color(0xFFC4B5FD), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(page.about, color = TextSecondary, fontSize = 13.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        } else {
            // Opened Page Story Reader & Writer View
            PageDetailView(
                page = activePage,
                onAddStory = { story -> onAddPageStory(activePage.id, story) }
            )
        }
    }

    if (showCreateSheet) {
        CreatePageModalDialog(
            onDismiss = { showCreateSheet = false },
            onPickImagePath = onPickImagePath,
            onCreate = { name, about, themeId, sticker, coverPath ->
                onCreatePage(name, about, themeId, sticker, coverPath)
                showCreateSheet = false
            }
        )
    }
}

@Composable
private fun PageDetailView(
    page: UserPage,
    onAddStory: (String) -> Unit
) {
    val theme = ChaudharyPageThemes.firstOrNull { it.id == page.themeId } ?: ChaudharyPageThemes.first()
    var storyInput by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color(0xFF1F1B2E))
                    .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(22.dp))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                ) {
                    PageCoverVisual(theme = theme, coverImagePath = page.coverImagePath, modifier = Modifier.fillMaxSize())
                }
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .border(2.dp, Color(0xFF8B5CF6), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(page.sticker, fontSize = 28.sp)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(page.name, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                        Spacer(Modifier.height(3.dp))
                        Text(page.about, color = TextSecondary, fontSize = 13.sp)
                        Spacer(Modifier.height(3.dp))
                        Text("Theme: ${theme.name} • Created ${page.createdLabel}", color = Color(0xFFA78BFA), fontSize = 11.sp)
                    }
                }
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFF1F1B2E))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Write a new entry", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                OutlinedTextField(
                    value = storyInput,
                    onValueChange = { storyInput = it },
                    placeholder = { Text("Share a thought, poem, or note...") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth().testTag("page_story_input")
                )
                Button(
                    onClick = {
                        if (storyInput.isNotBlank()) {
                            onAddStory(storyInput)
                            storyInput = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8B5CF6)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.align(Alignment.End).testTag("page_publish_story_btn")
                ) {
                    Text("Publish to Page", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (page.posts.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xFF1B1828))
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No stories posted on this page yet. Write your first one above!", color = TextSecondary, fontSize = 13.sp, textAlign = TextAlign.Center)
                }
            }
        } else {
            items(page.posts) { entry ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xFF1F1B2E))
                        .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(18.dp))
                        .padding(16.dp)
                ) {
                    Text("${page.sticker}  ${page.name}", color = Color(0xFFC4B5FD), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text(entry, color = Color.White, fontSize = 14.sp, lineHeight = 20.sp)
                }
            }
        }
    }
}

@Composable
private fun CreatePageModalDialog(
    onDismiss: () -> Unit,
    onPickImagePath: (android.net.Uri, String, (String) -> Unit) -> Unit,
    onCreate: (String, String, String, String, String) -> Unit
) {
    var pageName by remember { mutableStateOf("") }
    var about by remember { mutableStateOf("") }
    var selectedThemeId by remember { mutableStateOf(ChaudharyPageThemes.first().id) }
    var selectedSticker by remember { mutableStateOf(ChaudharyPageStickers.first()) }
    var coverPath by remember { mutableStateOf("") }

    val coverPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            onPickImagePath(uri, "page_cover") { path -> coverPath = path }
        }
    }

    val activeTheme = ChaudharyPageThemes.firstOrNull { it.id == selectedThemeId } ?: ChaudharyPageThemes.first()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = Color(0xFF1B1926),
            shape = RoundedCornerShape(26.dp),
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.9f)
                .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(26.dp))
                .testTag("create_page_dialog")
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header: Create your page 🌸 + X
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Create your page 🌸", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 19.sp)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = TextSecondary)
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Live Preview Banner (matching Screenshot 2)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color(0xFF232032))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(132.dp)
                        ) {
                            PageCoverVisual(
                                theme = activeTheme,
                                coverImagePath = coverPath,
                                modifier = Modifier.fillMaxSize()
                            )
                            Row(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(10.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color.Black.copy(alpha = 0.45f))
                                    .clickable {
                                        coverPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                    }
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.PhotoCamera, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("Cover photo", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(Color.White)
                                    .border(2.dp, Color(0xFF9381FF), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(selectedSticker, fontSize = 28.sp)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = pageName.ifBlank { "Your page" },
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 16.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = about.ifBlank { "A little line about your page" },
                                    color = TextSecondary,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    // Page Name
                    Text("Page name", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    OutlinedTextField(
                        value = pageName,
                        onValueChange = { if (it.length <= 40) pageName = it },
                        placeholder = { Text("e.g. Moonlit Diaries") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("create_page_name_input")
                    )

                    // About (0/200)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("About", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("${about.length}/200", color = TextMuted, fontSize = 12.sp)
                    }
                    OutlinedTextField(
                        value = about,
                        onValueChange = { if (it.length <= 200) about = it },
                        placeholder = { Text("Stories of love, rain and late-night chai ☾") },
                        minLines = 3,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("create_page_about_input")
                    )

                    // Theme Grid
                    Text("Theme  or upload your own picture", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    val themeTiles: List<PageThemeOption?> = listOf(null) + ChaudharyPageThemes
                    themeTiles.chunked(4).forEach { rowItems ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            rowItems.forEach { item ->
                                if (item == null) {
                                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .aspectRatio(1f)
                                                .clip(RoundedCornerShape(14.dp))
                                                .border(1.5.dp, Color(0xFF7C3AED), RoundedCornerShape(14.dp))
                                                .clickable {
                                                    coverPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text("+", color = Color(0xFFA78BFA), fontSize = 22.sp, fontWeight = FontWeight.Bold)
                                                Text("Upload", color = Color(0xFFA78BFA), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                            }
                                        }
                                        Spacer(Modifier.height(4.dp))
                                        Text("Your theme", color = TextSecondary, fontSize = 11.sp, maxLines = 1)
                                    }
                                } else {
                                    val isSel = selectedThemeId == item.id && coverPath.isBlank()
                                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .aspectRatio(1f)
                                                .clip(RoundedCornerShape(14.dp))
                                                .border(
                                                    width = if (isSel) 2.5.dp else 1.dp,
                                                    color = if (isSel) Color.White else Color.White.copy(alpha = 0.1f),
                                                    shape = RoundedCornerShape(14.dp)
                                                )
                                                .clickable {
                                                    selectedThemeId = item.id
                                                    coverPath = ""
                                                }
                                                .testTag("page_theme_${item.id}")
                                        ) {
                                            PageThemeCanvasArtwork(theme = item, modifier = Modifier.fillMaxSize())
                                        }
                                        Spacer(Modifier.height(4.dp))
                                        Text(item.name, color = if (isSel) Color.White else TextSecondary, fontSize = 11.sp, maxLines = 1)
                                    }
                                }
                            }
                            repeat(4 - rowItems.size) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }

                    // Sticker Grid
                    Text("Sticker  pick one for your page badge", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    ChaudharyPageStickers.chunked(6).forEach { rowStickers ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            rowStickers.forEach { st ->
                                val sel = selectedSticker == st
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Color(0xFF282538))
                                        .border(
                                            width = if (sel) 2.dp else 1.dp,
                                            color = if (sel) Color(0xFFA78BFA) else Color.White.copy(alpha = 0.08f),
                                            shape = RoundedCornerShape(14.dp)
                                        )
                                        .clickable { selectedSticker = st },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(st, fontSize = 20.sp)
                                }
                            }
                            repeat(6 - rowStickers.size) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }

                    Spacer(Modifier.height(6.dp))
                }

                // Bottom Create button + "You can have up to 3 pages."
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Button(
                        onClick = {
                            onCreate(
                                pageName.ifBlank { "Moonlit Diaries" },
                                about.ifBlank { "Stories of Chaudhary World & late-night chai" },
                                selectedThemeId,
                                selectedSticker,
                                coverPath
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF9381FF)),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("create_page_submit_btn")
                    ) {
                        Text("Create page", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text("You can have up to 3 pages.", color = TextMuted, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun PageCoverVisual(
    theme: PageThemeOption,
    coverImagePath: String,
    modifier: Modifier = Modifier
) {
    val bmp: ImageBitmap? = remember(coverImagePath) {
        if (coverImagePath.isBlank()) null
        else runCatching {
            val file = File(coverImagePath)
            if (file.exists()) BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap() else null
        }.getOrNull()
    }
    if (bmp != null) {
        Image(
            bitmap = bmp,
            contentDescription = "Page Cover",
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    } else {
        PageThemeCanvasArtwork(theme = theme, modifier = modifier)
    }
}

@Composable
private fun PageThemeCanvasArtwork(
    theme: PageThemeOption,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier.background(
            Brush.verticalGradient(listOf(theme.startColor, theme.midColor, theme.endColor))
        )
    ) {
        val w = size.width
        val h = size.height
        // Soft hills & celestial orb artwork
        drawCircle(
            color = Color.White.copy(alpha = 0.25f),
            radius = minOf(w, h) * 0.26f,
            center = Offset(w * 0.78f, h * 0.28f)
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.75f),
            radius = minOf(w, h) * 0.12f,
            center = Offset(w * 0.78f, h * 0.28f)
        )
        drawOval(
            color = theme.endColor.copy(alpha = 0.45f),
            topLeft = Offset(-w * 0.1f, h * 0.56f),
            size = Size(w * 0.75f, h * 0.75f)
        )
        drawOval(
            color = theme.endColor.copy(alpha = 0.65f),
            topLeft = Offset(w * 0.42f, h * 0.48f),
            size = Size(w * 0.75f, h * 0.85f)
        )
        drawCircle(
            color = theme.accentColor.copy(alpha = 0.8f),
            radius = minOf(w, h) * 0.05f,
            center = Offset(w * 0.25f, h * 0.3f)
        )
    }
}
