package com.ducthang.shop

import android.content.Context
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    private lateinit var projectionManager: MediaProjectionManager

    private val screenCaptureLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK && result.data != null) {
            val intent = Intent(this, ScreenCaptureService::class.java).apply {
                putExtra("resultCode", result.resultCode)
                putExtra("data", result.data)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(intent)
            } else {
                startService(intent)
            }
            Toast.makeText(this, "Đã cấp quyền chụp màn hình!", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Bạn chưa cấp quyền chụp màn hình!", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        projectionManager = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager

        setContent {
            DucThangTheme {
                MainScreen(this, projectionManager, screenCaptureLauncher)
            }
        }
    }
}

// Hàm lưu trạng thái vào bộ nhớ máy
fun saveState(context: Context, key: String, value: Boolean) {
    val prefs = context.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
    prefs.edit().putBoolean(key, value).apply()
}

fun loadState(context: Context, key: String, default: Boolean = false): Boolean {
    val prefs = context.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
    return prefs.getBoolean(key, default)
}

fun saveString(context: Context, key: String, value: String) {
    val prefs = context.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
    prefs.edit().putString(key, value).apply()
}

fun loadString(context: Context, key: String, default: String = ""): String {
    val prefs = context.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
    return prefs.getString(key, default) ?: default
}

@Composable
fun MainScreen(context: Context, projectionManager: MediaProjectionManager, launcher: androidx.activity.result.ActivityResultLauncher<Intent>) {
    var selectedTab by remember { mutableIntStateOf(0) }

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFF5F5F5))) {
        // HEADER ĐỎ
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(colors = listOf(Color(0xFFC62828), Color(0xFFB71C1C))))
                .padding(24.dp)
        ) {
            Column {
                Text("Duc Thang Shop", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                Text("Tối ưu Touch & AimLock", color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp)
            }
        }

        // THANH CHUYỂN TAB
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            TabButton("Tối Ưu", selectedTab == 0) { selectedTab = 0 }
            TabButton("AimLock", selectedTab == 1) { selectedTab = 1 }
        }

        // NỘI DUNG TAB
        if (selectedTab == 0) {
            OptimizeTab(context)
        } else {
            AimLockTab(context, projectionManager, launcher)
        }
    }
}

@Composable
fun TabButton(text: String, isSelected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (isSelected) Color(0xFFC62828) else Color.White)
            .clickable { onClick() }
            .padding(horizontal = 24.dp, vertical = 10.dp)
    ) {
        Text(text, color = if (isSelected) Color.White else Color.Black, fontWeight = FontWeight.Bold)
    }
}

