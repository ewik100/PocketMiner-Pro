package com.ewik100.pocketminer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Bg = Color(0xFF090B0F)
private val Panel = Color(0xFF151920)
private val Red = Color(0xFFFF3B45)
private val Muted = Color(0xFF929BA8)
private val White = Color(0xFFF4F6F8)
private val Green = Color(0xFF54D69A)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { PocketMinerApp() }
    }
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
        Text(title, color = White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Text(subtitle, color = Muted, fontSize = 12.sp)
    }
}

@Composable
private fun Overview(modifier: Modifier) {
    var intensity by remember { mutableFloatStateOf(45f) }
    val animated by animateFloatAsState(intensity, tween(350), label = "intensity")
    Column(modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Header("Панель управления", "Локальный мониторинг • версия 0.1.0")
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(22.dp)) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("ТЕКУЩАЯ МОЩНОСТЬ", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.weight(1f))
                    Text("DEMO", color = Red, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
                Row(verticalAlignment = Alignment.Bottom) {
                    Text("1.42", color = White, fontSize = 38.sp, fontWeight = FontWeight.Bold)
                    Text(" kH/s", color = Muted, modifier = Modifier.padding(bottom = 7.dp))
                }
                Sparkline(Modifier.fillMaxWidth().height(64.dp))
                Text("Тестовое значение — реальный хешрейт не измеряется", color = Muted, fontSize = 10.sp)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Metric("Доход / час", "$0.004", Modifier.weight(1f))
            Metric("Температура", "38 °C", Modifier.weight(1f))
        }
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(20.dp)) {
            Column(Modifier.padding(16.dp)) {
                Text("Интенсивность • макет", color = White, fontWeight = FontWeight.SemiBold)
                Text(animated.toInt().toString() + "%", color = Red, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                Slider(value = intensity, onValueChange = { intensity = it }, valueRange = 0f..100f)
                Text("Регулятор меняет только демонстрацию интерфейса, не нагрузку процессора.", color = Muted, fontSize = 10.sp)
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
            Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(8.dp).background(Green, CircleShape))
                Spacer(Modifier.width(10.dp))
                Column {
                    Text("Оборудование не подключено", color = White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Text("Нужны модель майнера и документация его API.", color = Muted, fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
private fun Metric(title: String, value: String, modifier: Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, color = Muted, fontSize = 11.sp)
            Text(value, color = White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
            Text("Демо", color = Red, fontSize = 10.sp)
        }
    }
}

@Composable
private fun Sparkline(modifier: Modifier) {
    val values = listOf(.62f, .54f, .66f, .48f, .57f, .39f, .49f, .28f, .42f, .24f, .34f, .18f)
    Canvas(modifier) {
        val step = size.width / (values.size - 1)
        val points = values.mapIndexed { i, v -> Offset(i * step, size.height * v) }
        for (i in 0 until points.lastIndex) drawLine(Red, points[i], points[i + 1], strokeWidth = 4f)
        points.forEach { drawCircle(Red, 3.5f, it) }
    }
}

@Composable
private fun Devices(modifier: Modifier) {
    Column(modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Header("Устройства", "Подключение совместимого оборудования")
        Device("POCO X5 5G", "Это устройство", "Диагностика доступна частично", Green)
        Device("Внешний майнер", "Не подключён", "Ожидается модель и API", Muted)
        Text("Удалённое управление возможно только через официальный поддерживаемый интерфейс с авторизацией. Приложение не подключается к неизвестным устройствам.", color = Muted, fontSize = 12.sp)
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
    Column(modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Header("Статистика", "Тестовые показатели, не реальные начисления")
        Metric("Доход в секунду", "$0.0000011", Modifier.fillMaxWidth())
        Metric("Доход за сутки", "$0.096", Modifier.fillMaxWidth())
        Metric("Кошелёк", "Не подключён", Modifier.fillMaxWidth())
        Text("Реальная доходность зависит от алгоритма, сложности сети, комиссии, курса и фактических выплат. Прогноз не гарантирует заработок.", color = Muted, fontSize = 12.sp)
    }
}

@Composable
private fun SettingsPage(modifier: Modifier) {
    Column(modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Header("Настройки", "PocketMiner Pro 0.1.0")
        Setting("Тема", "Графитовая • красные акценты")
        Setting("Соединение", "Не настроено")
        Setting("Кошелёк", "Не запрашиваем приватные ключи и seed-фразы")
        Setting("Защита", "Подключение оборудования ещё не реализовано")
        Text("Не вводи секретную фразу, приватные ключи, биржевые пароли или данные банковских карт.", color = Red, fontSize = 12.sp)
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
