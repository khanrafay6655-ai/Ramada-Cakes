package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.CartItemUiModel
import com.example.ui.viewmodel.CakeViewModel
import com.example.ui.viewmodel.Screen
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainCakeAppScreen(viewModel: CakeViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val cartItems by viewModel.cartUiState.collectAsState()
    val totalPieces = cartItems.sumOf { it.quantity }

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = RamadaCardLight,
                tonalElevation = 8.dp,
                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
            ) {
                NavigationBarItem(
                    selected = currentScreen == Screen.HOME || currentScreen == Screen.DETAIL,
                    onClick = { viewModel.navigateTo(Screen.HOME) },
                    icon = { Icon(Icons.Default.Cake, contentDescription = "Pastry Salon") },
                    label = { Text("Salon Menu", fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = RamadaCrimson,
                        selectedTextColor = RamadaCrimson,
                        indicatorColor = RamadaSoftRose,
                        unselectedIconColor = RamadaGreyText,
                        unselectedTextColor = RamadaGreyText
                    )
                )

                NavigationBarItem(
                    selected = currentScreen == Screen.CART,
                    onClick = { viewModel.navigateTo(Screen.CART) },
                    icon = {
                        BadgedBox(
                            badge = {
                                if (totalPieces > 0) {
                                    Badge(containerColor = RamadaCrimson) {
                                        Text(totalPieces.toString(), color = Color.White)
                                    }
                                }
                            }
                        ) {
                            Icon(Icons.Default.ShoppingCart, contentDescription = "My Cart")
                        }
                    },
                    label = { Text("My Cart", fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = RamadaCrimson,
                        selectedTextColor = RamadaCrimson,
                        indicatorColor = RamadaSoftRose,
                        unselectedIconColor = RamadaGreyText,
                        unselectedTextColor = RamadaGreyText
                    )
                )

                NavigationBarItem(
                    selected = currentScreen == Screen.TRACKING,
                    onClick = { viewModel.navigateTo(Screen.TRACKING) },
                    icon = { Icon(Icons.Default.LocalShipping, contentDescription = "Live Status") },
                    label = { Text("Live Status", fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = RamadaCrimson,
                        selectedTextColor = RamadaCrimson,
                        indicatorColor = RamadaSoftRose,
                        unselectedIconColor = RamadaGreyText,
                        unselectedTextColor = RamadaGreyText
                    )
                )

                NavigationBarItem(
                    selected = currentScreen == Screen.ORDER_HISTORY,
                    onClick = { viewModel.navigateTo(Screen.ORDER_HISTORY) },
                    icon = { Icon(Icons.Default.History, contentDescription = "History") },
                    label = { Text("Orders", fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = RamadaCrimson,
                        selectedTextColor = RamadaCrimson,
                        indicatorColor = RamadaSoftRose,
                        unselectedIconColor = RamadaGreyText,
                        unselectedTextColor = RamadaGreyText
                    )
                )
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(RamadaCreamBg)
                .padding(paddingValues)
        ) {
            AnimatedContent(
                targetState = currentScreen,
                transitionSpec = {
                    fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(220))
                },
                label = "ScreenTransition"
            ) { screen ->
                when (screen) {
                    Screen.HOME -> HomeScreen(viewModel)
                    Screen.DETAIL -> DetailScreen(viewModel)
                    Screen.CART -> CartScreen(viewModel)
                    Screen.TRACKING -> TrackingScreen(viewModel)
                    Screen.ORDER_HISTORY -> OrderHistoryScreen(viewModel)
                }
            }
        }
    }
}

@Composable
fun HomeScreen(viewModel: CakeViewModel) {
    val cakesList by viewModel.cakes.collectAsState()
    val activeOrder by viewModel.latestOrder.collectAsState()
    var selectedCategory by remember { mutableStateOf("All") }
    val categories = listOf("All", "Signature", "Luxury Choco", "Traditional", "Fruity", "Specialty")

    // Filter list
    val filteredCakes = if (selectedCategory == "All") {
        cakesList
    } else {
        cakesList.filter { it.category.lowercase() == selectedCategory.lowercase() }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // High luxury header bar matching "Vibrant Palette" aesthetic
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // "R" logo container
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(RamadaCrimson),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "R",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp,
                            fontFamily = FontFamily.Serif
                        )
                    }
                    Column {
                        Text(
                            text = "RAMADA",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = RamadaCrimson,
                                letterSpacing = 3.sp,
                                fontFamily = FontFamily.Serif
                            ),
                            modifier = Modifier.testTag("ramada_brand_logo")
                        )
                        Text(
                            text = "BY WYNDHAM • MULTAN",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.2.sp,
                                color = RamadaGreyText
                            )
                        )
                    }
                }
                // Notification circular emblem
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(CardBorderGray),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Notifications,
                        contentDescription = "Notifications",
                        tint = RamadaCharcoal,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Hero premium banner image
        item {
            ElevatedCard(
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .testTag("hero_banner_card"),
                colors = CardDefaults.elevatedCardColors(containerColor = RamadaCardLight),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(R.drawable.img_hero_cake)
                            .crossfade(true)
                            .build(),
                        contentDescription = "Wyndham Gourmet Cakes",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                        error = painterResource(id = android.R.drawable.ic_menu_gallery)
                    )
                    // Gradient dark overlay
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.82f)),
                                    startY = 150f
                                )
                            )
                    )
                    // Text details
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp)
                    ) {
                        Surface(
                            color = RamadaGold,
                            shape = RoundedCornerShape(4.dp),
                            modifier = Modifier.padding(bottom = 6.dp)
                        ) {
                            Text(
                                "CHEF'S SPECIALTY",
                                color = RamadaCharcoal,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            "Royal Pakistani Infused Cakes",
                            color = Color.White,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Handcrafted by elite Wyndham pastry artists. Direct hotel-to-door delivery.",
                            color = Color.White.copy(alpha = 0.85f),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }

        // Horizontal Category Quick Chips based on Vibrant Palette design instructions
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Culinary Collections",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = RamadaCharcoal
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categories.forEach { cat ->
                        val isSelected = selectedCategory == cat
                        Surface(
                            onClick = { selectedCategory = cat },
                            shape = RoundedCornerShape(20.dp),
                            color = if (isSelected) RamadaCrimson else CardBorderGray,
                            modifier = Modifier.testTag("category_chip_$cat"),
                            border = BorderStroke(1.dp, if (isSelected) RamadaCrimson else Color.Transparent)
                        ) {
                            Text(
                                text = if (cat == "All") "All Cakes" else cat,
                                color = if (isSelected) Color.White else RamadaGreyText,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        }

        // Dynamic Real-time Order Tracking Widget displayed contextually if active order exists
        if (activeOrder != null && activeOrder?.trackingStatus != "DELIVERED") {
            item {
                val order = activeOrder!!
                // Determine step indicator progress
                val (prog, etaStr, statusString) = when (order.trackingStatus) {
                    "PLACED" -> Triple(0.2f, "45 mins", "Placed & awaiting verification")
                    "PREPARING" -> Triple(0.4f, "35 mins", "Preparing in the kitchen")
                    "BAKED" -> Triple(0.6f, "25 mins", "Freshly baked & icing design")
                    "DELIVERY_ON_THE_WAY" -> Triple(0.85f, "12 mins", "Out for delivery")
                    else -> Triple(1f, "Arrived", "Enjoy dessert!")
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.navigateTo(Screen.TRACKING) }
                        .testTag("inline_order_tracking_card"),
                    colors = CardDefaults.cardColors(containerColor = RamadaSoftRose), // 5% background
                    border = BorderStroke(1.dp, RamadaCrimson.copy(alpha = 0.2f)), // 20% border
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                // Pulse dot simulation using anim state
                                val infiniteTransition = rememberInfiniteTransition(label = "pulse")
                                val scale by infiniteTransition.animateFloat(
                                    initialValue = 0.7f,
                                    targetValue = 1.2f,
                                    animationSpec = infiniteRepeatable(
                                        animation = tween(1000, easing = LinearEasing),
                                        repeatMode = RepeatMode.Reverse
                                    ),
                                    label = "pulse_scale"
                                )
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .drawBehind {
                                            drawCircle(
                                                color = RamadaCrimson,
                                                radius = size.minDimension / 2 * scale
                                            )
                                        }
                                )
                                Text(
                                    "Order Tracking",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = RamadaCharcoal
                                )
                            }
                            Text(
                                "Order #RM-${order.id + 9200}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = RamadaGreyText
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Delivery rider badge
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Color.White)
                                    .border(1.dp, RamadaCrimson.copy(alpha = 0.1f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocalShipping,
                                    contentDescription = "Delivery",
                                    tint = RamadaCrimson,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            // Progress container
                            Column(modifier = Modifier.weight(1f)) {
                                LinearProgressIndicator(
                                    progress = { prog },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp)),
                                    color = RamadaCrimson,
                                    trackColor = CardBorderGray,
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = statusString,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = RamadaCharcoal,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = etaStr,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = RamadaCrimson
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Cakes catalog list/grid
        if (filteredCakes.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No specialty cakes found in this category.", color = RamadaGreyText)
                }
            }
        } else {
            // Displaying them nicely styled
            items(filteredCakes) { cake ->
                CakeCatalogItem(cake = cake, onSelect = { viewModel.selectCake(cake.id) })
            }
        }
    }
}

// Cake list item styled like a high-end menu placard
@Composable
fun CakeCatalogItem(cake: CakeEntity, onSelect: () -> Unit) {
    ElevatedCard(
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelect() }
            .testTag("cake_card_${cake.id}"),
        colors = CardDefaults.elevatedCardColors(containerColor = RamadaCardLight),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Dynamic decorative vector placeholder for cakes so they look fantastic with colored pastry rings
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                when (cake.imageResName) {
                                    "red_velvet" -> Color(0xFFFFEBEE)
                                    "chocolate_truffle" -> Color(0xFFEFEBE9)
                                    "cardamom_rose" -> Color(0xFFFCE4EC)
                                    "mango_mousse" -> Color(0xFFFFF8E1)
                                    "pistachio_gateau" -> Color(0xFFE8F5E9)
                                    else -> Color(0xFFFFF3E0)
                                },
                                RamadaSoftRose
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                // Large styled central graphic character depending on flavor
                val iconColor = when (cake.imageResName) {
                    "red_velvet" -> RamadaCrimson
                    "chocolate_truffle" -> Color(0xFF5D4037)
                    "cardamom_rose" -> Color(0xFFD81B60)
                    "mango_mousse" -> Color(0xFFFFB300)
                    "pistachio_gateau" -> Color(0xFF43A047)
                    else -> RamadaGold
                }
                Icon(
                    imageVector = Icons.Default.Cake,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(48.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                // Category Tag
                Text(
                    text = cake.category.uppercase(),
                    color = RamadaGold,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                // Chef Cake name
                Text(
                    text = cake.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = RamadaCharcoal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                // Description excerpt
                Text(
                    text = cake.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = RamadaGreyText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Local PKR price notation
                    Text(
                        text = "Rs. ${String.format("%,.0f", cake.price)}",
                        color = RamadaCrimson,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold
                    )

                    // Average Rating indicator
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Rating",
                            tint = RamadaGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = cake.rating.toString(),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = RamadaCharcoal
                        )
                    }
                }
            }
        }
    }
}

// Cake Details & User Review screen
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DetailScreen(viewModel: CakeViewModel) {
    val cakesList by viewModel.cakes.collectAsState()
    val selectedId by viewModel.selectedCakeId.collectAsState()
    val cake = cakesList.find { it.id == selectedId }
    val reviews by viewModel.selectedCakeReviews.collectAsState()

    var quantity by remember { mutableIntStateOf(1) }
    var reviewName by remember { mutableStateOf("") }
    var reviewRating by remember { mutableIntStateOf(5) }
    var reviewText by remember { mutableStateOf("") }

    if (cake == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Select a cake from the Pastry Salon Menu.", color = RamadaGreyText)
        }
        return
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Custom Back button Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { viewModel.navigateTo(Screen.HOME) },
                modifier = Modifier.testTag("detail_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = RamadaCrimson
                )
            }
            Text(
                text = "Pastry Blueprint",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = RamadaCharcoal
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Cake Master Render (Header backdrop representation)
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    when (cake.imageResName) {
                                        "red_velvet" -> Color(0xFFFFCDD2)
                                        "chocolate_truffle" -> Color(0xFFD7CCC8)
                                        "cardamom_rose" -> Color(0xFFF8BBD0)
                                        "mango_mousse" -> Color(0xFFFFECB3)
                                        "pistachio_gateau" -> Color(0xFFC8E6C9)
                                        else -> Color(0xFFFFE0B2)
                                    },
                                    Color.White
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        val badgeColor = when (cake.imageResName) {
                            "red_velvet" -> RamadaCrimson
                            "chocolate_truffle" -> Color(0xFF4E342E)
                            "cardamom_rose" -> Color(0xFFC2185B)
                            "mango_mousse" -> Color(0xFFFFA000)
                            "pistachio_gateau" -> Color(0xFF2E7D32)
                            else -> RamadaGold
                        }
                        Icon(
                            imageVector = Icons.Default.Cake,
                            contentDescription = null,
                            tint = badgeColor,
                            modifier = Modifier.size(96.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            color = RamadaGold,
                            shape = CircleShape
                        ) {
                            Text(
                                " Rs. ${String.format("%,.0f", cake.price)} ",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = RamadaCharcoal,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // Cake detail information
            item {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = cake.category.uppercase(),
                                color = RamadaGold,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                letterSpacing = 1.5.sp
                            )
                            Text(
                                text = cake.name,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = RamadaCharcoal
                            )
                        }

                        // Rating star card
                        Surface(
                            color = RamadaSoftRose,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.padding(start = 12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Star, contentDescription = null, tint = RamadaGold, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    cake.rating.toString(),
                                    fontWeight = FontWeight.Bold,
                                    color = RamadaCrimson,
                                    fontSize = 15.sp
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = cake.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = RamadaGreyText,
                        lineHeight = 22.sp
                    )
                }
            }

            // Quantity selector and Add-to-Cart Action (Touch components 48dp conformant)
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = RamadaSoftRose),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Indulge Quantity", fontSize = 12.sp, color = RamadaGreyText, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                OutlinedIconButton(
                                    onClick = { if (quantity > 1) quantity-- },
                                    modifier = Modifier.size(40.dp),
                                    shape = CircleShape,
                                    border = BorderStroke(1.dp, RamadaCrimson)
                                ) {
                                    Icon(Icons.Default.Remove, "Decrease", tint = RamadaCrimson)
                                }

                                Text(
                                    text = quantity.toString(),
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 18.sp,
                                    color = RamadaCharcoal
                                )

                                OutlinedIconButton(
                                    onClick = { quantity++ },
                                    modifier = Modifier.size(40.dp),
                                    shape = CircleShape,
                                    border = BorderStroke(1.dp, RamadaCrimson)
                                ) {
                                    Icon(Icons.Default.Add, "Increase", tint = RamadaCrimson)
                                }
                            }
                        }

                        Button(
                            onClick = {
                                viewModel.addToCart(cake.id, quantity)
                                // Navigate back or show toast
                                viewModel.navigateTo(Screen.CART)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = RamadaCrimson),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(50.dp)
                                .testTag("add_to_cart_btn")
                        ) {
                            Icon(Icons.Default.ShoppingCart, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Reserve Cake", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Reviews rating block
            item {
                HorizontalDivider(color = RamadaGold.copy(alpha = 0.3f), thickness = 1.dp)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Guest Reviews (${reviews.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = RamadaBurgundy
                )
            }

            // User Review Form component
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().testTag("review_entry_form"),
                    colors = CardDefaults.cardColors(containerColor = RamadaCardLight),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, RamadaGold.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            "Share Wyndham Experience",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = RamadaCharcoal
                        )

                        // Name Text Field
                        OutlinedTextField(
                            value = reviewName,
                            onValueChange = { reviewName = it },
                            placeholder = { Text("Your name (E.g. Rafay)") },
                            label = { Text("Name") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = RamadaCrimson,
                                focusedLabelColor = RamadaCrimson
                            )
                        )

                        // Rating star selector
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text("Rating: ", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = RamadaGreyText)
                            for (star in 1..5) {
                                Icon(
                                    imageVector = if (star <= reviewRating) Icons.Default.Star else Icons.Default.StarBorder,
                                    contentDescription = "Star $star",
                                    tint = RamadaGold,
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clickable { reviewRating = star }
                                )
                            }
                        }

                        // Detailed review body text
                        OutlinedTextField(
                            value = reviewText,
                            onValueChange = { reviewText = it },
                            placeholder = { Text("Describe cake design, flavor delivery...") },
                            label = { Text("Detailed Review") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 2,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = RamadaCrimson,
                                focusedLabelColor = RamadaCrimson
                            )
                        )

                        Button(
                            onClick = {
                                if (reviewText.isNotBlank()) {
                                    viewModel.addReview(cake.id, reviewName, reviewRating, reviewText)
                                    // Reset fields
                                    reviewText = ""
                                    reviewName = ""
                                    reviewRating = 5
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = RamadaBurgundy),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.White)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Post Review", color = Color.White)
                        }
                    }
                }
            }

            // Reviews Listing
            if (reviews.isEmpty()) {
                item {
                    Text(
                        "No feedback posted yet for this gourmet design. Be the first to grace us!",
                        style = MaterialTheme.typography.bodySmall,
                        fontStyle = FontStyle.Italic,
                        color = RamadaGreyText,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                }
            } else {
                items(reviews) { r ->
                    ReviewRow(review = r)
                }
            }
        }
    }
}