// ------------------ TAB 1: TỐI ƯU ------------------
@Composable
fun OptimizeTab(context: Context) {
    var isTouchOptimize by remember { mutableStateOf(loadState(context, "touch_opt")) }
    var isScreenSensitive by remember { mutableStateOf(loadState(context, "screen_sens")) }
    var isCenterTouch by remember { mutableStateOf(loadState(context, "center_touch")) }
    var isSmoothScreen by remember { mutableStateOf(loadState(context, "smooth_screen")) }
    var isSmooth50 by remember { mutableStateOf(loadState(context, "smooth_50")) }
    var isTouchStabilizer by remember { mutableStateOf(loadState(context, "touch_stab")) }

    var expanded by remember { mutableStateOf(false) }
    var selectedGame by remember { mutableStateOf(loadString(context, "selected_game", "Chọn Trò Chơi")) }
    val games = listOf("Free Fire VN", "Free Fire", "Free Fire Max")

    LaunchedEffect(selectedGame) {
        when (selectedGame) {
            "Free Fire VN" -> AimEngine.TARGET_PACKAGE = "com.garena.ffvn"
            "Free Fire" -> AimEngine.TARGET_PACKAGE = "com.dts.freefireth"
            "Free Fire Max" -> AimEngine.TARGET_PACKAGE = "com.dts.freefiremax"
        }
    }

    Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
        SectionHeader("Tối ưu cảm ứng", isDark = false)
        CustomToggleItem("Tối ưu Touch", "Giảm độ trễ chạm", isTouchOptimize) { 
            isTouchOptimize = it; saveState(context, "touch_opt", it) 
        }
        CustomToggleItem("Tối ưu nhạy màn", "Tối ưu thao tác cảm ứng", isScreenSensitive) { 
            isScreenSensitive = it; saveState(context, "screen_sens", it) 
        }
        CustomToggleItem("Căn giữa cảm ứng", "Hiệu chỉnh offset màn hình", isCenterTouch) { 
            isCenterTouch = it; saveState(context, "center_touch", it) 
        }

        Spacer(modifier = Modifier.height(16.dp))
        
        SectionHeader("Làm mượt màn hình", isDark = false)
        CustomToggleItem("Smooth Screen", "Tùy chọn hiển thị giao diện", isSmoothScreen) { 
            isSmoothScreen = it; saveState(context, "smooth_screen", it) 
        }
        CustomToggleItem("Smooth 50%", "Tùy chọn tinh chỉnh cảm ứng", isSmooth50) { 
            isSmooth50 = it; saveState(context, "smooth_50", it) 
        }
        CustomToggleItem("Touch Stabilizer", "Tùy chọn ổn định thao tác chạm", isTouchStabilizer) { 
            isTouchStabilizer = it; saveState(context, "touch_stab", it) 
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        SectionHeader("Áp dụng trò chơi", isDark = false)
        Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            Button(
                onClick = { expanded = true },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Color.LightGray)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(selectedGame, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text("▼", fontSize = 12.sp, color = Color.Gray)
                }
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.background(Color.White)
            ) {
                games.forEach { game ->
                    DropdownMenuItem(
                        text = { Text(game) },
                        onClick = {
                            selectedGame = game
                            saveString(context, "selected_game", game)
                            expanded = false
                            Toast.makeText(context, "Đã áp dụng: $game", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = {
                val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${context.packageName}"))
                context.startActivity(intent)
            },
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828)),
            shape = RoundedCornerShape(16.dp)
        ) { Text("Cấp Quyền Overlay", fontSize = 16.sp, fontWeight = FontWeight.Bold) }
        Spacer(modifier = Modifier.height(32.dp))
    }
}

// ------------------ TAB 2: AIMLOCK ------------------
@Composable
fun AimLockTab(context: Context, projectionManager: MediaProjectionManager, launcher: androidx.activity.result.ActivityResultLauncher<Intent>) {
    var isAimOn by remember { mutableStateOf(loadState(context, "aim_on")) }
    var accessOn by remember { mutableStateOf(loadState(context, "access_on")) }
    var overlayOn by remember { mutableStateOf(loadState(context, "overlay_on")) }

    LaunchedEffect(Unit) {
        AimEngine.enabled = loadState(context, "aim_on")
    }

    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFF121212)).verticalScroll(rememberScrollState()).padding(16.dp)
    ) {
        Text("AIMBOT FREE FIRE VN", color = Color.Green, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))

        Column(modifier = Modifier.fillMaxWidth().background(Color(0xFF2A2A2A), RoundedCornerShape(4.dp)).padding(16.dp)) {
            Row { Text("Accessibility:", color = Color.White, modifier = Modifier.width(120.dp)); Text(if (accessOn) "✔" else "✘", color = if (accessOn) Color.Green else Color.Red) }
            Row { Text("Màn hình:", color = Color.White, modifier = Modifier.width(120.dp)); Text("✔", color = Color.Green) }
            Row { Text("Overlay:", color = Color.White, modifier = Modifier.width(120.dp)); Text(if (overlayOn) "✔" else "✘", color = if (overlayOn) Color.Green else Color.Red) }
        }

        Spacer(modifier = Modifier.height(24.dp))

        AimButton("1. CẤP QUYỀN CHỤP MÀN HÌNH") {
            launcher.launch(projectionManager.createScreenCaptureIntent())
        }
        AimButton("2. BẬT ACCESSIBILITY (VUỐT)") {
            context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            accessOn = true
            saveState(context, "access_on", true)
        }
        AimButton("3. BẬT OVERLAY (NÚT NỔI)") {
            if (!Settings.canDrawOverlays(context)) {
                context.startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${context.packageName}")))
            } else {
                overlayOn = true
                saveState(context, "overlay_on", true)
            }
        }
        AimButton("4. CẤP QUYỀN USAGE ACCESS") {
            context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
        }

        Spacer(modifier = Modifier.height(32.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("KÍCH HOẠT AIMBOT", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Switch(
                checked = isAimOn,
                onCheckedChange = { 
                    isAimOn = it
                    AimEngine.enabled = it
                    saveState(context, "aim_on", it)
                },
                colors = SwitchDefaults.colors(checkedTrackColor = Color.Green)
            )
        }
    }
}

// ------------------ CÁC THÀNH PHẦN UI PHỤ ------------------
@Composable
fun SectionHeader(title: String, isDark: Boolean) {
    Text(
        text = title,
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        color = if (isDark) Color.White else Color(0xFF333333)
    )
}

@Composable
fun CustomToggleItem(title: String, subtitle: String, isChecked: Boolean, onToggle: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .background(Color.White, RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.Black)
            Text(subtitle, fontSize = 13.sp, color = Color.Gray)
        }
        Switch(
            checked = isChecked,
            onCheckedChange = onToggle,
            colors = SwitchDefaults.colors(checkedTrackColor = Color(0xFFC62828))
        )
    }
}

