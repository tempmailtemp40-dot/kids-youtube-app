package com.example.ui.parent

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.KeywordEntity
import com.example.data.VideoEntity
import com.example.ui.AppMode
import com.example.ui.YouTubeViewModel
import com.example.ui.components.UploadVideoDialog
import com.example.ui.theme.YouTubeDarkBg
import com.example.ui.theme.YouTubeDarkCard
import com.example.ui.theme.YouTubeRed

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParentAppScreen(
    viewModel: YouTubeViewModel,
    onSwitchToKidMode: () -> Unit
) {
    val searchQuery by viewModel.searchQuery.collectAsState()
    val keywords by viewModel.keywords.collectAsState()
    val searchResults by viewModel.parentSearchResults.collectAsState()
    val kidFeedVideos by viewModel.kidFeedVideos.collectAsState()

    var showUploadDialog by remember { mutableStateOf(false) }
    var activeTab by remember { mutableStateOf(0) } // 0: Search & Manage, 1: Kid Feed Live Preview
    var newKeywordInput by remember { mutableStateOf("") }

    Scaffold(
        containerColor = YouTubeDarkBg,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF212121))
                    .statusBarsPadding()
            ) {
                // Top Brand Bar with YouTube Parent Studio & Mode Switcher
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = YouTubeRed
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier
                                    .size(32.dp)
                                    .padding(4.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "YouTube Parent",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "Kid Feed Control & Curation",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                        }
                    }

                    // Button to launch Kid App mode
                    Button(
                        onClick = onSwitchToKidMode,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00BCD4)),
                        shape = RoundedCornerShape(20.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChildCare,
                            contentDescription = null,
                            tint = Color.Black,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Kid Mode",
                            color = Color.Black,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }

                // YouTube Parent Search Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { viewModel.updateSearchQuery(it) },
                        placeholder = { Text("Search YouTube (e.g. tom and jerry, bugs bunny)", color = Color.Gray, fontSize = 13.sp) },
                        leadingIcon = {
                            Icon(imageVector = Icons.Default.Search, contentDescription = "Search", tint = Color.LightGray)
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                                    Icon(imageVector = Icons.Default.Close, contentDescription = "Clear", tint = Color.LightGray)
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(24.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color(0xFF121212),
                            unfocusedContainerColor = Color(0xFF121212),
                            focusedBorderColor = YouTubeRed,
                            unfocusedBorderColor = Color(0xFF333333),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )
                }

                // Quick Add Search Keyword Action Bar
                AnimatedVisibility(visible = searchQuery.isNotBlank()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Add search to Kid Feed:",
                            fontSize = 12.sp,
                            color = Color.LightGray
                        )
                        Button(
                            onClick = {
                                viewModel.addKeyword(searchQuery)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = YouTubeRed),
                            shape = RoundedCornerShape(16.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "+ Add \"$searchQuery\" Keyword Filter", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Parent Tabs: Search & Manage vs Kid Feed Live Preview
                TabRow(
                    selectedTabIndex = activeTab,
                    containerColor = Color(0xFF212121),
                    contentColor = YouTubeRed
                ) {
                    Tab(
                        selected = activeTab == 0,
                        onClick = { activeTab = 0 },
                        text = { Text("Search & Keywords", fontWeight = FontWeight.SemiBold, color = if (activeTab == 0) YouTubeRed else Color.Gray) }
                    )
                    Tab(
                        selected = activeTab == 1,
                        onClick = { activeTab = 1 },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Kid Feed Preview ", fontWeight = FontWeight.SemiBold, color = if (activeTab == 1) YouTubeRed else Color.Gray)
                                Surface(
                                    shape = CircleShape,
                                    color = YouTubeRed
                                ) {
                                    Text(
                                        text = "${kidFeedVideos.size}",
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    )
                }
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showUploadDialog = true },
                containerColor = YouTubeRed,
                contentColor = Color.White,
                icon = { Icon(imageVector = Icons.Default.UploadFile, contentDescription = "Upload") },
                text = { Text("Upload Video", fontWeight = FontWeight.Bold) }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (activeTab == 0) {
                // Main Search & Keyword Management Tab
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(top = 16.dp, bottom = 80.dp)
                ) {
                    // Keyword Management Section
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = YouTubeDarkCard),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Icon(imageVector = Icons.Default.VpnKey, contentDescription = null, tint = YouTubeRed)
                                        Text(
                                            text = "Active Kid Feed Keywords",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color(0xFF333333)
                                    ) {
                                        Text(
                                            text = "${keywords.filter { it.isEnabled }.size} Active",
                                            fontSize = 11.sp,
                                            color = Color.LightGray,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                Text(
                                    text = "Videos containing these keywords automatically populate your child's feed. Example: \"tom and jerry\", \"bugs bunny show\".",
                                    fontSize = 12.sp,
                                    color = Color.Gray
                                )

                                // Keyword Input Row
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedTextField(
                                        value = newKeywordInput,
                                        onValueChange = { newKeywordInput = it },
                                        placeholder = { Text("Add keyword e.g. bugs bunny show", fontSize = 12.sp, color = Color.Gray) },
                                        modifier = Modifier.weight(1f),
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedContainerColor = Color(0xFF1E1E1E),
                                            unfocusedContainerColor = Color(0xFF1E1E1E),
                                            focusedTextColor = Color.White,
                                            unfocusedTextColor = Color.White
                                        )
                                    )
                                    Button(
                                        onClick = {
                                            if (newKeywordInput.isNotBlank()) {
                                                viewModel.addKeyword(newKeywordInput)
                                                newKeywordInput = ""
                                            }
                                        },
                                        enabled = newKeywordInput.isNotBlank(),
                                        colors = ButtonDefaults.buttonColors(containerColor = YouTubeRed),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text("Add")
                                    }
                                }

                                // List of Active Keywords
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.padding(top = 4.dp)
                                ) {
                                    items(keywords) { kw ->
                                        KeywordChip(
                                            keyword = kw,
                                            onToggle = { isEnabled -> viewModel.toggleKeywordStatus(kw.keyword, isEnabled) },
                                            onDelete = { viewModel.deleteKeyword(kw.keyword) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Section Title: Search Results / Parent Video Feed
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (searchQuery.isNotBlank()) "Search Results for \"$searchQuery\"" else "Recommended Parent Video Feed",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "${searchResults.size} videos",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                        }
                    }

                    // Video Cards List
                    items(searchResults) { video ->
                        ParentVideoCard(
                            video = video,
                            isInKidFeed = kidFeedVideos.any { it.id == video.id },
                            onToggleKidFeed = { isApproved -> viewModel.toggleVideoApproval(video.id, isApproved) },
                            onPlayVideo = { viewModel.playVideo(video) }
                        )
                    }
                }
            } else {
                // Kid Feed Live Preview Tab
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(top = 16.dp, bottom = 80.dp)
                ) {
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFF1A3326)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(imageVector = Icons.Default.VerifiedUser, contentDescription = null, tint = Color(0xFF4CAF50))
                                Column {
                                    Text(
                                        text = "Kid Feed Live Sync Active",
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = "The Kid App is currently serving these ${kidFeedVideos.size} approved videos based on your keywords and manual additions.",
                                        fontSize = 12.sp,
                                        color = Color.LightGray
                                    )
                                }
                            }
                        }
                    }

                    if (kidFeedVideos.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(40.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(imageVector = Icons.Default.SearchOff, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(48.dp))
                                    Text("No Videos in Kid Feed Yet", color = Color.White, fontWeight = FontWeight.Bold)
                                    Text("Add keywords like \"tom and jerry\" or select videos above to populate the feed.", color = Color.Gray, fontSize = 12.sp)
                                }
                            }
                        }
                    } else {
                        items(kidFeedVideos) { video ->
                            ParentVideoCard(
                                video = video,
                                isInKidFeed = true,
                                onToggleKidFeed = { isApproved -> viewModel.toggleVideoApproval(video.id, isApproved) },
                                onPlayVideo = { viewModel.playVideo(video) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showUploadDialog) {
        UploadVideoDialog(
            onDismiss = { showUploadDialog = false },
            onUploadConfirmed = { title, channel, description, duration, vUri, tUri ->
                viewModel.uploadVideo(title, channel, description, duration, vUri, tUri)
            }
        )
    }
}

@Composable
fun KeywordChip(
    keyword: KeywordEntity,
    onToggle: (Boolean) -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (keyword.isEnabled) Color(0xFF3D2020) else Color(0xFF242424),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (keyword.isEnabled) YouTubeRed else Color.Gray
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Switch(
                checked = keyword.isEnabled,
                onCheckedChange = onToggle,
                modifier = Modifier.scale(0.7f),
                colors = SwitchDefaults.colors(checkedThumbColor = YouTubeRed, checkedTrackColor = Color.White)
            )
            Text(
                text = keyword.keyword,
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp
            )
            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(20.dp)
            ) {
                Icon(imageVector = Icons.Default.Close, contentDescription = "Delete", tint = Color.Gray, modifier = Modifier.size(14.dp))
            }
        }
    }
}

