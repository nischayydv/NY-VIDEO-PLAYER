package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.Playlist
import com.example.data.model.StreamItem
import com.example.ui.theme.*
import com.example.ui.viewmodel.StreamViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: StreamViewModel,
    onPlayStream: (StreamItem) -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    // Local states
    var activeTab by remember { mutableStateOf("Network Stream") }
    var showQuickConnectSheet by remember { mutableStateOf(false) }
    var showImportPlaylistDialog by remember { mutableStateOf(false) }

    // Search bar status
    val searchQuery by viewModel.searchQuery.collectAsState()
    val streams by viewModel.streams.collectAsState()
    val playlists by viewModel.playlists.collectAsState()
    val favorites by viewModel.favorites.collectAsState()
    val recentStreams by viewModel.recentStreams.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    // Form inputs for Dialogs
    var importName by remember { mutableStateOf("") }
    var importUrl by remember { mutableStateOf("") }

    var quickUrl by remember { mutableStateOf("") }
    var quickName by remember { mutableStateOf("") }
    var quickCategory by remember { mutableStateOf("Live TV") }
    var quickDrm by remember { mutableStateOf("None") }
    var quickHeaders by remember { mutableStateOf("") }

    val categoriesList = listOf("All", "Live TV", "Movies", "Sports", "Quick Play")
    val selectedCategory by viewModel.selectedCategory.collectAsState()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = BackgroundObsidian,
                drawerContentColor = TextPrimary,
                modifier = Modifier.width(300.dp)
            ) {
                // Branding Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(PrimaryRed.copy(alpha = 0.85f), AccentOrange.copy(alpha = 0.5f))
                            )
                        )
                        .padding(vertical = 24.dp, horizontal = 20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AsyncImage(
                            model = "https://raw.githubusercontent.com/nischayydv/APP-IMAGE/refs/heads/main/photo_2026-06-01_19-21-39.jpg",
                            contentDescription = "NY BOTS Logo",
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .border(1.5.dp, Color.White, RoundedCornerShape(12.dp))
                        )
                        Column {
                            Text(
                                text = "NY BOTS",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Elite Streaming Bot Engine",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Navigation drawer items
                DrawerItem(
                    label = "Network Stream",
                    icon = Icons.Default.Link,
                    isSelected = activeTab == "Network Stream",
                    onClick = {
                        activeTab = "Network Stream"
                        coroutineScope.launch { drawerState.close() }
                    }
                )
                DrawerItem(
                    label = "Live TV Only",
                    icon = Icons.Default.LiveTv,
                    isSelected = activeTab == "Live TV",
                    onClick = {
                        activeTab = "Live TV"
                        viewModel.updateSelectedCategory("Live TV")
                        coroutineScope.launch { drawerState.close() }
                    }
                )
                DrawerItem(
                    label = "Movies Catalog",
                    icon = Icons.Default.Movie,
                    isSelected = activeTab == "Movies",
                    onClick = {
                        activeTab = "Movies"
                        viewModel.updateSelectedCategory("Movies")
                        coroutineScope.launch { drawerState.close() }
                    }
                )
                DrawerItem(
                    label = "Playlists Manager",
                    icon = Icons.Default.PlaylistPlay,
                    isSelected = activeTab == "Playlists",
                    onClick = {
                        activeTab = "Playlists"
                        coroutineScope.launch { drawerState.close() }
                    }
                )
                DrawerItem(
                    label = "My Favorites",
                    icon = Icons.Default.Favorite,
                    isSelected = activeTab == "Favorites",
                    onClick = {
                        activeTab = "Favorites"
                        coroutineScope.launch { drawerState.close() }
                    }
                )
                DrawerItem(
                    label = "Speed & Analytics",
                    icon = Icons.Default.BarChart,
                    isSelected = activeTab == "Analytics",
                    onClick = {
                        activeTab = "Analytics"
                        coroutineScope.launch { drawerState.close() }
                    }
                )

                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = BorderColor)

                DrawerItem(
                    label = "App Settings",
                    icon = Icons.Default.Settings,
                    isSelected = activeTab == "Settings",
                    onClick = {
                        activeTab = "Settings"
                        coroutineScope.launch { drawerState.close() }
                    }
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                // Modern Translucent Header Top Bar
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF0C0E18))
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { coroutineScope.launch { drawerState.open() } }
                        ) {
                            Icon(Icons.Default.Menu, contentDescription = "Sidebar Drawer Toggle", tint = TextPrimary)
                        }

                        // Mini Logo & App Name
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AsyncImage(
                                model = "https://raw.githubusercontent.com/nischayydv/APP-IMAGE/refs/heads/main/photo_2026-06-01_19-21-39.jpg",
                                contentDescription = "Mini Logo",
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .border(1.dp, PrimaryRed.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                            )
                            Text(
                                text = "NY BOTS",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                color = PrimaryRed
                            )
                        }

                        // Top actions
                        IconButton(onClick = { showImportPlaylistDialog = true }) {
                            Icon(Icons.Default.CloudUpload, contentDescription = "Upload IPTV M3U", tint = TextSecondary)
                        }

                        IconButton(onClick = { activeTab = "Settings" }) {
                            Icon(Icons.Default.Settings, contentDescription = "Settings", tint = TextSecondary)
                        }

                        // Profile Icon representation
                        AsyncImage(
                            model = "https://raw.githubusercontent.com/nischayydv/APP-IMAGE/refs/heads/main/photo_2026-06-01_19-21-39.jpg",
                            contentDescription = "App Logo Avatar",
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .border(1.dp, PrimaryRed, CircleShape)
                                .clickable { }
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Embedded Search Box in header
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { viewModel.updateSearchQuery(it) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(26.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = SurfaceObsidian,
                            unfocusedContainerColor = SurfaceObsidian,
                            focusedBorderColor = PrimaryRed,
                            unfocusedBorderColor = BorderColor,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        placeholder = { Text("Stream Search or category filter...", color = TextSecondary, fontSize = 14.sp) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search icon", tint = TextSecondary) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear search", tint = TextSecondary)
                                }
                            }
                        },
                        singleLine = true
                    )
                }
            },
            floatingActionButton = {
                if (activeTab != "Network Stream") {
                    FloatingActionButton(
                        onClick = { activeTab = "Network Stream" },
                        containerColor = PrimaryRed,
                        contentColor = Color.White,
                        shape = RoundedCornerShape(16.dp),
                        elevation = FloatingActionButtonDefaults.elevation(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Link, contentDescription = "Network Stream Link")
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("NETWORK STREAM", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            },
            containerColor = BackgroundObsidian
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                if (isLoading) {
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopCenter),
                        color = PrimaryRed
                    )
                }

                // Main navigation routing engine
                AnimatedContent(
                    targetState = activeTab,
                    transitionSpec = {
                        fadeIn() togetherWith fadeOut()
                    },
                    label = "TabTransition"
                ) { currentTab ->
                    when (currentTab) {
                        "Network Stream" -> NetworkStreamScreen(
                            onPlay = { url, name, cookie, referer, origin, drmLicence, ua, drmScheme ->
                                viewModel.quickConnect(
                                    url = url,
                                    name = name,
                                    category = "Quick Play",
                                    cookieValue = cookie,
                                    refererValue = referer,
                                    originValue = origin,
                                    drmLicenceUrl = drmLicence,
                                    userAgent = ua,
                                    drmScheme = drmScheme
                                )
                            }
                        )
                        "Live TV" -> StreamsGridView(
                            title = "LIVE CHANNELS",
                            streams = streams.filter { it.isLive || it.category.contains("live", ignoreCase = true) },
                            onPlay = onPlayStream,
                            onFavToggle = { viewModel.toggleFavorite(it) }
                        )
                        "Movies" -> StreamsGridView(
                            title = "CINEMATIC MOVIES",
                            streams = streams.filter { !it.isLive && (it.category.contains("movies", ignoreCase = true) || it.category.contains("series", ignoreCase = true)) },
                            onPlay = onPlayStream,
                            onFavToggle = { viewModel.toggleFavorite(it) }
                        )
                        "Playlists" -> PlaylistsManagerScreen(
                            playlists = playlists,
                            onDelete = { viewModel.deletePlaylist(it.id) },
                            onAdd = { showImportPlaylistDialog = true }
                        )
                        "Favorites" -> FavoritesScreen(
                            favorites = favorites,
                            onPlay = onPlayStream,
                            onFavToggle = { viewModel.toggleFavorite(it) }
                        )
                        "Analytics" -> AnalyticsScreen(viewModel = viewModel)
                        "Settings" -> SettingsScreen(
                            playlists = playlists,
                            onClearAll = {
                                playlists.forEach { viewModel.deletePlaylist(it.id) }
                            }
                        )
                    }
                }

                // Translucent Overlay Modal Bottom Sheet for Quick Connect
                if (showQuickConnectSheet) {
                    ModalBottomSheet(
                        onDismissRequest = { showQuickConnectSheet = false },
                        containerColor = SurfaceObsidian,
                        contentColor = TextPrimary,
                        dragHandle = { BottomSheetDefaults.DragHandle(color = BorderColor) }
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState())
                                .padding(24.dp)
                                .navigationBarsPadding(),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Text(
                                "QUICK NETWORK CONNECT",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryRed
                            )
                            Text(
                                "Feed direct network streams or single feeds bypass playlist setups seamlessly.",
                                fontSize = 13.sp,
                                color = TextSecondary
                            )

                            OutlinedTextField(
                                value = quickUrl,
                                onValueChange = { quickUrl = it },
                                label = { Text("Stream URL (M3U8 / MP4 / DASH)") },
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = PrimaryRed,
                                    unfocusedBorderColor = BorderColor
                                )
                            )

                            OutlinedTextField(
                                value = quickName,
                                onValueChange = { quickName = it },
                                label = { Text("Display Name (e.g. Action Live)") },
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = PrimaryRed,
                                    unfocusedBorderColor = BorderColor
                                )
                            )

                            // Type Selection Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = { quickCategory = "Live TV" },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (quickCategory == "Live TV") PrimaryRed else SurfaceObsidianTint
                                    ),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("LIVE TV", fontSize = 11.sp)
                                }
                                Button(
                                    onClick = { quickCategory = "Movies" },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (quickCategory == "Movies") PrimaryRed else SurfaceObsidianTint
                                    ),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("MOVIE", fontSize = 11.sp)
                                }
                            }

                            // DRM configuration setup representation
                            Column {
                                Text("DRM / Encryption Token Mode", fontSize = 12.sp, color = TextSecondary)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf("None", "Widevine", "ClearKey").forEach { drm ->
                                        Card(
                                            colors = CardDefaults.cardColors(
                                                containerColor = if (quickDrm == drm) PrimaryRed.copy(alpha = 0.2f) else SurfaceObsidianTint
                                            ),
                                            border = BorderStroke(1.dp, if (quickDrm == drm) PrimaryRed else BorderColor),
                                            modifier = Modifier
                                                .weight(1f)
                                                .clickable { quickDrm = drm }
                                        ) {
                                            Text(
                                                drm,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 10.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = quickHeaders,
                                onValueChange = { quickHeaders = it },
                                label = { Text("Custom Request Headers (UA, Cookie)") },
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = PrimaryRed,
                                    unfocusedBorderColor = BorderColor
                                )
                            )

                            Button(
                                onClick = {
                                    if (quickUrl.isNotEmpty()) {
                                        viewModel.quickConnect(quickUrl, quickName, quickCategory, quickDrm, quickHeaders)
                                        showQuickConnectSheet = false
                                        // Reset
                                        quickUrl = ""
                                        quickName = ""
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryRed),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Bolt, contentDescription = "Action Play Now")
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("LOAD & WATCH STREAM NOW", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // Modal Dialog for Upload/Import Playlist
                if (showImportPlaylistDialog) {
                    AlertDialog(
                        onDismissRequest = { showImportPlaylistDialog = false },
                        containerColor = SurfaceObsidian,
                        title = { Text("IMPORT STREAM FEED PLAYLIST", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold) },
                        text = {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text("Import IPTV feeds (M3U/M3U8 URLs) directly to browse hundreds of custom channels.", color = TextSecondary, fontSize = 12.sp)
                                OutlinedTextField(
                                    value = importName,
                                    onValueChange = { importName = it },
                                    label = { Text("Playlist Label (e.g. World IPTV)") },
                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryRed, unfocusedBorderColor = BorderColor)
                                )
                                OutlinedTextField(
                                    value = importUrl,
                                    onValueChange = { importUrl = it },
                                    label = { Text("IPTV M3U8 Playlist URL") },
                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryRed, unfocusedBorderColor = BorderColor)
                                )
                            }
                        },
                        confirmButton = {
                            TextButton(
                                onClick = {
                                    if (importUrl.isNotEmpty()) {
                                        val label = importName.ifEmpty { "My Playlist" }
                                        viewModel.importM3UPlaylist(label, importUrl)
                                        showImportPlaylistDialog = false
                                        importUrl = ""
                                        importName = ""
                                    }
                                }
                            ) {
                                Text("IMPORT", color = PrimaryRed, fontWeight = FontWeight.Bold)
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { showImportPlaylistDialog = false }) {
                                Text("CANCEL", color = TextSecondary)
                            }
                        }
                    )
                }
            }
        }
    }
}

