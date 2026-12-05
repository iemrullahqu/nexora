package dev.nexora.tuner.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.nexora.tuner.utils.ShellUtils

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            NexoraTheme {
                MainScreen()
            }
        }
    }
}

@Composable
fun NexoraTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Color(0xFFE50914),
            secondary = Color(0xFFB80710),
            background = Color(0xFF121212),
            surface = Color(0xFF1E1E1E),
            onPrimary = Color.White,
            onSurface = Color.White
        ),
        content = content
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {
    var vowifiEnabled by remember { mutableStateOf(false) }
    var volumeStep by remember { mutableStateOf(5f) }
    var btReceiverEnabled by remember { mutableStateOf(false) }
    var adbEnabled by remember { mutableStateOf(false) }
    var rootStatus by remember { mutableStateOf("Kontrol ediliyor...") }

    LaunchedEffect(Unit) {
        rootStatus = if (ShellUtils.isRootAvailable()) "Root Erişimi Mevcut (Rooted)" else "Root Yok (Shizuku / LSPosed Modu)"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Nexora - RedMagic Tuner", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Sistem Durumu", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(rootStatus, fontSize = 14.sp, color = Color.LightGray)
                        Text("LSPosed API 102+ Modül Aktif", fontSize = 14.sp, color = Color.LightGray)
                    }
                }
            }

            item {
                FeatureCard(
                    title = "VoWiFi UI Düzeltici",
                    description = "Çin ROM'ları için Wi-Fi Calling menüsünü ve durum çubuğu ikonunu aktif eder.",
                    checked = vowifiEnabled,
                    onCheckedChange = { vowifiEnabled = it }
                )
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Ses Adımı Kontrolü (Step: ${volumeStep.toInt()})", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Slider(
                            value = volumeStep,
                            onValueChange = { volumeStep = it },
                            valueRange = 1f..10f,
                            steps = 8
                        )
                    }
                }
            }

            item {
                FeatureCard(
                    title = "Bluetooth Alıcı Modu",
                    description = "Telefonu harici bir Bluetooth hoparlör/ses alıcısı olarak çalıştırır.",
                    checked = btReceiverEnabled,
                    onCheckedChange = { btReceiverEnabled = it }
                )
            }

            item {
                FeatureCard(
                    title = "ADB Kontrol Merkezi",
                    description = "Geliştirici USB hata ayıklama ve kablosuz ADB daemon koruması.",
                    checked = adbEnabled,
                    onCheckedChange = { adbEnabled = it }
                )
            }

            item {
                Button(
                    onClick = {
                        ShellUtils.runSuCommand("am force-stop com.android.settings")
                        ShellUtils.runSuCommand("kill -9 \$(pidof com.android.systemui)")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Sistem Arayüzünü ve Ayarları Yeniden Başlat (Restart SystemUI)", color = Color.White)
                }
            }
        }
    }
}

@Composable
fun FeatureCard(title: String, description: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(description, fontSize = 12.sp, color = Color.Gray)
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(checkedThumbColor = MaterialTheme.colorScheme.primary)
            )
        }
    }
}