@Composable
fun AimButton(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE0E0E0)),
        shape = RoundedCornerShape(4.dp)
    ) { Text(text, color = Color.Black, fontSize = 14.sp, fontWeight = FontWeight.Bold) }
}

@Composable
fun DucThangTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(primary = Color(0xFFC62828), background = Color(0xFFF5F5F5), surface = Color.White),
        content = content
    )
}idx.activity.result.ActivityResultLauncher<Intent>) {
    var isAimOn by remember { mutableStateOf(loadState(context, "aim_on")) }
    var accessOn by remember { mutableStateOf(loadState(context, "access_on")) }
    var overlayOn by remember { mutableStateOf(loadState(context, "overlay_on")) }

    LaunchedEffect(Unit) {
        AimEngine.enabled = loadState(context, "aim_on")
    }

    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFF121212)).verticalScroll(rememberScrollState()).padding(16.dp)
    ) {
        Text("AIMBOT FREE FIRE VN", color = Color.Green, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))

        Column(modifier = Modifier.fillMaxWidth().background(Color(0xFF2A2A2A), RoundedCornerShape(4.dp)).padding(16.dp)) {
            Row { Text("Accessibility:", color = Color.White, modifier = Modifier.width(120.dp)); Text(if (accessOn) "✔" else "✘", color = if (accessOn) Color.Green else Color.Red) }
            Row { Text("Màn hình:", color = Color.White, modifier = Modifier.width(120.dp)); Text("✔", color = Color.Green) }
            Row { Text("Overlay:", color = Color.White, modifier = Modifier.width(120.dp)); Text(if (overlayOn) "✔" else "✘", color = if (overlayOn) Color.Green else Color.Red) }
        }

        Spacer(modifier = Modifier.height(24.dp))

        AimButton("1. CẤP QUYỀN CHỤP MÀN HÌNH") {
            launcher.launch(projectionManager.createScreenCaptureIntent())
        }
        AimButton("2. BẬT ACCESSIBILITY (VUỐT)") {
            context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            accessOn = true
            saveState(context, "access_on", true)
        }
        AimButton("3. BẬT OVERLAY (NÚT NỔI)") {
            if (!Settings.canDrawOverlays(context)) {
                context.startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${context.packageName}")))
            } else {
                overlayOn = true
                saveState(context, "overlay_on", true)
            }
        }
        AimButton("4. CẤP QUYỀN USAGE ACCESS") {
            context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
        }

        Spacer(modifier = Modifier.height(32.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("KÍCH HOẠT AIMBOT", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Switch(
                checked = isAimOn,
                onCheckedChange = { 
                    isAimOn = it
                    AimEngine.enabled = it
                    saveState(context, "aim_on", it)
                },
                colors = SwitchDefaults.colors(checkedTrackColor = Color.Green)
            )
        }
    }
}

// ------------------ CÁC THÀNH PHẦN UI PHỤ ------------------
@Composable
fun SectionHeader(title: String, isDark: Boolean) {
    Text(
        text = title,
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        color = if (isDark) Color.White else Color(0xFF333333)
    )
}

@Composable
fun CustomToggleItem(title: String, subtitle: String, isChecked: Boolean, onToggle: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .background(Color.White, RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.Black)
            Text(subtitle, fontSize = 13.sp, color = Color.Gray)
        }
        Switch(
            checked = isChecked,
            onCheckedChange = onToggle,
            colors = SwitchDefaults.colors(checkedTrackColor = Color(0xFFC62828))
        )
    }
}

@Composable
fun AimButton(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE0E0E0)),
        shape = RoundedCornerShape(4.dp)
    ) { Text(text, color = Color.Black, fontSize = 14.sp, fontWeight = FontWeight.Bold) }
}