// Sub-Component: Sidebar Navigation Item
@Composable
fun DrawerItem(
    label: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    NavigationDrawerItem(
        label = { Text(label, fontWeight = FontWeight.Medium, fontSize = 14.sp) },
        selected = isSelected,
        onClick = onClick,
        icon = { Icon(icon, contentDescription = label) },
        colors = NavigationDrawerItemDefaults.colors(
            selectedContainerColor = PrimaryRed.copy(alpha = 0.15f),
            unselectedContainerColor = Color.Transparent,
            selectedIconColor = PrimaryRed,
            unselectedIconColor = TextSecondary,
            selectedTextColor = Color.White,
            unselectedTextColor = TextSecondary
        ),
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
    )
}

// Section: Primary Home dashboard view
@Composable
fun HomeDashboard(
    viewModel: StreamViewModel,
    categoriesList: List<String>,
    selectedCategory: String,
    streams: List<StreamItem>,
    recentStreams: List<StreamItem>,
    favorites: List<StreamItem>,
    onPlay: (StreamItem) -> Unit,
    onSwitchTab: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        // Hero Featured Stream card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .padding(16.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable {
                        // Find a good premium stream
                        val featured = streams.firstOrNull { it.isFavorite } ?: streams.firstOrNull()
                        featured?.let { onPlay(it) }
                    }
            ) {
                // Background Banner image representation
                AsyncImage(
                    model = "https://images.unsplash.com/photo-1536440136628-849c177e76a1?w=800&q=80",
                    contentDescription = "Featured movie backdrop banner",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

                // Translucent Overlay Brush Gradient
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.95f))
                            )
                        )
                )

                // Visual Details on banner
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(PrimaryRed)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text("FEATURED STREAM", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Trending Now", color = AccentOrange, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        "Big Buck Bunny Live UHD",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(PrimaryRed),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = "Play Icon", tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("ONE-TAP STREAM START", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Horizontal Category Filter
        item {
            LazyRow(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(categoriesList) { cat ->
                    val isActive = selectedCategory == cat
                    ElevatedButton(
                        onClick = { viewModel.updateSelectedCategory(cat) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isActive) PrimaryRed else SurfaceObsidian
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(cat, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }

        // Continue Watching / Recent stream items list
        if (recentStreams.isNotEmpty()) {
            item {
                SectionHeader("CONTINUE WATCHING", onArrowClick = { onSwitchTab("Home") })
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(recentStreams) { stream ->
                        RecentStreamCard(stream = stream, onClick = { onPlay(stream) })
                    }
                }
            }
        }

        // Favorite Channels Section
        if (favorites.isNotEmpty()) {
            item {
                SectionHeader("FAVORITE CHANNELS", onArrowClick = { onSwitchTab("Favorites") })
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(favorites) { stream ->
                        StreamGridCard(stream = stream, onClick = { onPlay(stream) })
                    }
                }
            }
        }

        // General Streams/Channel library
        item {
            SectionHeader("IPTV CHANNELS & FEEDS", onArrowClick = null)
        }

        if (streams.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Outlined.ContentPasteOff, "No streams", modifier = Modifier.size(48.dp), tint = TextSecondary)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("No matching streaming links found.", color = TextSecondary, fontSize = 14.sp)
                        Text("Click QUICK CONNECT or UPLOAD playlist in the top right to get started.", color = TextSecondary, fontSize = 11.sp, textAlign = TextAlign.Center)
                    }
                }
            }
        } else {
            // Group stream items neatly
            val chunkedList = streams.chunked(2)
            items(chunkedList) { rowItems ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowItems.forEach { stream ->
                        Box(modifier = Modifier.weight(1f)) {
                            StreamGridCard(stream = stream, onClick = { onPlay(stream) })
                        }
                    }
                    if (rowItems.size < 2) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
fun SectionHeader(title: String, onArrowClick: (() -> Unit)?) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontSize = 14.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White,
            fontFamily = FontFamily.SansSerif
        )
        if (onArrowClick != null) {
            Text(
                text = "SEE ALL",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryRed,
                modifier = Modifier.clickable { onArrowClick() }
            )
        }
    }
}

