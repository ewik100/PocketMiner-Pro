package com.ewik100.pocketminer

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.hardware.usb.UsbManager
import android.os.Build
import android.os.Process
import android.os.SystemClock
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.max

private val Bg = Color(0xFF080A0E)
private val Panel = Color(0xFF151A22)
private val Red = Color(0xFFFF4652)
private val Muted = Color(0xFF929CAB)
private val White = Color(0xFFF4F6F8)
private val Green = Color(0xFF58D6A0)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { PocketMinerApp() }
    }
}

private data class DeviceStats(val appCpu: Int = 0, val battery: Int = -1, val batteryTemp: Float = Float.NaN, val cores: Int = Runtime.getRuntime().availableProcessors())

private fun readBattery(context: Context): Pair<Int, Float> {
    val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
    val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
    val percent = if (level >= 0 && scale > 0) (level * 100) / scale else -1
    val temp = intent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1) ?: -1
    return percent to if (temp >= 0) temp / 10f else Float.NaN
}

@Composable
private fun PocketMinerApp() {
    var page by remember { mutableIntStateOf(0) }
    MaterialTheme(colorScheme = darkColorScheme(primary = Red, background = Bg, surface = Panel, onPrimary = White, onBackground = White, onSurface = White)) {
        Scaffold(containerColor = Bg, bottomBar = {
            NavigationBar(containerColor = Panel) {
                val labels = listOf("Обзор", "Устройства", "Статистика", "Настройки")
                val icons = listOf(Icons.Default.Home, Icons.Default.Devices, Icons.Default.Timeline, Icons.Default.Settings)
                labels.forEachIndexed { i, label ->
                    NavigationBarItem(selected = page == i, onClick = { page = i }, icon = { Icon(icons[i], label) }, label = { Text(label, fontSize = 10.sp) })
                }
            }
        }) { padding ->
            when (page) {
                0 -> Overview(Modifier.padding(padding))
                1 -> Devices(Modifier.padding(padding))
                2 -> Stats(Modifier.padding(padding))
                else -> SettingsPage(Modifier.padding(padding))
            }
        }
    }
}

@Composable
private fun Header(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("POCKETMINER PRO", color = Red, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp)
        Text(title, color = White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Text(subtitle, color = Muted, fontSize = 12.sp)
    }
}

@Composable
private fun rememberDeviceStats(): DeviceStats {
    val context = androidx.compose.ui.platform.LocalContext.current
    var stats by remember { mutableStateOf(DeviceStats()) }
    LaunchedEffect(Unit) {
        var lastCpu = Process.getElapsedCpuTime()
        var lastWall = SystemClock.elapsedRealtime()
        while (true) {
            delay(2000)
            val cpuNow = Process.getElapsedCpuTime()
            val wallNow = SystemClock.elapsedRealtime()
            val wallDelta = max(1L, wallNow - lastWall)
            val cpuDelta = max(0L, cpuNow - lastCpu)
            val cpuPercent = ((cpuDelta.toDouble() / wallDelta.toDouble()) * 100.0).toInt().coerceIn(0, 100)
            val batteryData = readBattery(context)
            stats = DeviceStats(cpuPercent, batteryData.first, batteryData.second)
            lastCpu = cpuNow
            lastWall = wallNow
        }
    }
    return stats
}

@Composable
private fun Overview(modifier: Modifier) {
    val stats = rememberDeviceStats()
    Column(modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Header("Панель устройства", "Реальная диагностика телефона • без майнинга")
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(24.dp)) {
            Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                MinerAvatar()
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("ЛОКАЛЬНЫЙ МОНИТОР", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp)
                    Text(Build.MANUFACTURER + " " + Build.MODEL, color = White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("Устройство активно", color = Green, fontSize = 11.sp)
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Metric("Нагрузка приложения", stats.appCpu.toString() + "%", "CPU process", Modifier.weight(1f))
            Metric("Батарея", if (stats.battery >= 0) stats.battery.toString() + "%" else "Н/Д", "Уровень заряда", Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Metric("Температура батареи", if (stats.batteryTemp.isNaN()) "Н/Д" else stats.batteryTemp.toString() + " °C", "Датчик Android", Modifier.weight(1f))
            Metric("Ядра CPU", stats.cores.toString(), "Доступно системе", Modifier.weight(1f))
        }
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(20.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Состояние вычислений", color = White, fontWeight = FontWeight.SemiBold)
                LinearProgressIndicator(progress = { stats.appCpu / 100f }, modifier = Modifier.fillMaxWidth(), color = Red, trackColor = Bg)
                Text("Измеряется CPU-время самого приложения. Это не хешрейт и не майнинг.", color = Muted, fontSize = 11.sp)
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
            Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Devices, null, tint = Red, modifier = Modifier.size(25.dp))
                Spacer(Modifier.width(10.dp))
                Column {
                    Text("USB / внешний компьютер", color = White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Text("Пока доступен только статус подключения; управление не настроено.", color = Muted, fontSize = 11.sp)
                }
            }
        }
        Text("Обновление показателей каждые 2 секунды • доход и хешрейт не подделываются", color = Muted, fontSize = 10.sp)
    }
}