@Composable
fun DucThangTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(primary = Color(0xFFC62828), background = Color(0xFFF5F5F5), surface = Color.White),
        content = content
    )
}-----------
@Composable
fun AimLockTab(context: Context, projectionManager: MediaProjectionManager, launcher: androidx.activity.result.ActivityResultLauncher<Intent>) {
    // Load trạng thái AimBot
    var isAimOn by remember { mutableStateOf(loadState(context, "aim_on")) }
    var accessOn by remember { mutableStateOf(loadState(context, "access_on")) }
    var overlayOn by remember { mutableStateOf(loadState(context, "overlay_on")) }

    // Đồng bộ trạng thái ban đầu cho AimEngine
    LaunchedEffect(Unit) {
        AimEngine.enabled = loadState(context, "aim_on")
    }

    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFF121212)).verticalScroll(rememberScrollState()).padding(16.dp)
    ) {
        Text("AIMBOT FREE FIRE VN", color = Color.Green, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))

        Column(modifier = Modifier.fillMaxWidth().background(Color(0xFF2A2A2A), RoundedCornerShape(4.dp)).padding(16.dp)) {
            Row { Text("Accessibility:", color = Color.White, modifier = Modifier.width(120.dp)); Text(if (accessOn) "✔" else "✘", color = if (accessOn) Color.Green else Color.Red) }
            Row { Text("Màn hình:", color = Color.White, modifier = Modifier.width(120.dp)); Text("✔", color = Color.Green) }
            Row { Text("Overlay:", color = Color.White, modifier = Modifier.width(120.dp)); Text(if (overlayOn) "✔" else "✘", color = if (overlayOn) Color.Green else Color.Red) }
        }

        Spacer(modifier = Modifier.height(24.dp))

        AimButton("1. CẤP QUYỀN CHỤP MÀN HÌNH") {
            launcher.launch(projectionManager.createScreenCaptureIntent())
        }
        AimButton("2. BẬT ACCESSIBILITY (VUỐT)") {
            context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            accessOn = true
            saveState(context, "access_on", true)
        }
        AimButton("3. BẬT OVERLAY (NÚT NỔI)") {
            if (!Settings.canDrawOverlays(context)) {
                context.startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${context.packageName}")))
            } else {
                overlayOn = true
                saveState(context, "overlay_on", true)
            }
        }
        AimButton("4. CẤP QUYỀN USAGE ACCESS") {
            context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
        }

        Spacer(modifier = Modifier.height(32.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("KÍCH HOẠT AIMBOT", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Switch(
                checked = isAimOn,
                onCheckedChange = { 
                    isAimOn = it
                    AimEngine.enabled = it
                    saveState(context, "aim_on", it)
                },
                colors = SwitchDefaults.colors(checkedTrackColor = Color.Green)
            )
        }
    }
}

// ------------------ CÁC THÀNH PHẦN UI PHỤ ------------------
@Composable
fun SectionHeader(title: String, isDark: Boolean) {
    Text(
        text = title,
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        color = if (isDark) Color.White else Color(0xFF333333)
    )
}

@Composable
fun CustomToggleItem(title: String, subtitle: String, isChecked: Boolean, onToggle: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .background(Color.White, RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.Black)
            Text(subtitle, fontSize = 13.sp, color = Color.Gray)
        }
        Switch(
            checked = isChecked,
            onCheckedChange = onToggle,
            colors = SwitchDefaults.colors(checkedTrackColor = Color(0xFFC62828))
        )
    }
}

@Composable
fun AimButton(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE0E0E0)),
        shape = RoundedCornerShape(4.dp)
    ) { Text(text, color = Color.Black, fontSize = 14.sp, fontWeight = FontWeight.Bold) }
}

@Composable
fun DucThangTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(primary = Color(0xFFC62828), background = Color(0xFFF5F5F5), surface = Color.White),
        content = content
    )
}
                overlayOn = true
            }
        }
        AimButton("4. CẤP QUYỀN USAGE ACCESS") {
            context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
        }

        Spacer(modifier = Modifier.height(32.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("KÍCH HOẠT AIMBOT", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Switch(
                checked = isAimOn,
                onCheckedChange = { 
                    isAimOn = it
                    AimEngine.enabled = it
                },
                colors = SwitchDefaults.colors(checkedTrackColor = Color.Green)
            )
        }
    }
}

// ------------------ CÁC THÀNH PHẦN UI PHỤ ------------------
@Composable
fun SectionHeader(title: String, isDark: Boolean) {
    Text(
        text = title,
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        color = if (isDark) Color.White else Color(0xFF333333)
    )
}

@Composable
fun CustomToggleItem(title: String, subtitle: String, isChecked: Boolean, onToggle: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .background(Color.White, RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.Black)
            Text(subtitle, fontSize = 13.sp, color = Color.Gray)
        }
        Switch(
            checked = isChecked,
            onCheckedChange = onToggle,
            colors = SwitchDefaults.colors(checkedTrackColor = Color(0xFFC62828))
        )
    }
}

@Composable
fun AimButton(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE0E0E0)),
        shape = RoundedCornerShape(4.dp)
    ) { Text(text, color = Color.Black, fontSize = 14.sp, fontWeight = FontWeight.Bold) }
}

@Composable
fun DucThangTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(primary = Color(0xFFC62828), background = Color(0xFFF5F5F5), surface = Color.White),
        content = content
    )
}
