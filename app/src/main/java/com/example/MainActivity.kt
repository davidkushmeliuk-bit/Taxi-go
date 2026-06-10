package com.example

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.TaxiDriver
import com.example.data.TaxiOrder
import com.example.ui.RoutePreset
import com.example.ui.TaxiRole
import com.example.ui.TaxiViewModel
import com.example.ui.TaxiViewModelFactory
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                TaxiAppMainScreen()
            }
        }
    }
}

@Composable
fun GlassBackground(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFF2F4F8),
                        Color(0xFFEAEEF4),
                        Color(0xFFE2E9F3)
                    )
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x3B4CA3FF), Color(0x004CA3FF)),
                    center = Offset(size.width * 0.8f, size.height * 0.15f),
                    radius = size.width * 0.75f
                ),
                radius = size.width * 0.75f,
                center = Offset(size.width * 0.8f, size.height * 0.15f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x26E040FB), Color(0x00E040FB)),
                    center = Offset(size.width * 0.15f, size.height * 0.5f),
                    radius = size.width * 0.8f
                ),
                radius = size.width * 0.8f,
                center = Offset(size.width * 0.15f, size.height * 0.5f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x33FFCC00), Color(0x00FFCC00)),
                    center = Offset(size.width * 0.85f, size.height * 0.85f),
                    radius = size.width * 0.6f
                ),
                radius = size.width * 0.6f,
                center = Offset(size.width * 0.85f, size.height * 0.85f)
            )
        }
        content()
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    borderWidth: androidx.compose.ui.unit.Dp = 1.dp,
    shape: RoundedCornerShape = RoundedCornerShape(24.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier,
        shape = shape,
        colors = CardDefaults.cardColors(
            containerColor = Color(0xC0FFFFFF)
        ),
        border = BorderStroke(
            width = borderWidth,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(0x30FFFFFF),
                    Color(0x22000000),
                    Color(0x0D000000)
                )
            )
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaxiAppMainScreen() {
    val context = LocalContext.current
    val app = context.applicationContext as Application
    val viewModel: TaxiViewModel = viewModel(
        factory = TaxiViewModelFactory(app)
    )

    val currentRole by viewModel.currentRole.collectAsStateWithLifecycle()
    val allDrivers by viewModel.allDrivers.collectAsStateWithLifecycle()
    val approvedDrivers by viewModel.approvedDrivers.collectAsStateWithLifecycle()
    val allOrders by viewModel.allOrders.collectAsStateWithLifecycle()
    val pendingOrders by viewModel.pendingOrders.collectAsStateWithLifecycle()
    val selectedDriverId by viewModel.selectedDriverId.collectAsStateWithLifecycle()
    val driverCabinetSelectedId by viewModel.driverCabinetSelectedId.collectAsStateWithLifecycle()
    val currentSelectedDriver by viewModel.currentSelectedDriver.collectAsStateWithLifecycle()
    val passengerActiveOrder by viewModel.passengerActiveOrder.collectAsStateWithLifecycle()
    val driverActiveOrder by viewModel.driverActiveOrder.collectAsStateWithLifecycle()
    val currentOrderDriver by viewModel.currentOrderDriver.collectAsStateWithLifecycle()

    var showAdminPasswordDialog by remember { mutableStateOf(false) }
    var passwordInput by remember { mutableStateOf("") }
    var passwordError by remember { mutableStateOf(false) }
    var showExpandedMap by remember { mutableStateOf(false) }

    GlassBackground {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .testTag("app_root"),
            topBar = {
                TopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .background(Color(0xFFFFCC00), RoundedCornerShape(12.dp))
                                    .border(1.dp, Color(0xFFD97706), RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = "Taxi Go Logo",
                                    tint = Color.Black,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Text(
                                text = "Taxi Go",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Black,
                                    color = Color(0xFF1D1D1F)
                                )
                            )
                        }
                    },
                    actions = {
                        // Ambient quick stats pill
                        Surface(
                            color = Color(0x12000000),
                            shape = RoundedCornerShape(50.dp),
                            border = BorderStroke(1.dp, Color(0x14000000)),
                            modifier = Modifier.padding(end = 12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .background(Color(0xFF4CAF50), CircleShape)
                                )
                                Text(
                                    text = "Активні: ${approvedDrivers.size}",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF1D1D1F)
                                    )
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent
                    )
                )
            },
            bottomBar = {
                NavigationBar(
                    containerColor = Color(0xDCFFFFFF),
                    tonalElevation = 0.dp,
                    modifier = Modifier
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .border(
                            width = 1.dp,
                            brush = Brush.linearGradient(
                                colors = listOf(Color(0x1F000000), Color(0x08000000))
                            ),
                            shape = RoundedCornerShape(24.dp)
                        )
                        .windowInsetsPadding(WindowInsets.navigationBars)
                ) {
                    NavigationBarItem(
                        selected = currentRole == TaxiRole.PASSENGER,
                        onClick = { viewModel.switchRole(TaxiRole.PASSENGER) },
                        icon = { 
                            Icon(
                                imageVector = Icons.Default.Person, 
                                contentDescription = "Passenger tab",
                                tint = if (currentRole == TaxiRole.PASSENGER) Color(0xFF007AFF) else Color(0x8C000000)
                            ) 
                        },
                        label = { 
                            Text(
                                text = "Пасажир", 
                                color = if (currentRole == TaxiRole.PASSENGER) Color(0xFF007AFF) else Color(0x8C000000),
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            ) 
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color(0xFF007AFF),
                            unselectedIconColor = Color(0x8C000000),
                            selectedTextColor = Color(0xFF007AFF),
                            unselectedTextColor = Color(0x8C000000),
                            indicatorColor = Color(0x1A007AFF)
                        ),
                        modifier = Modifier.testTag("tab_passenger")
                    )
                    NavigationBarItem(
                        selected = currentRole == TaxiRole.DRIVER,
                        onClick = { viewModel.switchRole(TaxiRole.DRIVER) },
                        icon = { 
                            Icon(
                                imageVector = Icons.Default.PlayArrow, 
                                contentDescription = "Driver tab",
                                tint = if (currentRole == TaxiRole.DRIVER) Color(0xFF007AFF) else Color(0x8C000000)
                            ) 
                        },
                        label = { 
                            Text(
                                text = "Кабінет Водія", 
                                color = if (currentRole == TaxiRole.DRIVER) Color(0xFF007AFF) else Color(0x8C000000),
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            ) 
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color(0xFF007AFF),
                            unselectedIconColor = Color(0x8C000000),
                            selectedTextColor = Color(0xFF007AFF),
                            unselectedTextColor = Color(0x8C000000),
                            indicatorColor = Color(0x1A007AFF)
                        ),
                        modifier = Modifier.testTag("tab_driver")
                    )
                    NavigationBarItem(
                        selected = currentRole == TaxiRole.ADMIN,
                        onClick = {
                            if (currentRole != TaxiRole.ADMIN) {
                                passwordInput = ""
                                passwordError = false
                                showAdminPasswordDialog = true
                            }
                        },
                        icon = { 
                            Icon(
                                imageVector = Icons.Default.Settings, 
                                contentDescription = "Admin tab",
                                tint = if (currentRole == TaxiRole.ADMIN) Color(0xFF007AFF) else Color(0x8C000000)
                            ) 
                        },
                        label = { 
                            Text(
                                text = "Деск Адміна", 
                                color = if (currentRole == TaxiRole.ADMIN) Color(0xFF007AFF) else Color(0x8C000000),
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            ) 
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color(0xFF007AFF),
                            unselectedIconColor = Color(0x8C000000),
                            selectedTextColor = Color(0xFF007AFF),
                            unselectedTextColor = Color(0x8C000000),
                            indicatorColor = Color(0x1A007AFF)
                        ),
                        modifier = Modifier.testTag("tab_admin")
                    )
                }
            },
            containerColor = Color.Transparent
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                AnimatedContent(
                    targetState = currentRole,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(250)) togetherWith fadeOut(animationSpec = tween(200))
                    },
                    label = "role_navigation_transition"
                ) { role ->
                    when (role) {
                        TaxiRole.PASSENGER -> {
                            PassengerScreenContent(
                                viewModel = viewModel,
                                passengerActiveOrder = passengerActiveOrder,
                                currentOrderDriver = currentOrderDriver,
                                approvedDriversCount = approvedDrivers.size,
                                onEnlargeMap = { showExpandedMap = true }
                            )
                        }
                        TaxiRole.DRIVER -> {
                            DriverScreenContent(
                                viewModel = viewModel,
                                allDrivers = allDrivers,
                                selectedDriverId = driverCabinetSelectedId,
                                currentSelectedDriver = currentSelectedDriver,
                                driverActiveOrder = driverActiveOrder
                            )
                        }
                        TaxiRole.ADMIN -> {
                            AdminScreenContent(
                                viewModel = viewModel,
                                allDrivers = allDrivers,
                                allOrders = allOrders
                            )
                        }
                    }
                }
            }
        }

        if (showAdminPasswordDialog) {
            AlertDialog(
                onDismissRequest = { showAdminPasswordDialog = false },
                title = {
                    Text(
                        text = "Вхід в Панель Адміністратора",
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Введіть пароль адміністратора для отримання доступу:",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFBAC7DB)
                        )
                        OutlinedTextField(
                            value = passwordInput,
                            onValueChange = { 
                                passwordInput = it
                                passwordError = false
                            },
                            label = { Text("Пароль", color = Color(0xBBFFFFFF)) },
                            visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                            singleLine = true,
                            isError = passwordError,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF00D2FF),
                                unfocusedBorderColor = Color(0x3EFFFFFF),
                                focusedLabelColor = Color(0xFF00D2FF),
                                unfocusedLabelColor = Color(0x99FFFFFF),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_password_input")
                        )
                        if (passwordError) {
                            Text(
                                text = "Неправильний пароль! Спробуйте ще раз.",
                                color = Color(0xFFF87171),
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (passwordInput == "1610") {
                                viewModel.switchRole(TaxiRole.ADMIN)
                                showAdminPasswordDialog = false
                                passwordInput = ""
                            } else {
                                passwordError = true
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00D2FF), contentColor = Color.Black),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("admin_password_submit")
                    ) {
                        Text("Підтвердити", fontWeight = FontWeight.Black)
                    }
                },
                dismissButton = {
                    Button(
                        onClick = { showAdminPasswordDialog = false },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = Color.White),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Скасувати", fontWeight = FontWeight.Bold)
                    }
                },
                containerColor = Color(0xFF131525),
                textContentColor = Color.White,
                titleContentColor = Color.White,
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.border(1.dp, Color(0x3EFFFFFF), RoundedCornerShape(24.dp))
            )
        }

        if (showExpandedMap) {
            ExpandedMapDialog(
                viewModel = viewModel,
                onDismiss = { showExpandedMap = false }
            )
        }
    }
}