// Visual layout: Continue watching with progress
@Composable
fun RecentStreamCard(stream: StreamItem, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .width(220.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, BorderColor),
        colors = CardDefaults.cardColors(containerColor = SurfaceObsidian)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
            ) {
                AsyncImage(
                    model = stream.logo ?: "https://images.unsplash.com/photo-1542204172-e7052809a9db?w=300&q=80",
                    contentDescription = stream.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

                // Resume percentage bar overlay support
                val progressPercent = if (stream.duration > 0) {
                    stream.resumePosition.toFloat() / stream.duration.toFloat()
                } else 0.45f // template default representation

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .align(Alignment.BottomStart)
                        .background(Color.White.copy(alpha = 0.2f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(progressPercent.coerceIn(0f, 1f))
                            .background(PrimaryRed)
                    )
                }

                InteractiveLabelOverlay(stream.isLive, stream.resolution ?: "1080p")
            }

            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = stream.name,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = stream.category + " • Continue Playing",
                    color = TextSecondary,
                    fontSize = 11.sp
                )
            }
        }
    }
}

// Main stream card grid layout
@Composable
fun StreamGridCard(stream: StreamItem, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, BorderColor),
        colors = CardDefaults.cardColors(containerColor = SurfaceObsidian)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(115.dp)
            ) {
                AsyncImage(
                    model = stream.logo ?: "https://images.unsplash.com/photo-1518173946687-a4c8a383392e?w=300&q=80",
                    contentDescription = stream.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

                InteractiveLabelOverlay(stream.isLive, stream.resolution ?: "HD")
            }

            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = stream.name,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = stream.category,
                    color = TextSecondary,
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
fun InteractiveLabelOverlay(isLive: Boolean, resolution: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        if (isLive) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(EmeraldGreen)
                    .padding(horizontal = 5.dp, vertical = 2.dp)
            ) {
                Text(
                    "LIVE",
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            }
        } else {
            Spacer(modifier = Modifier.width(4.dp))
        }

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .background(Color.Black.copy(alpha = 0.6f))
                .padding(horizontal = 5.dp, vertical = 2.dp)
        ) {
            Text(
                resolution,
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}

// Section View: Custom streams list grids
@Composable
fun StreamsGridView(
    title: String,
    streams: List<StreamItem>,
    onPlay: (StreamItem) -> Unit,
    onFavToggle: (StreamItem) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Spacer(modifier = Modifier.height(12.dp))

        if (streams.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.LiveTv, "Empty list", modifier = Modifier.size(54.dp), tint = TextSecondary)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("No feeds active in this collection.", color = TextSecondary)
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                items(streams) { stream ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onPlay(stream) },
                        border = BorderStroke(1.dp, BorderColor),
                        colors = CardDefaults.cardColors(containerColor = SurfaceObsidian),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column {
                            Box(modifier = Modifier.height(110.dp)) {
                                AsyncImage(
                                    model = stream.logo ?: "https://images.unsplash.com/photo-1542204172-e7052809a9db?w=300&q=80",
                                    contentDescription = stream.name,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                                InteractiveLabelOverlay(stream.isLive, stream.resolution ?: "1080p")

                                // Favorite Heart overlay
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(8.dp)
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(Color.Black.copy(alpha = 0.6f))
                                        .clickable { onFavToggle(stream) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (stream.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                        contentDescription = "Fav link",
                                        tint = if (stream.isFavorite) PrimaryRed else Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Text(
                                text = stream.name,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// Section View: Playlist and IPTV configuration Screens
@Composable
fun PlaylistsManagerScreen(
    playlists: List<Playlist>,
    onDelete: (Playlist) -> Unit,
    onAdd: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("IPTV PLAYLISTS", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
            OutlinedButton(
                onClick = onAdd,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryRed),
                border = BorderStroke(1.dp, PrimaryRed)
            ) {
                Icon(Icons.Default.Add, "add playlist")
                Spacer(modifier = Modifier.width(4.dp))
                Text("ADD M3U", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (playlists.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.UploadFile, "Add playlists", modifier = Modifier.size(62.dp), tint = TextSecondary)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("No playlists uploaded yet.", color = TextSecondary, fontWeight = FontWeight.SemiBold)
                    Text("Support M3U, M3U8 feed imports easily.", color = TextSecondary, fontSize = 12.sp)
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                items(playlists) { playlist ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        border = BorderStroke(1.dp, BorderColor),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceObsidian)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(PrimaryRed.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.FolderOpen, contentDescription = "Folder", tint = PrimaryRed)
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(playlist.name, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 15.sp)
                                Text("${playlist.count} Channels • ${playlist.type} link", color = TextSecondary, fontSize = 12.sp)
                                Text(playlist.url ?: "Local Storage", color = TextSecondary, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }

                            IconButton(onClick = { onDelete(playlist) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete config file", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }
}

// Section View: Favorite links Screen
@Composable
fun FavoritesScreen(
    favorites: List<StreamItem>,
    onPlay: (StreamItem) -> Unit,
    onFavToggle: (StreamItem) -> Unit
) {
    StreamsGridView(title = "MY FAVORITE STREAMS", streams = favorites, onPlay = onPlay, onFavToggle = onFavToggle)
}

// Section View: Modern network speed / decoder latency dashboard
@Composable
fun AnalyticsScreen(viewModel: StreamViewModel) {
    val latency by viewModel.networkLatency.collectAsState()
    val bitrate by viewModel.streamBitrate.collectAsState()
    val audioCodec by viewModel.audioCodec.collectAsState()
    val videoCodec by viewModel.videoCodec.collectAsState()
    val fps by viewModel.fps.collectAsState()
    val bufferHealth by viewModel.bufferHealth.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("SPEED & DECODER ANALYTICS", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Card(
                modifier = Modifier.weight(1f),
                border = BorderStroke(1.dp, BorderColor),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceObsidian)
            ) {
                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Speed, contentDescription = "speed icon", tint = AccentOrange)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("LATENCY", fontSize = 10.sp, color = TextSecondary)
                    Text("$latency ms", fontSize = 20.sp, fontWeight = FontWeight.Black, color = Color.White)
                    Text("Excellent Link", fontSize = 10.sp, color = EmeraldGreen, fontWeight = FontWeight.Bold)
                }
            }

            Card(
                modifier = Modifier.weight(1f),
                border = BorderStroke(1.dp, BorderColor),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceObsidian)
            ) {
                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Hd, contentDescription = "format icon", tint = SoftBlue)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("BITRATE", fontSize = 10.sp, color = TextSecondary)
                    Text(bitrate, fontSize = 20.sp, fontWeight = FontWeight.Black, color = Color.White)
                    Text("High Definition", fontSize = 10.sp, color = Color.White.copy(alpha = 0.6f))
                }
            }
        }

        // Charts Graphic Representing Mock buffer history latency
        Card(
            colors = CardDefaults.cardColors(containerColor = SurfaceObsidian),
            border = BorderStroke(1.dp, BorderColor),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("BUFFER HEALTH TIMELINE", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text("Optimal", color = EmeraldGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(16.dp))

                // Beautiful custom painted network history wave chart
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val path = androidx.compose.ui.graphics.Path()
                        val points = listOf(0.4f, 0.45f, 0.38f, 0.5f, 0.72f, 0.61f, 0.75f, 0.88f, 0.85f, 0.92f)
                        val widthOfStep = size.width / (points.size - 1)
                        
                        path.moveTo(0f, size.height * (1f - points[0]))
                        for (i in 1 until points.size) {
                            val prevX = (i - 1) * widthOfStep
                            val prevY = size.height * (1f - points[i - 1])
                            val currentX = i * widthOfStep
                            val currentY = size.height * (1f - points[i])
                            
                            // Control points for bezier curves
                            path.cubicTo(
                                (prevX + currentX) / 2, prevY,
                                (prevX + currentX) / 2, currentY,
                                currentX, currentY
                            )
                        }

                        // Bottom closures
                        val closedPath = androidx.compose.ui.graphics.Path().apply {
                            addPath(path)
                            lineTo(size.width, size.height)
                            lineTo(0f, size.height)
                            close()
                        }

                        // Fill translucent
                        drawPath(
                            path = closedPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(PrimaryRed.copy(alpha = 0.25f), Color.Transparent)
                            )
                        )
                        // Outline
                        drawPath(
                            path = path,
                            color = PrimaryRed,
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3.dp.toPx())
                        )
                    }
                }
            }
        }

        // Expanded Specs
        Card(
            colors = CardDefaults.cardColors(containerColor = SurfaceObsidian),
            border = BorderStroke(1.dp, BorderColor),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("HARDWARE DECOVERY SPECS", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                HorizontalDivider(color = BorderColor)

                StatRowItem("Video Codec", videoCodec)
                StatRowItem("Audio Codec", audioCodec)
                StatRowItem("Frames Per Second", "$fps FPS / Main")
                StatRowItem("Dynamic Stream Buffer", "${bufferHealth.toInt()}% Buffer")
                StatRowItem("DASH Stream Parsing", "Media3 Unified Parser")
                StatRowItem("FFmpeg Acceleration", "Enabled (v6.0 Hardware)")
            }
        }
    }
}

@Composable
fun StatRowItem(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = TextSecondary, fontSize = 12.sp)
        Text(value, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
    }
}