private fun Modifier.scale(scale: Float): Modifier = this.then(
    Modifier.graphicsLayer(scaleX = scale, scaleY = scale)
)

@Composable
fun ParentVideoCard(
    video: VideoEntity,
    isInKidFeed: Boolean,
    onToggleKidFeed: (Boolean) -> Unit,
    onPlayVideo: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable { onPlayVideo() },
        colors = CardDefaults.cardColors(containerColor = YouTubeDarkCard),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column {
            // Video Thumbnail Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .background(Color.Black)
            ) {
                AsyncImage(
                    model = video.thumbnailUrl,
                    contentDescription = video.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

                // Duration badge
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp),
                    color = Color.Black.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = video.duration,
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                // Tag badge if uploaded or keyword
                if (video.isLocalUpload) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp),
                        color = Color(0xFF00BCD4),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = "Parent Upload",
                            color = Color.Black,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                // Play Center Icon
                Icon(
                    imageVector = Icons.Default.PlayCircleFilled,
                    contentDescription = "Play",
                    tint = Color.White.copy(alpha = 0.8f),
                    modifier = Modifier
                        .size(48.dp)
                        .align(Alignment.Center)
                )
            }

            // Info & Action Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = video.title,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = video.channelName, color = Color.LightGray, fontSize = 12.sp)
                        Text(text = "•", color = Color.Gray, fontSize = 12.sp)
                        Text(text = video.viewsCount, color = Color.Gray, fontSize = 12.sp)
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Toggle Add to Kid Feed Button
                Button(
                    onClick = { onToggleKidFeed(!isInKidFeed) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isInKidFeed) Color(0xFF2E7D32) else YouTubeRed
                    ),
                    shape = RoundedCornerShape(20.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = if (isInKidFeed) Icons.Default.Check else Icons.Default.Add,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isInKidFeed) "In Kid Feed" else "+ Kid Feed",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