// ================= PASSENGER SCREEN LAYER =================

fun getPointOnRoute(points: List<Pair<Float, Float>>, progress: Float): Pair<Float, Float> {
    if (points.isEmpty()) return Pair(0.5f, 0.5f)
    if (points.size == 1) return points[0]
    
    val totalSegments = points.size - 1
    val scaledProgress = progress * totalSegments
    val segmentIndex = scaledProgress.toInt().coerceIn(0, totalSegments - 1)
    val segmentProgress = scaledProgress - segmentIndex
    
    val start = points[segmentIndex]
    val end = points[segmentIndex + 1]
    
    val x = start.first + (end.first - start.first) * segmentProgress
    val y = start.second + (end.second - start.second) * segmentProgress
    
    return Pair(x, y)
}

@Composable
fun PassengerScreenContent(
    viewModel: TaxiViewModel,
    passengerActiveOrder: TaxiOrder?,
    currentOrderDriver: TaxiDriver?,
    approvedDriversCount: Int,
    onEnlargeMap: () -> Unit
) {
    val routeIndex by viewModel.selectedRouteIndex.collectAsStateWithLifecycle()
    val customName by viewModel.customPassengerName.collectAsStateWithLifecycle()
    val approvedDrivers by viewModel.approvedDrivers.collectAsStateWithLifecycle()
    val selectedDriverId by viewModel.selectedDriverId.collectAsStateWithLifecycle()
    val currentSelectedDriver by viewModel.currentSelectedDriver.collectAsStateWithLifecycle()
    val passengerTargetDriverId by viewModel.passengerTargetDriverId.collectAsStateWithLifecycle()
    val lastCancelledOrderMessage by viewModel.lastCancelledOrderMessage.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 24.dp, top = 8.dp)
    ) {
        if (lastCancelledOrderMessage != null) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().testTag("cancellation_feedback_banner"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFEE2E2)),
                    border = BorderStroke(1.dp, Color(0xFFFCA5A5))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = Color(0xFFDC2626)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = lastCancelledOrderMessage ?: "",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF991B1B)
                                )
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Спробуйте змінити маршрут або надіслати запит іншому водію.",
                                style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF7F1D1D))
                            )
                        }
                        IconButton(
                            onClick = { viewModel.clearLastCancelledOrderMessage() }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = "Clear feedback message",
                                tint = Color(0xFF991B1B)
                            )
                        }
                    }
                }
            }
        }

        // Dynamic Apple Glass Map: Interactive Coordinate Input or Trip Tracking
        item {
            if (passengerActiveOrder == null) {
                PassengerInteractiveMapPickerCard(
                    viewModel = viewModel,
                    onEnlargeMap = onEnlargeMap
                )
            } else {
                PassengerVisualTrackingCard(
                    order = passengerActiveOrder,
                    assignedDriver = currentOrderDriver,
                    viewModel = viewModel,
                    onEnlargeMap = onEnlargeMap
                )
            }
        }

        // Active Order Status details or order launcher form
        if (passengerActiveOrder != null) {
            item {
                ActivePassengerOrderCard(
                    order = passengerActiveOrder,
                    driver = currentOrderDriver,
                    onCancel = { viewModel.cancelPassengerOrder(passengerActiveOrder.id) }
                )
            }
        } else {
            // Interactive Drivers List on Duty for tracking
            if (approvedDrivers.isNotEmpty()) {
                item {
                    Text(
                        text = "Вільні водії у місті (Оберіть водія для спостереження 📍):",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1D1D1F)
                        ),
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                items(approvedDrivers, key = { it.id }) { driver ->
                    val isSelected = selectedDriverId == driver.id
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.selectDriver(if (isSelected) null else driver.id) }
                            .testTag("passenger_track_driver_${driver.id}"),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) Color(0x1F007AFF) else Color(0xCCFFFFFF)
                        ),
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) Color(0xFF007AFF) else Color(0x14000000)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(
                                        if (driver.isOnDuty) Color(0x1F4CAF50) else Color(0x1FE53935), 
                                        CircleShape
                                    )
                                    .border(1.dp, if (driver.isOnDuty) Color(0xFF4CAF50) else Color(0xFFE53935), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    tint = if (driver.isOnDuty) Color(0xFF2E7D32) else Color(0xFFC62828),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = driver.name,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF1D1D1F)
                                    )
                                )
                                Text(
                                    text = "${driver.carModel} • ${driver.licensePlate}",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = Color(0xFF6E6E73)
                                    )
                                )
                            }
                            
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = if (driver.isOnDuty) "На лінії 🟢" else "Офлайн 💤",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = if (driver.isOnDuty) Color(0xFF2E7D32) else Color(0xFFD32F2F),
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                if (isSelected) {
                                    Text(
                                        text = "СТЕЖЕННЯ АКТИВНЕ",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = Color(0xFF007AFF),
                                            fontWeight = FontWeight.Black
                                        ),
                                        modifier = Modifier.padding(top = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Passenger order launcher form
            item {
                Text(
                    text = "Замовити Швидке Безкоштовне Таксі",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1D1D1F)
                    ),
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "1. Ваше Ім'я",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF007AFF)
                            )
                        )

                        OutlinedTextField(
                            value = customName,
                            onValueChange = { viewModel.customPassengerName.value = it },
                            placeholder = { Text("Олександр", color = Color(0x66000000)) },
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = Color(0xFF1D1D1F)) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("field_passenger_name"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.Black,
                                unfocusedTextColor = Color.Black,
                                focusedBorderColor = Color(0xFF007AFF),
                                unfocusedBorderColor = Color(0x22000000),
                                focusedContainerColor = Color(0x0C000000),
                                unfocusedContainerColor = Color(0x06000000)
                            )
                        )

                        val customPickupX by viewModel.customPickupX.collectAsStateWithLifecycle()
                        val customPickupY by viewModel.customPickupY.collectAsStateWithLifecycle()
                        val customDropoffX by viewModel.customDropoffX.collectAsStateWithLifecycle()
                        val customDropoffY by viewModel.customDropoffY.collectAsStateWithLifecycle()
                        val customPickupName by viewModel.customPickupName.collectAsStateWithLifecycle()
                        val customDropoffName by viewModel.customDropoffName.collectAsStateWithLifecycle()

                        val isCustomSelected = customPickupX != null && customDropoffX != null

                        Text(
                            text = "2. Маршрут поїздки (Усі поїздки безкоштовні 🎁)",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF007AFF)
                            )
                        )

                        if (isCustomSelected) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0x1F007AFF)),
                                border = BorderStroke(1.5.dp, Color(0xFF007AFF))
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier.size(24.dp).background(Color(0xFF4CAF50), CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text("🏁", fontSize = 12.sp, color = Color.White)
                                        }
                                        Text(
                                            text = "Власний маршрут з карти:",
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF1D1D1F)
                                            )
                                        )
                                    }
                                    Text(
                                        text = "📍 Звідки: $customPickupName",
                                        style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF6E6E73))
                                    )
                                    Text(
                                        text = "🚩 Куди: $customDropoffName",
                                        style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF6E6E73))
                                    )
                                    Text(
                                        text = "Вартість: Безкоштовно 🎁",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = Color(0xFF4CAF50),
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                    
                                    TextButton(
                                        onClick = { viewModel.resetCustomPoints() },
                                        contentPadding = PaddingValues(0.dp),
                                        colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFE53935))
                                    ) {
                                        Icon(Icons.Default.Clear, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Скинути та вибрати шаблон", style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }
                        } else {
                            Text(
                                text = "💡 Порада: Натискайте пальцем на карту вище, щоб вказати власне місце на карті!",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = Color(0xAA000000),
                                    fontWeight = FontWeight.Normal
                                ),
                                modifier = Modifier.padding(bottom = 4.dp)
                            )

                            viewModel.routePresets.forEachIndexed { idx, preset ->
                                val isSelected = routeIndex == idx
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(
                                            if (isSelected) Color(0x1F007AFF) else Color(0x0C000000)
                                        )
                                        .border(
                                            width = 1.5.dp,
                                            color = if (isSelected) Color(0xFF007AFF) else Color.Transparent,
                                            shape = RoundedCornerShape(16.dp)
                                        )
                                        .clickable { viewModel.selectedRouteIndex.value = idx }
                                        .padding(12.dp)
                                        .testTag("route_option_$idx"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    RadioButton(
                                        selected = isSelected,
                                        onClick = { viewModel.selectedRouteIndex.value = idx },
                                        colors = RadioButtonDefaults.colors(
                                            selectedColor = Color(0xFF007AFF),
                                            unselectedColor = Color(0x33000000)
                                        )
                                    )

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${preset.pickup} → ${preset.dropoff}",
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF1D1D1F)
                                            )
                                        )
                                        Text(
                                            text = "Вартість: Безкоштовно",
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                color = Color(0xFF4CAF50),
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        )
                                    }

                                    Text(
                                        text = "0 ₴",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Black,
                                            color = Color(0xFF4CAF50)
                                        )
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        val activeDrivers = approvedDrivers.filter { it.isApprovedByAdmin && it.isOnDuty }
                        val activeStateDesc = if (approvedDriversCount == 0) {
                            "Наразі немає затверджених водіїв у мережі. Додайте тестового водія через панель Адміна або зареєструйтесь у Кабінеті!"
                        } else if (activeDrivers.isEmpty()) {
                            "Наразі немає водіїв на лінії (всі офлайн). Зайдіть у Кабінет Водія та натисніть 'Вийти на лінію'!"
                        } else {
                            "Готові скористатись таксі? Запит буде надіслано обраному водію!"
                        }

                        Text(
                            text = activeStateDesc,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = if (approvedDriversCount == 0 || activeDrivers.isEmpty()) Color(0xFFE53935) else Color(0xFF555555),
                                fontWeight = FontWeight.Medium
                            ),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (activeDrivers.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFF9FAFB)),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, Color(0xFFE5E7EB))
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "Оберіть отримувача запиту:",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = Color(0xFF0061A4),
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                    
                                    // Option 1: Broadcast to all active drivers
                                    val isBroadcast = passengerTargetDriverId == null
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (isBroadcast) Color(0xFFE2EBF0) else Color.Transparent)
                                            .clickable { viewModel.selectPassengerTargetDriver(null) }
                                            .padding(6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        RadioButton(
                                            selected = isBroadcast,
                                            onClick = { viewModel.selectPassengerTargetDriver(null) },
                                            colors = RadioButtonDefaults.colors(selectedColor = Color(0xFF0061A4))
                                        )
                                        Text(
                                            text = "Усім вільним водіям 📣",
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                                        )
                                    }

                                    // Option 2: Choose active driver specifically
                                    activeDrivers.forEach { driver ->
                                        val isTargetSelected = passengerTargetDriverId == driver.id
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (isTargetSelected) Color(0xFFD3E4FF) else Color.Transparent)
                                                .clickable { viewModel.selectPassengerTargetDriver(driver.id) }
                                                .padding(6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            RadioButton(
                                                selected = isTargetSelected,
                                                onClick = { viewModel.selectPassengerTargetDriver(driver.id) },
                                                colors = RadioButtonDefaults.colors(selectedColor = Color(0xFF0061A4))
                                            )
                                            Column {
                                                Text(
                                                    text = "Водій ${driver.name} 👤",
                                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                                                )
                                                Text(
                                                    text = "${driver.carModel} • ${driver.licensePlate}",
                                                    style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF4B5563))
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = { viewModel.requestTaxi(passengerTargetDriverId) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .testTag("btn_request_taxi"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFFFCC00),
                                contentColor = Color.Black
                            ),
                            shape = RoundedCornerShape(28.dp),
                            enabled = customName.isNotBlank()
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                modifier = Modifier.padding(end = 8.dp)
                            )
                            Text(
                                text = "Замовити безкоштовно!",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black)
                            )
                        }
                    }
                }
            }
        }
    }
}