// Section View: Custom Settings controls
@Composable
fun SettingsScreen(
    playlists: List<Playlist>,
    onClearAll: () -> Unit
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("SETTINGS PANEL", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)

        Card(
            colors = CardDefaults.cardColors(containerColor = SurfaceObsidian),
            border = BorderStroke(1.dp, BorderColor),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("PLAYBACK ENGINE OPTIONS", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("VLC Streaming Engine Backup", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text("Use LibVLC backends if ExoPlayer fails to stream key formats", color = TextSecondary, fontSize = 11.sp)
                    }
                    Switch(checked = true, onCheckedChange = {})
                }
                
                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Auto-Retry Connections", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text("Retry network link 3 times before displaying error HUD", color = TextSecondary, fontSize = 11.sp)
                    }
                    Switch(checked = true, onCheckedChange = {})
                }
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = SurfaceObsidian),
            border = BorderStroke(1.dp, BorderColor),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("IPTV CACHE ADMINISTRATION", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = onClearAll,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.ClearAll, contentDescription = "wipe database")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("WIPE DATABASE & RESTORE DEFAULT CHANNELS")
                }
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = SurfaceObsidian),
            border = BorderStroke(1.dp, BorderColor),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AsyncImage(
                    model = "https://raw.githubusercontent.com/nischayydv/APP-IMAGE/refs/heads/main/photo_2026-06-01_19-21-39.jpg",
                    contentDescription = "NY BOTS Logo",
                    modifier = Modifier
                        .size(60.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.5.dp, PrimaryRed, RoundedCornerShape(12.dp))
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    "NY BOTS",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = PrimaryRed
                )
                Text(
                    "Release Version 4.8.0-build.2026",
                    color = TextSecondary,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Adaptive Media3 • HTS Acceleration • HDR Pro Plus",
                    color = TextSecondary,
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
fun NetworkStreamScreen(
    onPlay: (url: String, name: String, cookie: String, referer: String, origin: String, drmLicence: String, ua: String, drmScheme: String) -> Unit
) {
    var mediaUrl by remember { mutableStateOf("") }
    var cookie by remember { mutableStateOf("") }
    var referer by remember { mutableStateOf("") }
    var origin by remember { mutableStateOf("") }
    var drmLicenceUrl by remember { mutableStateOf("") }
    
    var userAgent by remember { mutableStateOf("Default") }
    var drmScheme by remember { mutableStateOf("widevine") } // options: None, widevine, clearkey

    var showUaDropdown by remember { mutableStateOf(false) }
    var showDrmDropdown by remember { mutableStateOf(false) }

    val uaOptions = listOf(
        "Default",
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36",
        "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/17.0 Safari/605.1.15",
        "Mozilla/5.0 (Linux; Android 13; SM-S908B) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/110.0.0.0 Mobile Safari/537.36",
        "Mozilla/5.0 (iPhone; CPU iPhone OS 16_5 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/16.5 Mobile/15E148 Safari/604.1"
    )

    val drmOptions = listOf("none", "widevine", "clearkey")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundObsidian)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "NETWORK STREAM",
                fontSize = 22.sp,
                fontWeight = FontWeight.Black,
                color = TextPrimary,
                letterSpacing = 1.sp
            )
            
            Text(
                text = "Feed single feeds or direct network links with custom headers & digital protection configuration.",
                fontSize = 12.sp,
                color = TextSecondary,
                lineHeight = 16.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Card Form Container
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceObsidian),
                border = BorderStroke(1.dp, BorderColor),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Media Stream URL Input
                    OutlinedTextField(
                        value = mediaUrl,
                        onValueChange = { mediaUrl = it },
                        label = { Text("Media Stream URL") },
                        placeholder = { Text("https://example.com/live/stream.m3u8") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryRed,
                            unfocusedBorderColor = BorderColor,
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent
                        )
                    )

                    // Cookie Value Input
                    OutlinedTextField(
                        value = cookie,
                        onValueChange = { cookie = it },
                        label = { Text("Cookie Value") },
                        placeholder = { Text("session=abc123xyz") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryRed,
                            unfocusedBorderColor = BorderColor,
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent
                        )
                    )

                    // Referer Value Input
                    OutlinedTextField(
                        value = referer,
                        onValueChange = { referer = it },
                        label = { Text("Referer Value") },
                        placeholder = { Text("https://example.com/player") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryRed,
                            unfocusedBorderColor = BorderColor,
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent
                        )
                    )

                    // Origin Value Input
                    OutlinedTextField(
                        value = origin,
                        onValueChange = { origin = it },
                        label = { Text("Origin Value") },
                        placeholder = { Text("https://example.com") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryRed,
                            unfocusedBorderColor = BorderColor,
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent
                        )
                    )

                    // DRM Licence URL Input
                    OutlinedTextField(
                        value = drmLicenceUrl,
                        onValueChange = { drmLicenceUrl = it },
                        label = { Text("DRM Licence URL") },
                        placeholder = { Text("https://license.example.com/widevine") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryRed,
                            unfocusedBorderColor = BorderColor,
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent
                        )
                    )

                    // Dropdowns/Selectors row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // UserAgent Selector Box
                        Box(modifier = Modifier.weight(1f)) {
                            OutlinedTextField(
                                value = if (userAgent == "Default") "Default" else "Custom Mobile/Desktop UA",
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("UserAgent") },
                                trailingIcon = {
                                    IconButton(onClick = { showUaDropdown = !showUaDropdown }) {
                                        Icon(Icons.Default.ArrowDropDown, contentDescription = "Dropdown toggle")
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = BorderColor,
                                    unfocusedBorderColor = BorderColor,
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent
                                )
                            )
                            DropdownMenu(
                                expanded = showUaDropdown,
                                onDismissRequest = { showUaDropdown = false },
                                modifier = Modifier.background(SurfaceObsidianTint).border(1.dp, BorderColor)
                            ) {
                                uaOptions.forEach { option ->
                                    DropdownMenuItem(
                                        text = { Text(if (option == "Default") "Default" else option.take(28) + "...", color = TextPrimary, fontSize = 12.sp) },
                                        onClick = {
                                            userAgent = option
                                            showUaDropdown = false
                                        }
                                    )
                                }
                            }
                        }

                        // DrmScheme Selector Box
                        Box(modifier = Modifier.weight(1f)) {
                            OutlinedTextField(
                                value = drmScheme,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("DrmScheme") },
                                trailingIcon = {
                                    IconButton(onClick = { showDrmDropdown = !showDrmDropdown }) {
                                        Icon(Icons.Default.ArrowDropDown, contentDescription = "Dropdown toggle")
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = BorderColor,
                                    unfocusedBorderColor = BorderColor,
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent
                                )
                            )
                            DropdownMenu(
                                expanded = showDrmDropdown,
                                onDismissRequest = { showDrmDropdown = false },
                                modifier = Modifier.background(SurfaceObsidianTint).border(1.dp, BorderColor)
                            ) {
                                drmOptions.forEach { option ->
                                    DropdownMenuItem(
                                        text = { Text(option, color = TextPrimary) },
                                        onClick = {
                                            drmScheme = option
                                            showDrmDropdown = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(100.dp)) // padding for floating connect action
        }

        // Floating Action Play Button on bottom right
        FloatingActionButton(
            onClick = {
                if (mediaUrl.isNotEmpty()) {
                    onPlay(
                        mediaUrl,
                        "Quick Network Stream",
                        cookie,
                        referer,
                        origin,
                        drmLicenceUrl,
                        userAgent,
                        drmScheme
                    )
                }
            },
            containerColor = PrimaryRed,
            contentColor = Color.White,
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp)
                .size(60.dp),
            elevation = FloatingActionButtonDefaults.elevation(12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = "Trigger stream load",
                tint = Color.White,
                modifier = Modifier.size(32.dp)
            )
        }
    }
}