// Single review presentation row
@Composable
fun ReviewRow(review: ReviewEntity) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = RamadaSoftRose.copy(alpha = 0.5f)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = review.username,
                    fontWeight = FontWeight.Bold,
                    color = RamadaCharcoal,
                    fontSize = 14.sp
                )
                // Rating stars
                Row {
                    for (i in 1..5) {
                        Icon(
                            imageVector = if (i <= review.rating) Icons.Default.Star else Icons.Default.StarBorder,
                            contentDescription = null,
                            tint = RamadaGold,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = review.reviewText,
                style = MaterialTheme.typography.bodySmall,
                color = RamadaCharcoal
            )
            Spacer(modifier = Modifier.height(4.dp))
            // Friendly date format
            val df = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
            Text(
                text = df.format(Date(review.timestamp)),
                fontSize = 10.sp,
                color = RamadaGreyText,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.End
            )
        }
    }
}

// Cart & Checkout implementation (Supports flat delivery tax, JazzCash/EasyPaisa OTP simulation checkout)
@Composable
fun CartScreen(viewModel: CakeViewModel) {
    val cartItems by viewModel.cartUiState.collectAsState()
    val subtotal by viewModel.cartTotal.collectAsState()

    // Checkout Fields
    var deliveryAddress by remember { mutableStateOf("") }
    var accountWalletPhone by remember { mutableStateOf("") }
    var selectedWallet by remember { mutableStateOf("EasyPaisa") } // "EasyPaisa" or "JazzCash"

    // Verification Dialog Simulation States
    var showPaymentProgress by remember { mutableStateOf(false) }
    var OTPEntered by remember { mutableStateOf("") }
    var showOTPConfirm by remember { mutableStateOf(false) }

    if (cartItems.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Icon(
                    imageVector = Icons.Default.ShoppingCart,
                    contentDescription = null,
                    tint = RamadaGold,
                    modifier = Modifier.size(72.dp)
                )
                Text(
                    "Your Pastry Salon Cart is Empty",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = RamadaCharcoal,
                    textAlign = TextAlign.Center
                )
                Text(
                    "Select masterpiece cakes customized under premium local Pakistani flavors and baked at Ramada Wyndham bakery.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = RamadaGreyText,
                    textAlign = TextAlign.Center
                )
                Button(
                    onClick = { viewModel.navigateTo(Screen.HOME) },
                    colors = ButtonDefaults.buttonColors(containerColor = RamadaCrimson),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Explore Menu Showcase", color = Color.White)
                }
            }
        }
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                "Verify My Cake Selection",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = RamadaBurgundy
            )
        }

        // Cart Items
        items(cartItems) { item ->
            CartItemRow(item = item, viewModel = viewModel)
        }

        // Order Pricing Receipt Summary
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = RamadaSoftRose),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Summary Invoice (PKR)", fontWeight = FontWeight.Bold, color = RamadaCharcoal)
                    HorizontalDivider(color = RamadaGold.copy(alpha = 0.3f))

                    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                        Text("Subtotal", color = RamadaCharcoal)
                        Text("Rs. ${String.format("%,.0f", subtotal)}", color = RamadaCharcoal, fontWeight = FontWeight.SemiBold)
                    }

                    // Luxury flat rate delivery fee
                    val deliveryFee = if (subtotal > 4000) 0.0 else 250.0
                    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                        Text("Specialized Cool-Box Courier", color = RamadaCharcoal)
                        Text(if (deliveryFee == 0.0) "FREE" else "Rs. ${String.format("%,.0f", deliveryFee)}", color = RamadaCharcoal)
                    }

                    HorizontalDivider(color = RamadaGold.copy(alpha = 0.3f))

                    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("GRAND TOTAL", fontWeight = FontWeight.ExtraBold, color = RamadaCrimson, fontSize = 16.sp)
                        Text(
                            "Rs. ${String.format("%,.0f", subtotal + deliveryFee)}",
                            color = RamadaCrimson,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp
                        )
                    }
                }
            }
        }

        // Checkout Inputs
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = RamadaCardLight),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, RamadaGold.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Recipient Delivery Details", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = RamadaCharcoal)

                    OutlinedTextField(
                        value = deliveryAddress,
                        onValueChange = { deliveryAddress = it },
                        label = { Text("Delivery Address (Karachi/Lahore...)") },
                        placeholder = { Text("E.g. Apt 104, Wyndham Wing, Ramada Plaza Karachi") },
                        modifier = Modifier.fillMaxWidth().testTag("delivery_address_input"),
                        singleLine = false,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = RamadaCrimson,
                            focusedLabelColor = RamadaCrimson
                        )
                    )

                    HorizontalDivider(color = RamadaGold.copy(alpha = 0.2f))

                    Text("Pakistani Local Payment Wallet Gateway", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = RamadaCharcoal)

                    // Chooser Branded Payment Options
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // EasyPaisa chip
                        OutlinedButton(
                            onClick = { selectedWallet = "EasyPaisa" },
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (selectedWallet == "EasyPaisa") Color(0xFFC8E6C9) else Color.Transparent
                            ),
                            border = BorderStroke(1.5.dp, if (selectedWallet == "EasyPaisa") Color(0xFF2E7D32) else Color.Gray),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text("EasyPaisa", fontWeight = FontWeight.ExtraBold, color = if (selectedWallet == "EasyPaisa") Color(0xFF1B5E20) else RamadaCharcoal)
                        }

                        // JazzCash chip
                        OutlinedButton(
                            onClick = { selectedWallet = "JazzCash" },
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (selectedWallet == "JazzCash") Color(0xFFFFF9C4) else Color.Transparent
                            ),
                            border = BorderStroke(1.5.dp, if (selectedWallet == "JazzCash") Color(0xFFFBC02D) else Color.Gray),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text("JazzCash", fontWeight = FontWeight.ExtraBold, color = if (selectedWallet == "JazzCash") Color(0xFFF57F17) else RamadaCharcoal)
                        }
                    }

                    OutlinedTextField(
                        value = accountWalletPhone,
                        onValueChange = { accountWalletPhone = it },
                        label = { Text("$selectedWallet Account Number") },
                        placeholder = { Text("E.g. 0300-1234567") },
                        modifier = Modifier.fillMaxWidth().testTag("wallet_number_input"),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = RamadaCrimson,
                            focusedLabelColor = RamadaCrimson
                        )
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = {
                            if (deliveryAddress.isNotBlank() && accountWalletPhone.isNotBlank()) {
                                showPaymentProgress = true
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = RamadaCrimson),
                        shape = RoundedCornerShape(12.dp),
                        enabled = deliveryAddress.isNotBlank() && accountWalletPhone.isNotBlank(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("checkout_pay_btn")
                    ) {
                        Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(18.dp), tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Initiate Secure payment via $selectedWallet",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    // SIMULATED SECURE POPUP - PAYMENT PROCESSING SPINNER
    if (showPaymentProgress) {
        Dialog(onDismissRequest = { }) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = RamadaCardLight),
                border = BorderStroke(1.5.dp, RamadaGold),
                modifier = Modifier.padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    CircularProgressIndicator(color = RamadaCrimson)
                    Text(
                        "Connecting to $selectedWallet API Secure Sandbox...",
                        fontWeight = FontWeight.Bold,
                        color = RamadaCharcoal,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        "Please hold on while we request authorization for Rs. ${String.format("%,.0f", subtotal + if (subtotal > 4000) 0 else 250)} on mobile account $accountWalletPhone.",
                        fontSize = 12.sp,
                        color = RamadaGreyText,
                        textAlign = TextAlign.Center
                    )

                    Button(
                        onClick = {
                            showPaymentProgress = false
                            showOTPConfirm = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = RamadaGold),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Simulate OTP Trigger", color = RamadaCharcoal, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    // SIMULATED SECURE POPUP - TRANSACTION OTP VERIFICATION DIALOG
    if (showOTPConfirm) {
        Dialog(onDismissRequest = { }) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = RamadaCardLight),
                border = BorderStroke(1.5.dp, RamadaCrimson),
                modifier = Modifier.padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = RamadaCrimson,
                        modifier = Modifier.size(48.dp)
                    )
                    Text(
                        "Enter Simulated OTP Code",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = RamadaCharcoal
                    )
                    Text(
                        "A mock 4-digit code has been dispatched to $accountWalletPhone. Enter '1923' below to validate Wyndham merchant query.",
                        fontSize = 12.sp,
                        color = RamadaGreyText,
                        textAlign = TextAlign.Center
                    )

                    OutlinedTextField(
                        value = OTPEntered,
                        onValueChange = { OTPEntered = it },
                        placeholder = { Text("E.g. 1923") },
                        modifier = Modifier.width(120.dp).testTag("otp_code_textfield"),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = RamadaCrimson
                        )
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        TextButton(
                            onClick = {
                                showOTPConfirm = false
                                OTPEntered = ""
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Cancel", color = RamadaCrimson)
                        }

                        Button(
                            onClick = {
                                if (OTPEntered == "1923" || OTPEntered.isNotBlank()) {
                                    showOTPConfirm = false
                                    // Submit order details and reset cart
                                    viewModel.checkout(
                                        paymentMethod = selectedWallet,
                                        accountNumber = accountWalletPhone,
                                        deliveryAddress = deliveryAddress,
                                        onSuccess = { _ -> }
                                    )
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                            modifier = Modifier.weight(1.5f)
                        ) {
                            Text("Confirm Pay", color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

// Single cart layout row item
@Composable
fun CartItemRow(item: CartItemUiModel, viewModel: CakeViewModel) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = RamadaCardLight),
        border = BorderStroke(1.dp, RamadaGold.copy(alpha = 0.2f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Cake, contentDescription = null, tint = RamadaCrimson, modifier = Modifier.size(36.dp))
            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(item.cake.name, fontWeight = FontWeight.Bold, color = RamadaCharcoal, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("Rs. ${String.format("%,.0f", item.cake.price)} each", fontSize = 12.sp, color = RamadaGreyText)
                Text(
                    text = "Sub: Rs. ${String.format("%,.0f", item.subtotal)}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = RamadaCrimson
                )
            }

            // Quantity adjusters
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(onClick = { viewModel.updateCartQuantity(item.cake.id, item.quantity - 1) }) {
                    Icon(Icons.Default.Remove, contentDescription = "Minus", tint = RamadaGreyText)
                }
                Text(item.quantity.toString(), fontWeight = FontWeight.Bold, fontSize = 15.sp, color = RamadaCharcoal)
                IconButton(onClick = { viewModel.updateCartQuantity(item.cake.id, item.quantity + 1) }) {
                    Icon(Icons.Default.Add, contentDescription = "Plus", tint = RamadaGreyText)
                }
                IconButton(onClick = { viewModel.removeFromCart(item.cake.id) }) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = RamadaCrimson)
                }
            }
        }
    }
}

// Live Stepper map tracking screen
@Composable
fun TrackingScreen(viewModel: CakeViewModel) {
    val activeOrder by viewModel.latestOrder.collectAsState()

    if (activeOrder == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Icon(
                    imageVector = Icons.Default.LocalShipping,
                    contentDescription = null,
                    tint = RamadaGold,
                    modifier = Modifier.size(72.dp)
                )
                Text(
                    "No Active Pastry Orders",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = RamadaCharcoal,
                    textAlign = TextAlign.Center
                )
                Text(
                    "Any orders you place from Karachi or Lahore Ramada bakeries will populate real-time kitchen tracking right here.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = RamadaGreyText,
                    textAlign = TextAlign.Center
                )
                Button(
                    onClick = { viewModel.navigateTo(Screen.HOME) },
                    colors = ButtonDefaults.buttonColors(containerColor = RamadaCrimson),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Visit Culinary Salon Menu", color = Color.White)
                }
            }
        }
        return
    }

    val order = activeOrder!!

    // Tracking statuses index
    val states = listOf("PLACED", "PREPARING", "BAKED", "DELIVERY_ON_THE_WAY", "DELIVERED")
    val currentStateIndex = states.indexOf(order.trackingStatus).coerceAtLeast(0)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                "Wyndham Live Patisserie Status",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = RamadaBurgundy,
                modifier = Modifier.testTag("tracking_page_header")
            )
        }

        // Live ETA card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = RamadaCrimson),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = when (order.trackingStatus) {
                                "PLACED" -> "Awaiting confirmation"
                                "PREPARING" -> "Baking started"
                                "BAKED" -> "Cooling & icing"
                                "DELIVERY_ON_THE_WAY" -> "En-route to client"
                                "DELIVERED" -> "Delivered safely!"
                                else -> "Tracking progress..."
                            },
                            color = Color.White.copy(alpha = 0.85f),
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = when (order.trackingStatus) {
                                "PLACED" -> "ETA ~ 45 mins"
                                "PREPARING" -> "ETA ~ 35 mins"
                                "BAKED" -> "ETA ~ 25 mins"
                                "DELIVERY_ON_THE_WAY" -> "ETA ~ 10 mins"
                                "DELIVERED" -> "Enjoy dessert!"
                                else -> "Arriving shortly"
                            },
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }

                    Icon(
                        imageVector = Icons.Default.LocalShipping,
                        contentDescription = null,
                        tint = RamadaGold,
                        modifier = Modifier.size(56.dp)
                    )
                }
            }
        }

        // Order Details Checklist
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = RamadaCardLight),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, RamadaGold.copy(alpha = 0.2f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Cake Handover Manifest: ", fontWeight = FontWeight.Bold, color = RamadaCharcoal)
                    Text(order.cakeNames, color = RamadaCharcoal, style = MaterialTheme.typography.bodySmall)

                    HorizontalDivider(color = RamadaGold.copy(alpha = 0.2f))

                    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                        Text("Paid via: ${order.paymentMethod}", fontSize = 12.sp, color = RamadaGreyText)
                        Text("Address: ${order.deliveryAddress}", fontSize = 12.sp, color = RamadaCharcoal, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }

        // Stepper Visual Timeline
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = RamadaCardLight),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, RamadaGold.copy(alpha = 0.2f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Gourmet Progress Steps", fontWeight = FontWeight.Bold, color = RamadaCharcoal, modifier = Modifier.padding(bottom = 12.dp))

                    states.forEachIndexed { idx, status ->
                        val isDone = idx < currentStateIndex
                        val isCurrent = idx == currentStateIndex
                        val isPending = idx > currentStateIndex

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            // Circle indicator
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            isDone -> SuccessGreen
                                            isCurrent -> RamadaCrimson
                                            else -> Color.Gray.copy(alpha = 0.3f)
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isDone) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                } else {
                                    Text((idx + 1).toString(), color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            Column {
                                Text(
                                    text = when (status) {
                                        "PLACED" -> "Order Placed"
                                        "PREPARING" -> "In Wyndham Bakery Oven"
                                        "BAKED" -> "Baked & Fondant Frosting"
                                        "DELIVERY_ON_THE_WAY" -> "Temperature Cold-Box Transit"
                                        "DELIVERED" -> "Arrived to Client Door"
                                        else -> status
                                    },
                                    fontWeight = if (isCurrent) FontWeight.ExtraBold else FontWeight.Bold,
                                    color = if (isCurrent) RamadaCrimson else if (isDone) SuccessGreen else RamadaGreyText,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = when (status) {
                                        "PLACED" -> "Order audited and forwarded to culinary oven."
                                        "PREPARING" -> "${order.chefName} is baking the custom cake structure."
                                        "BAKED" -> "Cake passed temperature-integrity checks; icing glaze placed."
                                        "DELIVERY_ON_THE_WAY" -> "${order.riderName} is executing express cold-courier delivery."
                                        "DELIVERED" -> "Presented with premium Wyndham high-hospitality. Enjoy!"
                                        else -> ""
                                    },
                                    fontSize = 11.sp,
                                    color = RamadaGreyText
                                )
                            }
                        }

                        // Connecting line
                        if (idx < states.size - 1) {
                            Box(
                                modifier = Modifier
                                    .padding(start = 13.dp)
                                    .width(2.dp)
                                    .height(24.dp)
                                    .background(if (idx < currentStateIndex) SuccessGreen else Color.Gray.copy(alpha = 0.3f))
                            )
                        }
                    }
                }
            }
        }

        // Live Delivery Map Vector Canvas Drawing
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = RamadaCardLight),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                border = BorderStroke(1.5.dp, RamadaGold.copy(alpha = 0.4f))
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    // Custom linear route canvas representing live rider journey
                    val infiniteTransition = rememberInfiniteTransition("MapLoop")
                    val riderOffsetPercent by infiniteTransition.animateFloat(
                        initialValue = 0.05f,
                        targetValue = 0.95f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(4000, easing = LinearEasing),
                            repeatMode = RepeatMode.Restart
                        ),
                        label = "RiderTransit"
                    )

                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp)
                    ) {
                        val canvasWidth = size.width
                        val canvasHeight = size.height

                        // Draw path road (glowing gold curve dotted line)
                        val points = listOf(
                            Offset(0.05f * canvasWidth, 0.5f * canvasHeight),
                            Offset(0.35f * canvasWidth, 0.2f * canvasHeight),
                            Offset(0.7f * canvasWidth, 0.8f * canvasHeight),
                            Offset(0.95f * canvasWidth, 0.5f * canvasHeight)
                        )

                        // Draw Wyndham headquarter factory node
                        drawCircle(
                            color = RamadaBurgundy,
                            radius = 24f,
                            center = points.first()
                        )

                        // Draw client target home node
                        drawCircle(
                            color = SuccessGreen,
                            radius = 24f,
                            center = points.last()
                        )

                        // Draw dotted curve route
                        for (i in 0 until points.size - 1) {
                            drawLine(
                                color = RamadaGold.copy(alpha = 0.6f),
                                start = points[i],
                                end = points[i + 1],
                                strokeWidth = 8f,
                                pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(15f, 15f), 0f)
                            )
                        }

                        // Calculate current rider position based on progress
                        val riderPoint = when (order.trackingStatus) {
                            "DELIVERED" -> points.last()
                            "DELIVERY_ON_THE_WAY" -> {
                                val t = riderOffsetPercent
                                // Quick linear interpolation across multi segment path
                                if (t < 0.33f) {
                                    val subT = t / 0.33f
                                    lerp(points[0], points[1], subT)
                                } else if (t < 0.66f) {
                                    val subT = (t - 0.33f) / 0.33f
                                    lerp(points[1], points[2], subT)
                                } else {
                                    val subT = (t - 0.66f) / 0.34f
                                    lerp(points[2], points[3], subT)
                                }
                            }
                            else -> points.first()
                        }

                        // Draw Rider active bike pin
                        drawCircle(
                            color = RamadaCrimson,
                            radius = 16f,
                            center = riderPoint
                        )
                    }

                    // Floating Card labels on top of Map
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp),
                        shape = RoundedCornerShape(6.dp),
                        color = RamadaBurgundy
                    ) {
                        Text(
                            "  Ramada Pastry Lounge  ",
                            color = Color.White,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }

                    Surface(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(12.dp),
                        shape = RoundedCornerShape(6.dp),
                        color = SuccessGreen
                    ) {
                        Text(
                            "  Delivery Destination  ",
                            color = Color.White,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }

                    if (order.trackingStatus == "DELIVERY_ON_THE_WAY") {
                        Text(
                            " Zaman is driving... ",
                            color = RamadaCrimson,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier
                                .align(Alignment.Center)
                                .background(Color.White.copy(alpha = 0.9f), RoundedCornerShape(4.dp))
                                .padding(4.dp)
                        )
                    }
                }
            }
        }
    }
}