// ================= CUSTOM SHARED NAVIGATION MAPS LAYERS =================

fun DrawMapOnCanvas(
    drawScope: androidx.compose.ui.graphics.drawscope.DrawScope,
    sizeW: Float,
    sizeH: Float,
    isSatelliteMode: Boolean,
    myLocationX: Float,
    myLocationY: Float,
    pickupX: Float?,
    pickupY: Float?,
    dropoffX: Float?,
    dropoffY: Float?,
    pathPoints: List<Pair<Float, Float>>?,
    vehicleNode: Pair<Float, Float>?,
    showVehicle: Boolean,
    pulseFraction: Float,
    zoomScale: Float = 1f,
    panOffsetX: Float = 0f,
    panOffsetY: Float = 0f
) {
    with(drawScope) {
        drawContext.canvas.save()
        // Apply panning and zoom centered to the pivot (offset zero relative to local canvas coordinates system)
        drawContext.transform.translate(panOffsetX, panOffsetY)
        drawContext.transform.scale(zoomScale, zoomScale, pivot = Offset.Zero)

        // 1. Draw Background terrain
        if (isSatelliteMode) {
            // High density dark evergreen terrain satellite view
            drawScope.drawRect(color = Color(0xFF0F1E11))
            
            // Deep vegetation textures
            drawScope.drawCircle(color = Color(0xFF132715), radius = (sizeW * 0.45f), center = Offset(sizeW * 0.2f, sizeH * 0.3f))
            drawScope.drawCircle(color = Color(0xFF112313), radius = (sizeW * 0.4f), center = Offset(sizeW * 0.75f, sizeH * 0.65f))
            
            // Draw high-fidelity city streets/alleys mapping matching satellite images
            val verticalStreets = listOf(0.12f, 0.23f, 0.36f, 0.52f, 0.7f, 0.85f)
            val horizontalStreets = listOf(0.14f, 0.28f, 0.41f, 0.58f, 0.74f, 0.89f)
            
            // Draw the dark asphalt roads
            verticalStreets.forEach { xPercent ->
                drawScope.drawLine(
                    color = Color(0xEE1E231F),
                    start = Offset(xPercent * sizeW, 0f),
                    end = Offset(xPercent * sizeW, sizeH),
                    strokeWidth = 6.dp.toPx()
                )
                // White dotted lane divider markings
                var dashY = 0f
                while (dashY < sizeH) {
                    drawScope.drawLine(
                        color = Color(0x4DFFFFFF),
                        start = Offset(xPercent * sizeW, dashY),
                        end = Offset(xPercent * sizeW, dashY + 4.dp.toPx()),
                        strokeWidth = 1.dp.toPx()
                    )
                    dashY += 8.dp.toPx()
                }
            }
            horizontalStreets.forEach { yPercent ->
                drawScope.drawLine(
                    color = Color(0xEE1E231F),
                    start = Offset(0f, yPercent * sizeH),
                    end = Offset(sizeW, yPercent * sizeH),
                    strokeWidth = 6.dp.toPx()
                )
                // White dotted lane divider markings
                var dashX = 0f
                while (dashX < sizeW) {
                    drawScope.drawLine(
                        color = Color(0x4DFFFFFF),
                        start = Offset(dashX, yPercent * sizeH),
                        end = Offset(dashX + 4.dp.toPx(), yPercent * sizeH),
                        strokeWidth = 1.dp.toPx()
                    )
                    dashX += 8.dp.toPx()
                }
            }

            // Draw 27 simulated satellite building footprints with high fidelity wall, roof overlay, and shadow effects
            val buildings = listOf(
                // Left sector
                Triple(0.05f, 0.08f, 0.04f), Triple(0.15f, 0.07f, 0.05f), Triple(0.24f, 0.06f, 0.03f),
                Triple(0.06f, 0.18f, 0.04f), Triple(0.16f, 0.18f, 0.05f), Triple(0.25f, 0.19f, 0.04f),
                Triple(0.05f, 0.32f, 0.04f), Triple(0.14f, 0.33f, 0.05f), Triple(0.23f, 0.34f, 0.03f),
                // Center sector
                Triple(0.42f, 0.15f, 0.04f), Triple(0.48f, 0.12f, 0.03f), Triple(0.55f, 0.18f, 0.04f),
                Triple(0.40f, 0.62f, 0.05f), Triple(0.48f, 0.64f, 0.04f), Triple(0.54f, 0.65f, 0.03f),
                Triple(0.41f, 0.82f, 0.05f), Triple(0.47f, 0.83f, 0.04f), Triple(0.55f, 0.84f, 0.03f),
                // Right sector
                Triple(0.72f, 0.11f, 0.05f), Triple(0.85f, 0.15f, 0.04f), Triple(0.76f, 0.22f, 0.03f),
                Triple(0.81f, 0.32f, 0.04f), Triple(0.74f, 0.40f, 0.05f), Triple(0.88f, 0.38f, 0.03f),
                Triple(0.71f, 0.76f, 0.05f), Triple(0.84f, 0.81f, 0.04f), Triple(0.78f, 0.87f, 0.03f)
            )
            val shadowColor = Color(0x73000000)
            buildings.forEach { (bx, by, bsize) ->
                // Draw drop shadow offset
                drawScope.drawRect(
                    color = shadowColor,
                    topLeft = Offset(bx * sizeW + 2f, by * sizeH + 2f),
                    size = androidx.compose.ui.geometry.Size(bsize * sizeW, bsize * sizeW)
                )
                // Draw satellite side walls
                drawScope.drawRect(
                    color = Color(0xFF242C26),
                    topLeft = Offset(bx * sizeW, by * sizeH),
                    size = androidx.compose.ui.geometry.Size(bsize * sizeW, bsize * sizeW)
                )
                // Draw satellite top roof plate
                drawScope.drawRect(
                    color = Color(0xFF4C5E50),
                    topLeft = Offset(bx * sizeW + 1.dp.toPx(), by * sizeH + 1.dp.toPx()),
                    size = androidx.compose.ui.geometry.Size(bsize * sizeW - 2.dp.toPx(), bsize * sizeW - 2.dp.toPx())
                )
                // Draw small ventilation unit on roof
                drawScope.drawRect(
                    color = Color(0x66FFFFFF),
                    topLeft = Offset(bx * sizeW + (bsize * 0.3f * sizeW), by * sizeH + (bsize * 0.3f * sizeW)),
                    size = androidx.compose.ui.geometry.Size(bsize * 0.35f * sizeW, bsize * 0.35f * sizeW)
                )
            }

            // Dnipro river in Satellite view: deep oceanic blue, high fidelity
            val riverPath = androidx.compose.ui.graphics.Path().apply {
                moveTo(sizeW * 0.5f, 0f)
                cubicTo(sizeW * 0.35f, sizeH * 0.3f, sizeW * 0.65f, sizeH * 0.7f, sizeW * 0.5f, sizeH)
            }
            drawScope.drawPath(path = riverPath, color = Color(0xFFA6E3FF), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 34.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round))
            drawScope.drawPath(path = riverPath, color = Color(0xFF0F324B), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 30.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round))

            // Dense evergreen reservation zones
            drawScope.drawCircle(color = Color(0x661D792B), radius = 50.dp.toPx(), center = Offset(sizeW * 0.2f, sizeH * 0.3f))
            drawScope.drawCircle(color = Color(0x661D792B), radius = 40.dp.toPx(), center = Offset(sizeW * 0.8f, sizeH * 0.7f))

            // Radar current location tracking rings
            drawScope.drawCircle(
                color = Color(0x1A00E5FF),
                radius = 60.dp.toPx() + (pulseFraction * 20.dp.toPx()),
                center = Offset(myLocationX * sizeW, myLocationY * sizeH),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f)
            )

            // Yellow primary highways
            drawScope.drawLine(color = Color(0xFFFBBF24), start = Offset(0f, sizeH * 0.25f), end = Offset(sizeW, sizeH * 0.25f), strokeWidth = 5f, cap = androidx.compose.ui.graphics.StrokeCap.Round)
            drawScope.drawLine(color = Color(0xFFFBBF24), start = Offset(sizeW * 0.35f, 0f), end = Offset(sizeW * 0.35f, sizeH), strokeWidth = 5f, cap = androidx.compose.ui.graphics.StrokeCap.Round)
            
            // Translucent secondary pathways
            drawScope.drawLine(color = Color(0x66FFFFFF), start = Offset(0f, sizeH * 0.65f), end = Offset(sizeW * 0.35f, sizeH * 0.65f), strokeWidth = 2f)
            drawScope.drawLine(color = Color(0x66FFFFFF), start = Offset(sizeW * 0.35f, sizeH * 0.45f), end = Offset(sizeW, sizeH * 0.45f), strokeWidth = 2f)
        } else {
            // High fidelity realistic light map for Ukraine (Vibrant, clear layout)
            // 1. Primary ground land color
            drawScope.drawRect(color = Color(0xFFFAF8F5))

            // 2. Forests & parks (Kyiv hills, botanical gardens, plazas)
            drawScope.drawCircle(color = Color(0xFFE2F4E3), radius = 120.dp.toPx(), center = Offset(sizeW * 0.2f, sizeH * 0.25f))
            drawScope.drawCircle(color = Color(0xFFE2F4E3), radius = 90.dp.toPx(), center = Offset(sizeW * 0.85f, sizeH * 0.8f))
            drawScope.drawRect(color = Color(0xFFEAF5EB), topLeft = Offset(sizeW * 0.05f, sizeH * 0.55f), size = androidx.compose.ui.geometry.Size(110.dp.toPx(), 80.dp.toPx()))

            // 3. Clear, flowing winding Dnipro River (Ukraine)
            val riverPath = androidx.compose.ui.graphics.Path().apply {
                moveTo(sizeW * 0.5f, 0f)
                cubicTo(sizeW * 0.35f, sizeH * 0.3f, sizeW * 0.65f, sizeH * 0.7f, sizeW * 0.5f, sizeH)
            }
            drawScope.drawPath(path = riverPath, color = Color(0xFFB1D8FF), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 32.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round))
            drawScope.drawPath(path = riverPath, color = Color(0xFFD3EAFF), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 24.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round))

            // 4. Urban Plazas & Pedestrian zones (Maidan, Sofiyivska)
            drawScope.drawCircle(color = Color(0xFFEEEEEE), radius = 45.dp.toPx(), center = Offset(sizeW * 0.45f, sizeH * 0.4f)) // Sofiyivska Square
            drawScope.drawCircle(color = Color(0xFFEAEAEA), radius = 35.dp.toPx(), center = Offset(sizeW * 0.62f, sizeH * 0.42f)) // Maidan

            // 5. Light City Streets / Arteries with borders
            val verticalStreets = listOf(0.12f, 0.23f, 0.36f, 0.52f, 0.7f, 0.85f)
            val horizontalStreets = listOf(0.14f, 0.28f, 0.41f, 0.58f, 0.74f, 0.89f)

            // Outer street casings (grey)
            verticalStreets.forEach { xPercent ->
                drawScope.drawLine(
                    color = Color(0xFFE0DBD3),
                    start = Offset(xPercent * sizeW, 0f),
                    end = Offset(xPercent * sizeW, sizeH),
                    strokeWidth = 9.dp.toPx()
                )
            }
            horizontalStreets.forEach { yPercent ->
                drawScope.drawLine(
                    color = Color(0xFFE0DBD3),
                    start = Offset(0f, yPercent * sizeH),
                    end = Offset(sizeW, yPercent * sizeH),
                    strokeWidth = 9.dp.toPx()
                )
            }

            // Inner street asphalt (pure clean white)
            verticalStreets.forEach { xPercent ->
                drawScope.drawLine(
                    color = Color.White,
                    start = Offset(xPercent * sizeW, 0f),
                    end = Offset(xPercent * sizeW, sizeH),
                    strokeWidth = 6.dp.toPx()
                )
            }
            horizontalStreets.forEach { yPercent ->
                drawScope.drawLine(
                    color = Color.White,
                    start = Offset(0f, yPercent * sizeH),
                    end = Offset(sizeW, yPercent * sizeH),
                    strokeWidth = 6.dp.toPx()
                )
            }

            // Yellow Premium highways in Kiev (Chreschatyk, Peremohy Ave)
            drawScope.drawLine(color = Color(0xFFFFEAA7), start = Offset(0f, sizeH * 0.25f), end = Offset(sizeW, sizeH * 0.25f), strokeWidth = 8.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round)
            drawScope.drawLine(color = Color(0xFFFFEAA7), start = Offset(sizeW * 0.35f, 0f), end = Offset(sizeW * 0.35f, sizeH), strokeWidth = 8.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round)

            // 6. Detailed building footprints & courtyards
            val buildings = listOf(
                Triple(0.05f, 0.08f, 0.04f), Triple(0.15f, 0.07f, 0.05f), Triple(0.24f, 0.06f, 0.03f),
                Triple(0.06f, 0.18f, 0.04f), Triple(0.16f, 0.18f, 0.05f), Triple(0.25f, 0.19f, 0.04f),
                Triple(0.05f, 0.32f, 0.04f), Triple(0.14f, 0.33f, 0.05f), Triple(0.23f, 0.34f, 0.03f),
                Triple(0.42f, 0.15f, 0.04f), Triple(0.48f, 0.12f, 0.03f), Triple(0.55f, 0.18f, 0.04f),
                Triple(0.40f, 0.62f, 0.05f), Triple(0.48f, 0.64f, 0.04f), Triple(0.54f, 0.65f, 0.03f),
                Triple(0.41f, 0.82f, 0.05f), Triple(0.47f, 0.83f, 0.04f), Triple(0.55f, 0.84f, 0.03f),
                Triple(0.72f, 0.11f, 0.05f), Triple(0.85f, 0.15f, 0.04f), Triple(0.76f, 0.22f, 0.03f),
                Triple(0.81f, 0.32f, 0.04f), Triple(0.74f, 0.40f, 0.05f), Triple(0.88f, 0.38f, 0.03f),
                Triple(0.71f, 0.76f, 0.05f), Triple(0.84f, 0.81f, 0.04f), Triple(0.78f, 0.87f, 0.03f)
            )

            buildings.forEach { (bx, by, bsize) ->
                // Flat soft gray building footprint card shape
                drawScope.drawRect(
                    color = Color(0xFFE2DDD5),
                    topLeft = Offset(bx * sizeW, by * sizeH),
                    size = androidx.compose.ui.geometry.Size(bsize * sizeW, bsize * sizeW)
                )
                // Building inner details boundary
                drawScope.drawRect(
                    color = Color(0xFFEFECE6),
                    topLeft = Offset(bx * sizeW + 1.dp.toPx(), by * sizeH + 1.dp.toPx()),
                    size = androidx.compose.ui.geometry.Size(bsize * sizeW - 2.dp.toPx(), bsize * sizeW - 2.dp.toPx())
                )
            }
        }

    // A/B route tracing
    if (pickupX != null && dropoffX != null) {
        val path = androidx.compose.ui.graphics.Path().apply {
            moveTo(pickupX * sizeW, pickupY!! * sizeH)
            if (pathPoints != null && pathPoints.size > 2) {
                for (i in 1 until pathPoints.size) {
                    val pt = pathPoints[i]
                    lineTo(pt.first * sizeW, pt.second * sizeH)
                }
            } else {
                val midX = (pickupX + dropoffX) / 2f + 0.05f
                val midY = (pickupY!! + dropoffY!!) / 2f - 0.05f
                quadraticTo(midX * sizeW, midY * sizeH, dropoffX * sizeW, dropoffY * sizeH)
            }
        }
        drawScope.drawPath(path = path, color = if (isSatelliteMode) Color(0x3800D2FF) else Color(0x38007AFF), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 10.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round))
        drawScope.drawPath(path = path, color = if (isSatelliteMode) Color(0xFF00D2FF) else Color(0xFF007AFF), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round))
    }

    // Draw pickup (A)
    pickupX?.let { px ->
        pickupY?.let { py ->
            val capOffset = Offset(px * sizeW, py * sizeH)
            drawScope.drawCircle(color = Color(0x4D34D399), radius = 14.dp.toPx(), center = capOffset)
            drawScope.drawCircle(color = Color(0xFF34D399), radius = 6.dp.toPx(), center = capOffset)
        }
    }

    // Draw dropoff (B)
    dropoffX?.let { dx ->
        dropoffY?.let { dy ->
            val capOffset = Offset(dx * sizeW, dy * sizeH)
            drawScope.drawCircle(color = Color(0x4DF87171), radius = 14.dp.toPx(), center = capOffset)
            drawScope.drawCircle(color = Color(0xFFF87171), radius = 6.dp.toPx(), center = capOffset)
        }
    }

    // Draw exact user location (Ви тут) glowing locator dot
    val myPos = Offset(myLocationX * sizeW, myLocationY * sizeH)
    val circleRadarRadius = 14.dp.toPx() + (pulseFraction * 14.dp.toPx())
    
    drawScope.drawCircle(color = if (isSatelliteMode) Color(0x2F00E5FF) else Color(0x2F007AFF), radius = circleRadarRadius, center = myPos)
    drawScope.drawCircle(color = if (isSatelliteMode) Color(0x5500A2FF) else Color(0x55007AFF), radius = 10.dp.toPx(), center = myPos)
    drawScope.drawCircle(color = if (isSatelliteMode) Color(0xFF00E5FF) else Color(0xFF007AFF), radius = 5.dp.toPx(), center = myPos)
    drawScope.drawCircle(color = Color.White, radius = 2.dp.toPx(), center = myPos)
    drawContext.canvas.restore()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpandedMapDialog(
    viewModel: TaxiViewModel,
    onDismiss: () -> Unit
) {
    val pickupX by viewModel.customPickupX.collectAsStateWithLifecycle()
    val pickupY by viewModel.customPickupY.collectAsStateWithLifecycle()
    val dropoffX by viewModel.customDropoffX.collectAsStateWithLifecycle()
    val dropoffY by viewModel.customDropoffY.collectAsStateWithLifecycle()
    val pickupName by viewModel.customPickupName.collectAsStateWithLifecycle()
    val dropoffName by viewModel.customDropoffName.collectAsStateWithLifecycle()
    val myLocationX by viewModel.myLocationX.collectAsStateWithLifecycle()
    val myLocationY by viewModel.myLocationY.collectAsStateWithLifecycle()
    val isSatellite by viewModel.isSatelliteMode.collectAsStateWithLifecycle()
    val passengerActiveOrder by viewModel.passengerActiveOrder.collectAsStateWithLifecycle()

    val activeOrder = passengerActiveOrder

    var selectModeByA by remember { mutableStateOf(true) }

    // High fidelity pan and zoom controls
    var zoomScale by remember { mutableStateOf(1.0f) }
    var panOffsetX by remember { mutableStateOf(0f) }
    var panOffsetY by remember { mutableStateOf(0f) }

    val infiniteTransition = rememberInfiniteTransition(label = "dialog_pulse")
    val pulseFraction by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseFraction"
    )

    var simulatedSpeed by remember { mutableStateOf(0) }
    var simulatedDistRemaining by remember { mutableStateOf(3.8f) }
    var simulatedEta by remember { mutableStateOf(10) }

    LaunchedEffect(activeOrder?.status) {
        if (activeOrder?.status == "IN_PROGRESS") {
            while(true) {
                simulatedSpeed = (45..62).random()
                if (simulatedDistRemaining > 0.1f) {
                    simulatedDistRemaining -= 0.05f
                }
                if (simulatedDistRemaining < 1.0f) {
                    simulatedEta = 1
                } else {
                    simulatedEta = (simulatedDistRemaining * 2).toInt().coerceAtLeast(1)
                }
                kotlinx.coroutines.delay(2000)
            }
        } else {
            simulatedSpeed = 0
            simulatedDistRemaining = 4.2f
            simulatedEta = 8
        }
    }

    val pathPoints = if (activeOrder == null) {
        null
    } else if (activeOrder.routeIndex == -1) {
        listOf(
            activeOrder.pickupX to activeOrder.pickupY,
            ((activeOrder.pickupX + activeOrder.dropoffX) / 2f + 0.05f) to ((activeOrder.pickupY + activeOrder.dropoffY) / 2f - 0.05f),
            activeOrder.dropoffX to activeOrder.dropoffY
        )
    } else {
        if (activeOrder.routeIndex >= 0 && activeOrder.routeIndex < viewModel.routePresets.size) {
            viewModel.routePresets[activeOrder.routeIndex].pathPoints
        } else {
            listOf(activeOrder.pickupX to activeOrder.pickupY, activeOrder.dropoffX to activeOrder.dropoffY)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xF2080911))
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "ДЕТАЛЬНА КАРТА ПОЇЗДКИ",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                        )
                        Text(
                            text = "Світова система навігації LiquidGlass GPS",
                            style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFFBAC7DB))
                        )
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .background(Color(0x33FFFFFF), CircleShape)
                            .size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close Map",
                            tint = Color.White
                        )
                    }
                }

                Card(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF131525)),
                    border = BorderStroke(1.dp, Color(0x3EFFFFFF))
                ) {
                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                        val widthPx = constraints.maxWidth.toFloat()
                        val heightPx = constraints.maxHeight.toFloat()

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .pointerInput(selectModeByA, zoomScale, panOffsetX, panOffsetY) {
                                    detectTapGestures { offset ->
                                        val visualX = (offset.x - panOffsetX) / zoomScale
                                        val visualY = (offset.y - panOffsetY) / zoomScale
                                        val xPercent = (visualX / widthPx).coerceIn(0f, 1f)
                                        val yPercent = (visualY / heightPx).coerceIn(0f, 1f)

                                        if (activeOrder == null) {
                                            val locName = when {
                                                xPercent < 0.35f && yPercent < 0.35f -> "Залізничний Вокзал 🚉"
                                                xPercent > 0.65f && yPercent < 0.35f -> "Майдан Незалежності 🇺🇦"
                                                xPercent in 0.35f..0.65f && yPercent in 0.35f..0.65f -> "Золоті Ворота 🏛️"
                                                xPercent < 0.35f && yPercent > 0.65f -> "Університет Шевченка 🏫"
                                                xPercent > 0.65f && yPercent > 0.65f -> "Печерська Лавра 🏰"
                                                xPercent in 0.35f..0.65f && yPercent < 0.35f -> "Софійська Площа 🔔"
                                                xPercent in 0.35f..0.65f && yPercent > 0.65f -> "Олімпійський Стадіон ⚽"
                                                else -> "вул. Володимирська, ${((xPercent + yPercent) * 50).toInt()}"
                                            }

                                            if (selectModeByA) {
                                                viewModel.selectCustomPickup(xPercent, yPercent, locName)
                                            } else {
                                                viewModel.selectCustomDropoff(xPercent, yPercent, locName)
                                            }
                                        } else {
                                            viewModel.myLocationX.value = xPercent
                                            viewModel.myLocationY.value = yPercent
                                        }
                                    }
                                }
                                .pointerInput(Unit) {
                                    detectDragGestures { change, dragAmount ->
                                        change.consume()
                                        panOffsetX += dragAmount.x
                                        panOffsetY += dragAmount.y
                                    }
                                }
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                DrawMapOnCanvas(
                                    drawScope = this,
                                    sizeW = size.width,
                                    sizeH = size.height,
                                    isSatelliteMode = isSatellite,
                                    myLocationX = myLocationX,
                                    myLocationY = myLocationY,
                                    pickupX = if (activeOrder != null) activeOrder.pickupX else pickupX,
                                    pickupY = if (activeOrder != null) activeOrder.pickupY else pickupY,
                                    dropoffX = if (activeOrder != null) activeOrder.dropoffX else dropoffX,
                                    dropoffY = if (activeOrder != null) activeOrder.dropoffY else dropoffY,
                                    pathPoints = pathPoints,
                                    vehicleNode = if (activeOrder != null) Pair(activeOrder.pickupX, activeOrder.pickupY) else null,
                                    showVehicle = (activeOrder?.driverId != null),
                                    pulseFraction = pulseFraction,
                                    zoomScale = zoomScale,
                                    panOffsetX = panOffsetX,
                                    panOffsetY = panOffsetY
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(12.dp)
                                    .background(Color(0xD9000000), RoundedCornerShape(12.dp))
                                    .border(1.dp, Color(0x3EFFFFFF), RoundedCornerShape(12.dp))
                                    .clickable { viewModel.isSatelliteMode.value = !isSatellite }
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Settings,
                                    contentDescription = "Layer Switcher",
                                    tint = if (isSatellite) Color(0xFF00D2FF) else Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (isSatellite) "🛰️ СУПУТНИК: УВІМК" else "🗺️ СХЕМАТИЧНА",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Black,
                                        color = if (isSatellite) Color(0xFF00D2FF) else Color.White
                                    )
                                )
                            }

                            // Left controls Column (GPS simulation & Draw My Location)
                            Column(
                                modifier = Modifier
                                    .align(Alignment.CenterStart)
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FloatingActionButton(
                                    onClick = { 
                                        viewModel.myLocationX.value = (20..80).random() / 100f
                                        viewModel.myLocationY.value = (20..80).random() / 100f
                                    },
                                    containerColor = Color(0xD9000000),
                                    contentColor = Color.White,
                                    modifier = Modifier.size(44.dp),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Default.Refresh, contentDescription = "Simulate Moving GPS", modifier = Modifier.size(20.dp))
                                }

                                FloatingActionButton(
                                    onClick = { 
                                        if (activeOrder == null) {
                                            viewModel.selectCustomPickup(myLocationX, myLocationY, "📍 Моє місцезнаходження (GPS)")
                                        }
                                    },
                                    containerColor = Color(0xD9000000),
                                    contentColor = Color(0xFF00D2FF),
                                    modifier = Modifier.size(44.dp),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Default.Place, contentDescription = "Draw My Location", modifier = Modifier.size(20.dp))
                                }
                            }

                            // Right controls Column (ZOOM IN, ZOOM OUT, RESET)
                            Column(
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FloatingActionButton(
                                    onClick = { 
                                        zoomScale = (zoomScale + 0.3f).coerceAtMost(5.0f)
                                    },
                                    containerColor = Color(0xFFFBBF24), // Taxi Go yellow!
                                    contentColor = Color.Black,
                                    modifier = Modifier.size(44.dp),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("+", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                                }

                                FloatingActionButton(
                                    onClick = { 
                                        zoomScale = (zoomScale - 0.3f).coerceAtLeast(1.0f)
                                        if (zoomScale == 1.0f) {
                                            panOffsetX = 0f
                                            panOffsetY = 0f
                                        }
                                    },
                                    containerColor = Color(0xD9000000),
                                    contentColor = Color.White,
                                    modifier = Modifier.size(44.dp),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("-", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                                }

                                FloatingActionButton(
                                    onClick = { 
                                        zoomScale = 1.0f
                                        panOffsetX = 0f
                                        panOffsetY = 0f
                                    },
                                    containerColor = Color(0xD9000000),
                                    contentColor = Color(0xFF00D2FF),
                                    modifier = Modifier.size(44.dp),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = "Reset Zoom",
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            if (activeOrder == null) {
                                Row(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .padding(12.dp)
                                        .background(Color(0xD9000000), RoundedCornerShape(50.dp))
                                        .border(1.dp, Color(0x3EFFFFFF), RoundedCornerShape(50.dp))
                                        .padding(horizontal = 4.dp, vertical = 4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    val activeColor = Color(0xFF34D399)
                                    val passiveColor = Color.Transparent

                                    Surface(
                                        onClick = { selectModeByA = true },
                                        color = if (selectModeByA) activeColor else passiveColor,
                                        shape = RoundedCornerShape(50.dp)
                                    ) {
                                        Text(
                                            text = "📍 Звідки (А)",
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontWeight = FontWeight.Black,
                                                color = if (selectModeByA) Color.Black else Color.White
                                            )
                                        )
                                    }

                                    Surface(
                                        onClick = { selectModeByA = false },
                                        color = if (!selectModeByA) Color(0xFFF87171) else passiveColor,
                                        shape = RoundedCornerShape(50.dp)
                                    ) {
                                        Text(
                                            text = "🚩 Куди (В)",
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontWeight = FontWeight.Black,
                                                color = if (!selectModeByA) Color.Black else Color.White
                                            )
                                        )
                                    }
                                }
                            } else {
                                Text(
                                    text = "Дотик до карти перекомпонує Ваше розташування GPS 📍",
                                    style = MaterialTheme.typography.labelSmall.copy(color = Color(0xBBFFFFFF), fontWeight = FontWeight.Bold),
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .padding(12.dp)
                                        .background(Color(0xB3000000), RoundedCornerShape(8.dp))
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                GlassCard(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "📊 ТЕЛЕМЕТРІЯ ТА ЧІТКИЙ ОГЛЯД МАРШРУТУ",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF00D2FF),
                                letterSpacing = 1.2.sp
                            )
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Точка А (Посадка):", style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFFBAC7DB)))
                                Text(
                                    text = if (activeOrder != null) activeOrder.pickupLocation else (pickupName ?: "Не обрано (торкніться карти)"),
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = Color.White),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Коорд: X: ${"%.2f".format(if (activeOrder != null) activeOrder.pickupX else (pickupX ?: 0f))}, Y: ${"%.2f".format(if (activeOrder != null) activeOrder.pickupY else (pickupY ?: 0f))}",
                                    style = MaterialTheme.typography.labelSmall.copy(color = Color(0x8BFFFFFF))
                                )
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                                Text("Точка Б (Призначення):", style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFFBAC7DB)))
                                Text(
                                    text = if (activeOrder != null) activeOrder.dropoffLocation else (dropoffName ?: "Не обрано (спосіб В)"),
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = Color.White),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Коорд: X: ${"%.2f".format(if (activeOrder != null) activeOrder.dropoffX else (dropoffX ?: 0f))}, Y: ${"%.2f".format(if (activeOrder != null) activeOrder.dropoffY else (dropoffY ?: 0f))}",
                                    style = MaterialTheme.typography.labelSmall.copy(color = Color(0x8BFFFFFF)),
                                    textAlign = TextAlign.End
                                )
                            }
                        }

                        Divider(color = Color(0x19FFFFFF), thickness = 1.dp)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Поточний Статус Поїздки:", style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFFBAC7DB)))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    val statusText = when {
                                        activeOrder == null -> "Планування замовлення"
                                        activeOrder.status == "PENDING" -> "Пошук водія..."
                                        activeOrder.status == "ACCEPTED" -> "Водій у дорозі"
                                        activeOrder.status == "ARRIVED" -> "Вас очікують 🚕"
                                        activeOrder.status == "IN_PROGRESS" -> "У процесі подорожі"
                                        else -> "Диспетчер готовий"
                                    }
                                    val statusColor = when {
                                        activeOrder == null -> Color(0xFFBAC7DB)
                                        activeOrder.status == "PENDING" -> Color(0xFFFBBF24)
                                        activeOrder.status == "ACCEPTED" -> Color(0xFF00D2FF)
                                        activeOrder.status == "ARRIVED" -> Color(0xFF34D399)
                                        activeOrder.status == "IN_PROGRESS" -> Color(0xFF43A047)
                                        else -> Color.White
                                    }

                                    Box(modifier = Modifier.size(8.dp).background(statusColor, CircleShape))
                                    Text(
                                        text = statusText,
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, color = statusColor)
                                    )
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Швидкість", style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFFBAC7DB)))
                                    Text(
                                        text = if (activeOrder?.status == "IN_PROGRESS") "$simulatedSpeed км/год" else "0 км/год",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Black, color = Color(0xFF00D2FF))
                                    )
                                }

                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Дистанція", style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFFBAC7DB)))
                                    Text(
                                        text = if (activeOrder?.status == "IN_PROGRESS") "${"%.1f".format(simulatedDistRemaining)} км" else "---",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Black, color = Color(0xFF34D399))
                                    )
                                }

                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("GPS Супутник", style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFFBAC7DB)))
                                    Text(
                                        text = "З'єднано 🟢",
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, color = Color(0xFF34D399))
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PassengerInteractiveMapPickerCard(
    viewModel: TaxiViewModel,
    onEnlargeMap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pickupX by viewModel.customPickupX.collectAsStateWithLifecycle()
    val pickupY by viewModel.customPickupY.collectAsStateWithLifecycle()
    val dropoffX by viewModel.customDropoffX.collectAsStateWithLifecycle()
    val dropoffY by viewModel.customDropoffY.collectAsStateWithLifecycle()
    val pickupName by viewModel.customPickupName.collectAsStateWithLifecycle()
    val dropoffName by viewModel.customDropoffName.collectAsStateWithLifecycle()
    val myLocationX by viewModel.myLocationX.collectAsStateWithLifecycle()
    val myLocationY by viewModel.myLocationY.collectAsStateWithLifecycle()
    val isSatellite by viewModel.isSatelliteMode.collectAsStateWithLifecycle()

    var selectModeByA by remember { mutableStateOf(true) }

    // local zoom and pan states for home screen map card
    var zoomScale by remember { mutableStateOf(1.0f) }
    var panOffsetX by remember { mutableStateOf(0f) }
    var panOffsetY by remember { mutableStateOf(0f) }

    val infiniteTransition = rememberInfiniteTransition(label = "pulse_picker")
    val pulseFraction by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(310.dp),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0x22111322)),
        border = BorderStroke(
            1.dp,
            Brush.linearGradient(
                colors = listOf(Color(0x4DFFFFFF), Color(0x11FFFFFF))
            )
        )
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .pointerInput(selectModeByA, zoomScale, panOffsetX, panOffsetY) {
                        detectTapGestures(
                            onDoubleTap = {
                                zoomScale = if (zoomScale > 1.0f) 1.0f else 2.2f
                                if (zoomScale == 1.0f) {
                                    panOffsetX = 0f
                                    panOffsetY = 0f
                                }
                            },
                            onTap = { offset ->
                                val visualX = (offset.x - panOffsetX) / zoomScale
                                val visualY = (offset.y - panOffsetY) / zoomScale
                                val xPercent = (visualX / size.width.toFloat()).coerceIn(0f, 1f)
                                val yPercent = (visualY / size.height.toFloat()).coerceIn(0f, 1f)

                                val locName = when {
                                    xPercent < 0.35f && yPercent < 0.35f -> "Залізничний Вокзал 🚉"
                                    xPercent > 0.65f && yPercent < 0.35f -> "Майдан Незалежності 🇺🇦"
                                    xPercent in 0.35f..0.65f && yPercent in 0.35f..0.65f -> "Золоті Ворота 🏛️"
                                    xPercent < 0.35f && yPercent > 0.65f -> "Університет Шевченка 🏫"
                                    xPercent > 0.65f && yPercent > 0.65f -> "Печерська Лавра 🏰"
                                    xPercent in 0.35f..0.65f && yPercent < 0.35f -> "Софійська Площа 🔔"
                                    xPercent in 0.35f..0.65f && yPercent > 0.65f -> "Олімпійський Стадіон ⚽"
                                    else -> "вул. Володимирська, ${((xPercent + yPercent) * 50).toInt()}"
                                }

                                if (selectModeByA) {
                                    viewModel.selectCustomPickup(xPercent, yPercent, locName)
                                    selectModeByA = false
                                } else {
                                    viewModel.selectCustomDropoff(xPercent, yPercent, locName)
                                }
                            }
                        )
                    }
                    .pointerInput(Unit) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            panOffsetX += dragAmount.x
                            panOffsetY += dragAmount.y
                        }
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    DrawMapOnCanvas(
                        drawScope = this,
                        sizeW = size.width,
                        sizeH = size.height,
                        isSatelliteMode = isSatellite,
                        myLocationX = myLocationX,
                        myLocationY = myLocationY,
                        pickupX = pickupX,
                        pickupY = pickupY,
                        dropoffX = dropoffX,
                        dropoffY = dropoffY,
                        pathPoints = null,
                        vehicleNode = null,
                        showVehicle = false,
                        pulseFraction = pulseFraction,
                        zoomScale = zoomScale,
                        panOffsetX = panOffsetX,
                        panOffsetY = panOffsetY
                    )
                }

                Row(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(12.dp)
                        .background(Color(0xD9000000), RoundedCornerShape(50.dp))
                        .border(1.dp, Color(0x3EFFFFFF), RoundedCornerShape(50.dp))
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val activeColor = Color(0xFF00D2FF)
                    val passiveColor = Color.Transparent

                    Surface(
                        onClick = { selectModeByA = true },
                        color = if (selectModeByA) activeColor else passiveColor,
                        shape = RoundedCornerShape(50.dp)
                    ) {
                        Text(
                            text = "📍 Звідки (А)",
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Black,
                                color = if (selectModeByA) Color.Black else Color.White
                            )
                        )
                    }

                    Surface(
                        onClick = { selectModeByA = false },
                        color = if (!selectModeByA) activeColor else passiveColor,
                        shape = RoundedCornerShape(50.dp)
                    ) {
                        Text(
                            text = "🚩 Куди (В)",
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Black,
                                color = if (!selectModeByA) Color.Black else Color.White
                            )
                        )
                    }
                }

                // Interactive Controls Overlay Column
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Fullscreen Button (Yellow "Taxi Go" Highlight)
                    IconButton(
                        onClick = onEnlargeMap,
                        modifier = Modifier
                            .background(Color(0xFFFBBF24), CircleShape)
                            .size(38.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Zoom map picker",
                            tint = Color.Black,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    // Map layer Switcher
                    IconButton(
                        onClick = { viewModel.isSatelliteMode.value = !isSatellite },
                        modifier = Modifier
                            .background(Color(0xD9000000), CircleShape)
                            .border(1.dp, Color(0x3EFFFFFF), CircleShape)
                            .size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Switch to Satellite",
                            tint = if (isSatellite) Color(0xFF00D2FF) else Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    // Zoom In (-)
                    IconButton(
                        onClick = { zoomScale = (zoomScale + 0.3f).coerceAtMost(5.0f) },
                        modifier = Modifier
                            .background(Color(0xD9000000), CircleShape)
                            .border(1.dp, Color(0x3EFFFFFF), CircleShape)
                            .size(32.dp)
                    ) {
                        Text("+", style = MaterialTheme.typography.bodyMedium.copy(color = Color.White, fontWeight = FontWeight.Bold))
                    }

                    // Zoom Out (+)
                    IconButton(
                        onClick = {
                            zoomScale = (zoomScale - 0.3f).coerceAtLeast(1.0f)
                            if (zoomScale == 1.0f) {
                                panOffsetX = 0f
                                panOffsetY = 0f
                            }
                        },
                        modifier = Modifier
                            .background(Color(0xD9000000), CircleShape)
                            .border(1.dp, Color(0x3EFFFFFF), CircleShape)
                            .size(32.dp)
                    ) {
                        Text("-", style = MaterialTheme.typography.bodyMedium.copy(color = Color.White, fontWeight = FontWeight.Bold))
                    }
                }

                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Оберіть точку на карті...",
                        style = MaterialTheme.typography.labelSmall.copy(color = Color(0xAAFFFFFF), fontWeight = FontWeight.Bold),
                        modifier = Modifier
                            .background(Color(0x7F000000), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )

                    Button(
                        onClick = { 
                            // Copy current location directly to Point A
                            viewModel.selectCustomPickup(myLocationX, myLocationY, "📍 Моє місцезнаходження (GPS)")
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xD9000000), contentColor = Color(0xFF00D2FF)),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier
                            .height(28.dp)
                            .border(1.dp, Color(0x22FFFFFF), RoundedCornerShape(8.dp))
                    ) {
                        Text("📍 Я тут за GPS", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0x8D000000))
                    .border(BorderStroke(1.dp, Color(0x19FFFFFF)))
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "📍 Звідки",
                        style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFFBAC7DB), fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = pickupName ?: "Торкніться карти...",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (pickupName != null) Color.White else Color(0x5EFFFFFF)
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                    Text(
                        text = "🚩 Куди",
                        style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFFBAC7DB), fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = dropoffName ?: "Оберіть на карті",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (dropoffName != null) Color.White else Color(0x5EFFFFFF)
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (pickupName != null || dropoffName != null) {
                    IconButton(
                        onClick = { viewModel.resetCustomPoints() },
                        modifier = Modifier.padding(start = 8.dp).size(32.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Delete, contentDescription = "Clear locations", tint = Color(0xFFF87171))
                    }
                }
            }
        }
    }
}

