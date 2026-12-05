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
    var isTouchOptimize by remember { mutableStateOf(false) }
    var isScreenSensitive by remember { mutableStateOf(false) }
    var isCenterTouch by remember { mutableStateOf(false) }
    var isSmoothScreen by remember { mutableStateOf(false) }
    var isSmooth50 by remember { mutableStateOf(false) }
    var isTouchStabilizer by remember { mutableStateOf(false) }

    // Game Selector
    var expanded by remember { mutableStateOf(false) }
    var selectedGame by remember { mutableStateOf("Chọn Trò Chơi") }
    val games = listOf("Free Fire VN", "Free Fire", "Free Fire Max")

    Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
        SectionHeader("Tối ưu cảm ứng", isDark = false)
        CustomToggleItem("Tối ưu Touch", "Giảm độ trễ chạm", isTouchOptimize) { isTouchOptimize = it }
        CustomToggleItem("Tối ưu nhạy màn", "Tối ưu thao tác cảm ứng", isScreenSensitive) { isScreenSensitive = it }
        CustomToggleItem("Căn giữa cảm ứng", "Hiệu chỉnh offset màn hình", isCenterTouch) { isCenterTouch = it }

        Spacer(modifier = Modifier.height(16.dp))
        
        SectionHeader("Làm mượt màn hình", isDark = false)
        CustomToggleItem("Smooth Screen", "Tùy chọn hiển thị giao diện", isSmoothScreen) { isSmoothScreen = it }
        CustomToggleItem("Smooth 50%", "Tùy chọn tinh chỉnh cảm ứng", isSmooth50) { isSmooth50 = it }
        CustomToggleItem("Touch Stabilizer", "Tùy chọn ổn định thao tác chạm", isTouchStabilizer) { isTouchStabilizer = it }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // PHẦN ÁP DỤNG TRÒ CHƠI
        SectionHeader("Áp dụng trò chơi", isDark = false)
        Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            Button(
                onClick = { expanded = true },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color.LightGray)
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
    var isAimOn by remember { mutableStateOf(false) }
    var accessOn by remember { mutableStateOf(false) }
    var overlayOn by remember { mutableStateOf(false) }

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
        }
        AimButton("3. BẬT OVERLAY (NÚT NỔI)") {
            if (!Settings.canDrawOverlays(context)) {
                context.startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${context.packageName}")))
            } else {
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