@Composable
private fun MinerAvatar() {
    val transition = rememberInfiniteTransition(label = "avatar")
    val pulse by transition.animateFloat(initialValue = 0.88f, targetValue = 1.06f, animationSpec = infiniteRepeatable(tween(1500, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "pulse")
    Canvas(Modifier.size(82.dp)) {
        val c = Offset(size.width / 2, size.height / 2)
        drawCircle(Brush.radialGradient(listOf(Color(0xFF5A2029), Color(0xFF21151C), Bg), center = c, radius = size.minDimension / 2), radius = size.minDimension / 2)
        drawCircle(Red.copy(alpha = .18f), radius = size.minDimension * .39f * pulse, center = c)
        drawCircle(Red, radius = size.minDimension * .28f, center = c, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3.dp.toPx()))
        drawCircle(White, radius = size.minDimension * .09f, center = c)
        drawLine(Red, Offset(c.x - 20.dp.toPx(), c.y + 22.dp.toPx()), Offset(c.x + 20.dp.toPx(), c.y + 22.dp.toPx()), strokeWidth = 3.dp.toPx(), cap = StrokeCap.Round)
    }
}

@Composable
private fun Metric(title: String, value: String, caption: String, modifier: Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(title, color = Muted, fontSize = 10.sp)
            Text(value, color = White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text(caption, color = Red, fontSize = 10.sp)
        }
    }
}

@Composable
private fun Devices(modifier: Modifier) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val usbManager = context.getSystemService(Context.USB_SERVICE) as UsbManager
    val usbDevices = usbManager.deviceList.values.toList()
    Column(modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Header("Устройства", "Локальная диагностика и совместимость")
        Device(Build.MANUFACTURER + " " + Build.MODEL, "Это устройство", "Показатели доступны в реальном времени", Green)
        Device("USB-периферия", if (usbDevices.isEmpty()) "Не обнаружена" else "Обнаружено: " + usbDevices.size, if (usbDevices.isEmpty()) "Подключённые USB-устройства не найдены" else usbDevices.joinToString { it.productName ?: ("USB " + it.vendorId + ":" + it.productId) }.take(140), if (usbDevices.isEmpty()) Muted else Green)
        Device("Внешний майнер", "Не настроен", "Нужна точная модель и открытая документация", Muted)
        Text("Приложение не запускает удалённые вычисления и не управляет неизвестным оборудованием. Подключение появится только для проверенного протокола конкретной модели.", color = Muted, fontSize = 12.sp)
    }
}

@Composable
private fun Device(name: String, state: String, detail: String, status: Color) {
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Devices, null, tint = Red, modifier = Modifier.size(30.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(name, color = White, fontWeight = FontWeight.Bold)
                Text(detail, color = Muted, fontSize = 11.sp)
            }
            Column(horizontalAlignment = Alignment.End) {
                Box(Modifier.size(7.dp).background(status, CircleShape))
                Text(state, color = status, fontSize = 10.sp)
            }
        }
    }
}

@Composable
private fun Stats(modifier: Modifier) {
    val stats = rememberDeviceStats()
    Column(modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Header("Статистика", "Измеряемые показатели текущего устройства")
        Metric("CPU приложения", stats.appCpu.toString() + "%", "Доля одного ядра", Modifier.fillMaxWidth())
        Metric("Заряд батареи", if (stats.battery >= 0) stats.battery.toString() + "%" else "Недоступно", "Текущий уровень", Modifier.fillMaxWidth())
        Metric("Температура батареи", if (stats.batteryTemp.isNaN()) "Недоступно" else stats.batteryTemp.toString() + " °C", "Данные системного датчика", Modifier.fillMaxWidth())
        Text("Хешрейт, доход, баланс и выплаты не отображаются, поскольку приложение пока не выполняет майнинг и не подключено к пулу.", color = Muted, fontSize = 12.sp)
    }
}

@Composable
private fun SettingsPage(modifier: Modifier) {
    Column(modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Header("Настройки", "PocketMiner Pro 0.3.0")
        Setting("Режим", "Мониторинг устройства")
        Setting("Частота обновления", "2 секунды")
        Setting("USB", "Диагностика подключения пока не реализована")
        Setting("Кошелёк", "Не подключён; секретные ключи не запрашиваются")
        Text("Не вводи в приложение seed-фразы, приватные ключи, пароли бирж или данные банковских карт.", color = Red, fontSize = 12.sp)
    }
}

@Composable
private fun Setting(title: String, value: String) {
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(title, color = White, fontWeight = FontWeight.SemiBold)
            Text(value, color = Muted, fontSize = 12.sp)
        }
    }
}