@Composable
fun PassengerVisualTrackingCard(
    order: TaxiOrder,
    assignedDriver: TaxiDriver?,
    viewModel: TaxiViewModel,
    onEnlargeMap: () -> Unit
) {
    val myLocationX by viewModel.myLocationX.collectAsStateWithLifecycle()
    val myLocationY by viewModel.myLocationY.collectAsStateWithLifecycle()
    val isSatellite by viewModel.isSatelliteMode.collectAsStateWithLifecycle()

    var timerTicks by remember { mutableStateOf(0f) }

    // Interactive animated pulse and line dispatch simulation when order is active
    LaunchedEffect(order.status, order.isGpsShared) {
        if (order.status == "IN_PROGRESS" && order.isGpsShared) {
            while (true) {
                kotlinx.coroutines.delay(50)
                timerTicks = (timerTicks + 0.005f) % 1.0f
            }
        } else {
            timerTicks = 0f
        }
    }

    val pathPoints = if (order.routeIndex == -1) {
        listOf(
            order.pickupX to order.pickupY,
            ((order.pickupX + order.dropoffX) / 2f + 0.05f) to ((order.pickupY + order.dropoffY) / 2f - 0.05f),
            order.dropoffX to order.dropoffY
        )
    } else {
        if (order.routeIndex >= 0 && order.routeIndex < viewModel.routePresets.size) {
            viewModel.routePresets[order.routeIndex].pathPoints
        } else {
            listOf(order.pickupX to order.pickupY, order.dropoffX to order.dropoffY)
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "map_tracking_anim")
    val trackingProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "tracking_progress"
    )

    // Only move/animate if GPS is turned on by the driver!
    val activeProgress = if (!order.isGpsShared) {
        0f // Parked/stationary at pickup point A
    } else if (order.status == "IN_PROGRESS") {
        timerTicks
    } else {
        trackingProgress
    }

    val vehicleNode = getPointOnRoute(pathPoints, activeProgress)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(280.dp)
            .clickable { onEnlargeMap() },
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0x22111322)),
        border = BorderStroke(
            1.dp,
            Brush.linearGradient(
                colors = listOf(Color(0x4DFFFFFF), Color(0x11FFFFFF))
            )
        )
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val w = maxWidth
            val h = maxHeight
            val density = androidx.compose.ui.platform.LocalDensity.current

            val vehicleX = with(density) { (vehicleNode.first * w.toPx()).toDp() }
            val vehicleY = with(density) { (vehicleNode.second * h.toPx()).toDp() }

            Canvas(modifier = Modifier.fillMaxSize()) {
                DrawMapOnCanvas(
                    drawScope = this,
                    sizeW = size.width,
                    sizeH = size.height,
                    isSatelliteMode = isSatellite,
                    myLocationX = myLocationX,
                    myLocationY = myLocationY,
                    pickupX = order.pickupX,
                    pickupY = order.pickupY,
                    dropoffX = order.dropoffX,
                    dropoffY = order.dropoffY,
                    pathPoints = pathPoints,
                    vehicleNode = vehicleNode,
                    showVehicle = (order.driverId != null),
                    pulseFraction = trackingProgress
                )
            }

            // Moving Car Emoji on coordinates (only if a driver accepts the trip)
            if (order.driverId != null) {
                Box(
                    modifier = Modifier
                        .offset(x = vehicleX - 18.dp, y = vehicleY - 18.dp)
                        .size(36.dp)
                        .background(Color(0xFFFBBF24), CircleShape)
                        .border(2.dp, Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("🚕", fontSize = 16.sp)
                }
            }

            // High-glass info labels overlaid
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .background(Color(0x73000000), RoundedCornerShape(12.dp))
                            .border(1.dp, Color(0x22FFFFFF), RoundedCornerShape(12.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Column {
                            Text(
                                text = "МОНІТОР ТА КАРТА АКТИВНОСТІ",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF00D2FF),
                                    letterSpacing = 1.sp
                                )
                            )
                            Text(
                                text = when {
                                    order.status == "PENDING" -> "Очікування призначення..."
                                    order.status == "ACCEPTED" -> {
                                        if (!order.isGpsShared) "Очікування підтвердження GPS водія... 📡"
                                        else "Водій прийняв замовлення"
                                    }
                                    order.status == "ARRIVED" -> "Водій прибув за адресою"
                                    order.status == "IN_PROGRESS" -> "У дорозі..."
                                    else -> "Диспетчер готовий"
                                },
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { viewModel.isSatelliteMode.value = !isSatellite },
                            modifier = Modifier
                                .background(Color(0xD9000000), CircleShape)
                                .border(1.dp, Color(0x3EFFFFFF), CircleShape)
                                .size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "Satellite Mode",
                                tint = if (isSatellite) Color(0xFF00D2FF) else Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        IconButton(
                            onClick = onEnlargeMap,
                            modifier = Modifier
                                .background(Color(0xD9000000), CircleShape)
                                .border(1.dp, Color(0x3EFFFFFF), CircleShape)
                                .size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Click to enlarge map",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0x8D000000), RoundedCornerShape(16.dp))
                        .border(1.dp, Color(0x22FFFFFF), RoundedCornerShape(16.dp))
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Звідки:",
                            style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFFBAC7DB))
                        )
                        Text(
                            text = order.pickupLocation,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Куди:",
                            style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFFBAC7DB))
                        )
                        Text(
                            text = order.dropoffLocation,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ActivePassengerOrderCard(
    order: TaxiOrder,
    driver: TaxiDriver?,
    onCancel: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("active_passenger_order_card"),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFD3E4FF)),
        border = BorderStroke(1.dp, Color(0xFFBAC7DB))
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Активна поїздка",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = Color(0xFF001D36),
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = "Поїздка #${order.id}",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF001D36)
                        )
                    )
                }

                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, Color(0xFFBAC7DB))
                ) {
                    Text(
                        text = when (order.status) {
                            "PENDING" -> "Очікує водія..."
                            "ACCEPTED" -> "Водій їде"
                            "ARRIVED" -> "Водій під'їхав"
                            "IN_PROGRESS" -> "Рухаємось"
                            else -> order.status
                        },
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF001D36)
                        )
                    )
                }
            }

            // Driver detail layout (just driver visual card if approved by admin)
            if (driver != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Driver avatar circle
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(Color(0xFFBAC7DB), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "Driver Avatar",
                                tint = Color(0xFF001D36),
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Водій: ${driver.name}",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF1B1B1F)
                                )
                            )
                            Text(
                                text = "${driver.carModel} • ${driver.licensePlate}",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = Color(0xFF4b5563),
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFFFFFD54F)
                        ) {
                            Text(
                                text = "Схвалено",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color.Black,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            } else {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.6f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = Color(0xFF0061A4),
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Пошук схваленого водія в системі...",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF001D36)
                            )
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Тариф",
                        style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF001D36))
                    )
                    Text(
                        text = "0.00 ₴ (Безкоштовно 🎉)",
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF4CAF50)
                        )
                    )
                }

                Button(
                    onClick = onCancel,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFE53935),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.testTag("btn_cancel_passenger_order")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Скасувати поїздку",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}