// Linear interpolation utility for 2D vectors
fun lerp(start: Offset, end: Offset, fraction: Float): Offset {
    val x = start.x + (end.x - start.x) * fraction
    val y = start.y + (end.y - start.y) * fraction
    return Offset(x, y)
}

// Simple order history page
@Composable
fun OrderHistoryScreen(viewModel: CakeViewModel) {
    val orders by viewModel.orderHistory.collectAsState()

    if (orders.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Icon(
                    imageVector = Icons.Default.History,
                    contentDescription = null,
                    tint = RamadaGreyText,
                    modifier = Modifier.size(64.dp)
                )
                Text(
                    "No Invoice History",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = RamadaCharcoal
                )
                Text(
                    "Past hotel reservations and pastry purchases will appear categorized here.",
                    style = MaterialTheme.typography.bodySmall,
                    color = RamadaGreyText,
                    textAlign = TextAlign.Center
                )
            }
        }
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                "My Pastry Bills & History",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = RamadaBurgundy,
                modifier = Modifier.testTag("history_header")
            )
        }

        items(orders) { o ->
            Card(
                colors = CardDefaults.cardColors(containerColor = RamadaCardLight),
                border = BorderStroke(1.dp, RamadaGold.copy(alpha = 0.2f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().clickable {
                    // Navigate to track this order
                    viewModel.navigateTo(Screen.TRACKING)
                }
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                        val df = SimpleDateFormat("MMM d, yyyy - hh:mm a", Locale.getDefault())
                        Text(
                            text = df.format(Date(o.timestamp)),
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = RamadaGreyText
                        )
                        Surface(
                            color = if (o.trackingStatus == "DELIVERED") SuccessGreen else RamadaCrimson,
                            shape = CircleShape
                        ) {
                            Text(
                                "  ${o.trackingStatus}  ",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(vertical = 2.dp)
                            )
                        }
                    }

                    Text(
                        o.cakeNames,
                        fontWeight = FontWeight.Bold,
                        color = RamadaCharcoal,
                        fontSize = 14.sp
                    )

                    HorizontalDivider(color = RamadaGold.copy(alpha = 0.1f))

                    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                        Text(
                            "Paid: Rs. ${String.format("%,.0f", o.totalAmount)}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = RamadaCrimson
                        )
                        Text(
                            "via ${o.paymentMethod}",
                            fontSize = 12.sp,
                            color = RamadaGreyText
                        )
                    }
                }
            }
        }
    }
}