// ================= DRIVER SCREEN LAYER =================

@Composable
fun DriverScreenContent(
    viewModel: TaxiViewModel,
    allDrivers: List<TaxiDriver>,
    selectedDriverId: Int?,
    currentSelectedDriver: TaxiDriver?,
    driverActiveOrder: TaxiOrder?
) {
    var regName by remember { mutableStateOf("") }
    var regCar by remember { mutableStateOf("") }
    var regPlate by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 24.dp, top = 8.dp)
    ) {
        item {
            Text(
                text = "Дистанційний Кабінет Водія",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF1A1C1E)
                )
            )
        }

        // Section to select who is logged in or register
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFE1E2E9))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Оберіть свій аккаунт водія:",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0061A4)
                        )
                    )

                    if (allDrivers.isEmpty()) {
                        Text(
                            text = "Наразі немає доданих водіїв. Будь ласка, зареєструйтесь за допомогою форми нижче!",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = Color(0xFF9CA3AF),
                                fontWeight = FontWeight.Medium
                            ),
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp)
                        )
                    } else {
                        // Dropdown or scrollable choice of drivers
                        allDrivers.forEach { driver ->
                            val isSelected = selectedDriverId == driver.id
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) Color(0xFFD3E4FF) else Color(0xFFF4F5FA))
                                    .clickable { viewModel.selectDriverCabinet(driver.id) }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(
                                            if (driver.isApprovedByAdmin) Color(0xFF4CAF50) else Color(0xFFFFD54F),
                                            CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Person,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = driver.name,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Text(
                                        text = "${driver.carModel} • ${driver.licensePlate}",
                                        style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF4b5563))
                                    )
                                }

                                // Approval badge
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (driver.isApprovedByAdmin) Color(0xFFD4EDDA) else Color(0xFFFFF3CD)
                                ) {
                                    Text(
                                        text = if (driver.isApprovedByAdmin) "Схвалено" else "Очікує адміна",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = if (driver.isApprovedByAdmin) Color(0xFF155724) else Color(0xFF856404),
                                            fontWeight = FontWeight.Bold
                                        ),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Active driver controls or registration
        if (currentSelectedDriver != null) {
            item {
                Text(
                    text = "Робоча панель: ${currentSelectedDriver.name}",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1A1C1E)
                    )
                )
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFE1E2E9))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Check if approved
                        if (!currentSelectedDriver.isApprovedByAdmin) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3CD)),
                                border = BorderStroke(1.dp, Color(0xFFFFEBAA))
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Warning,
                                        contentDescription = null,
                                        tint = Color(0xFF856404)
                                    )
                                    Text(
                                        text = "Ваш профіль очікує дозволу адміністратора. Перейдіть до вкладки 'Адмін-схвалення', щоб активувати цей профіль водія!",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = Color(0xFF856404),
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                            }
                        } else {
                            // Approved. Switch duty state
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "Зміна водія",
                                        style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF4b5563))
                                    )
                                    Text(
                                        text = if (currentSelectedDriver.isOnDuty) "Ви на лінії 🟢 " else "Офлайн 🔴",
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = if (currentSelectedDriver.isOnDuty) Color(0xFF4CAF50) else Color(0xFFE53935)
                                        )
                                    )
                                }

                                Button(
                                    onClick = { viewModel.toggleDriverDuty(currentSelectedDriver.id) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (currentSelectedDriver.isOnDuty) Color(0xFFE53935) else Color(0xFF4CAF50)
                                    )
                                ) {
                                    Text(
                                        text = if (currentSelectedDriver.isOnDuty) "Зійти з лінії" else "Вийти на лінію",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                                    )
                                }
                            }

                            HorizontalDivider(color = Color(0xFFE1E2E9))

                            // Interactive orders notification system
                            if (currentSelectedDriver.isOnDuty) {
                                if (driverActiveOrder != null) {
                                    DriverOrderNotificationBox(
                                        order = driverActiveOrder,
                                        driverId = currentSelectedDriver.id,
                                        viewModel = viewModel
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 12.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            CircularProgressIndicator(
                                                color = Color(0xFF0061A4),
                                                modifier = Modifier.size(32.dp)
                                            )
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text(
                                                text = "Очікуємо на замовлення пасажирів...",
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    color = Color(0xFF4b5563),
                                                    fontWeight = FontWeight.Medium
                                                )
                                            )
                                        }
                                    }
                                }
                            } else {
                                Text(
                                    text = "Вийдіть на лінію, щоб отримувати сповіщення про замовлення та маршрути клієнтів!",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = Color(0xFF4b5563)
                                    ),
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }
        }

        // Form to register a new driver
        item {
            Text(
                text = "Додати / Зареєструвати водія",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1A1C1E)
                )
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFE1E2E9))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Новий аккаунт водія",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0061A4)
                        )
                    )

                    OutlinedTextField(
                        value = regName,
                        onValueChange = { regName = it },
                        label = { Text("Ім'я водія") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("field_driver_name")
                    )

                    OutlinedTextField(
                        value = regCar,
                        onValueChange = { regCar = it },
                        label = { Text("Автомобіль (напр. Skoda Octavia)") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("field_driver_car")
                    )

                    OutlinedTextField(
                        value = regPlate,
                        onValueChange = { regPlate = it },
                        label = { Text("Номерний знак автомобіля (напр. KA 1122 CE)") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("field_driver_plate")
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = {
                            viewModel.registerNewDriver(regName, regCar, regPlate)
                            regName = ""
                            regCar = ""
                            regPlate = ""
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("btn_register_driver"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF0061A4),
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        enabled = regName.isNotBlank() && regCar.isNotBlank() && regPlate.isNotBlank()
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Подати заявку на роботу",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DriverOrderNotificationBox(
    order: TaxiOrder,
    driverId: Int,
    viewModel: TaxiViewModel
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("driver_order_notification_box"),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFD54F).copy(alpha = 0.15f)),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(2.dp, Color(0xFFFFD54F))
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
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(Color(0xFFE53935), CircleShape)
                    )
                    Text(
                        text = "НОВЕ ЗАМОВЛЕННЯ 🎉",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF101115)
                        )
                    )
                }

                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "Безкоштовно",
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = Color(0xFF4CAF50),
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }

            Text(
                text = "Маршрут поїздки:",
                style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF4b5563))
            )

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = Color(0xFF0061A4),
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "${order.pickupLocation} → ${order.dropoffLocation}",
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.ExtraBold)
                )
            }

            Text(
                text = "Клієнт: ${order.passengerName}",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Action dispatcher depending on current status of the order
            when (order.status) {
                "PENDING" -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { viewModel.acceptOrder(order.id, driverId) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("btn_accept_order_${order.id}"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(text = "Прийняти ✅", fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { viewModel.rejectPendingOrder(order.id) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935)),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("btn_decline_order_${order.id}"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(text = "Відхилити ❌", fontWeight = FontWeight.Bold)
                        }
                    }
                }
                "ACCEPTED" -> {
                    if (!order.isGpsShared) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3CD)),
                            border = BorderStroke(1.dp, Color(0xFFFFD54F))
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Warning,
                                        contentDescription = null,
                                        tint = Color(0xFF856404)
                                    )
                                    Text(
                                        text = "Потрібно підтвердити GPS перед поїздкою!",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF856404)
                                        )
                                    )
                                }
                                Text(
                                    text = "Дозволити трансляцію геолокації пасажиру, щоб пасажир бачив ваше точне місцезнаходження на карті.",
                                    style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF856404)),
                                    textAlign = TextAlign.Center
                                )
                                Button(
                                    onClick = { viewModel.shareGpsForOrder(order.id) },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFBBF24), contentColor = Color.Black),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(imageVector = Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Поділитися геолокацією 📡", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFFE8F5E9), RoundedCornerShape(8.dp))
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = Color(0xFF4CAF50),
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "Трансляція геолокації активована! 📡🟢",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF2E7D32)
                                    )
                                )
                            }
                            Button(
                                onClick = { viewModel.updateOrderStatus(order.id, "ARRIVED") },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0061A4)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("btn_arrived_order_${order.id}"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(text = "Я на місці 📍", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                "ARRIVED" -> {
                    Button(
                        onClick = { viewModel.updateOrderStatus(order.id, "IN_PROGRESS") },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0061A4)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("btn_start_order_${order.id}"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(text = "Почати поїздку 🚀", fontWeight = FontWeight.Bold)
                    }
                }
                "IN_PROGRESS" -> {
                    Button(
                        onClick = { viewModel.updateOrderStatus(order.id, "COMPLETED") },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("btn_complete_order_${order.id}"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(text = "Завершити поїздку 🏁", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}


// ================= ADMIN SCREEN LAYER =================

@Composable
fun AdminScreenContent(
    viewModel: TaxiViewModel,
    allDrivers: List<TaxiDriver>,
    allOrders: List<TaxiOrder>
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 24.dp, top = 8.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Адміністративне Управління",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF1A1C1E)
                    )
                )

                // Add pre-approved direct tester driver button
                Button(
                    onClick = {
                        viewModel.registerNewDriver("Тестовий Водій", "Nissan Leaf 电", "KA 9988 CE")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFBAC7DB)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "+ Тест-Водій",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, color = Color.Black)
                    )
                }
            }
        }

        // Section: Pending Approvals Queue
        val pendingApprovals = allDrivers.filter { !it.isApprovedByAdmin }

        item {
            Text(
                text = "Заявки на схвалення водіїв (${pendingApprovals.size})",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1A1C1E)
                )
            )
        }

        if (pendingApprovals.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF4F5FA))
                ) {
                    Text(
                        text = "Черга порожня. Немає водіїв на схвалення.",
                        style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFF9CA3AF)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            items(pendingApprovals, key = { it.id }) { driver ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_driver_card_${driver.id}"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFE1E2E9))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(Color(0xFFFFD54F), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Person, contentDescription = null, tint = Color.Black)
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = driver.name,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "${driver.carModel} • ${driver.licensePlate}",
                                style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF4b5563))
                            )
                        }

                        // Admin actions
                        Button(
                            onClick = { viewModel.approveDriver(driver.id) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.testTag("btn_approve_driver_${driver.id}")
                        ) {
                            Text(text = "Схвалити 👍", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold))
                        }
                    }
                }
            }
        }

        // Section: Active Fleet (Approved Drivers)
        val approvedFleet = allDrivers.filter { it.isApprovedByAdmin }

        item {
            Text(
                text = "Активна база водіїв (${approvedFleet.size})",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1A1C1E)
                )
            )
        }

        if (approvedFleet.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF4F5FA))
                ) {
                    Text(
                        text = "Немає схвалених водіїв. Схваліть когось вище!",
                        style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFF9CA3AF)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            items(approvedFleet, key = { it.id }) { driver ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFE1E2E9))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(Color(0xFF0061A4), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Person, contentDescription = null, tint = Color.White)
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = driver.name,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "${driver.carModel} • ${driver.licensePlate}",
                                style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF4b5563))
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (driver.isOnDuty) "Статус: В роботі 🟢" else "Статус: Офлайн 💤",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = if (driver.isOnDuty) Color(0xFF4CAF50) else Color(0xFFE53935)
                                )
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            // Revoke approval
                            IconButton(
                                onClick = { viewModel.revokeDriverApproval(driver.id) },
                                modifier = Modifier.testTag("btn_revoke_driver_${driver.id}")
                            ) {
                                Icon(Icons.Default.Warning, contentDescription = "Revoke", tint = Color(0xFFFFD54F))
                            }

                            // Delete completely
                            IconButton(
                                onClick = { viewModel.deleteDriver(driver.id) },
                                modifier = Modifier.testTag("btn_delete_driver_${driver.id}")
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFE53935))
                            }
                        }
                    }
                }
            }
        }

        // Section: System Simulator Logs & Actions
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFD3E4FF).copy(alpha = 0.5f)),
                border = BorderStroke(1.dp, Color(0xFFBAC7DB))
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
                        Text(
                            text = "Симулятор поїздок",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        Button(
                            onClick = { viewModel.clearOrdersHistory() },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935)),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(text = "Очистити поїздки", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold))
                        }
                    }

                    if (allOrders.isEmpty()) {
                        Text(
                            text = "Жодних поїздок у системі ще не створено.",
                            style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF4b5563))
                        )
                    } else {
                        // Display order logs
                        allOrders.take(5).forEach { order ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color.White, RoundedCornerShape(8.dp))
                                    .padding(8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${order.passengerName}: ${order.pickupLocation} -> ${order.dropoffLocation}",
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "Тариф: Безкоштовно (0 ₴)",
                                        style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF4CAF50))
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = when (order.status) {
                                        "PENDING" -> Color(0xFFFFF3CD)
                                        "COMPLETED" -> Color(0xFFD4EDDA)
                                        "CANCELLED" -> Color(0xFFF8D7DA)
                                        else -> Color(0xFFD1ECF1)
                                    }
                                ) {
                                    Text(
                                        text = order.status,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = Color.Black
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
