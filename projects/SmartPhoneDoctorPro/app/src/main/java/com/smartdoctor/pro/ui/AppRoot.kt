package com.smartdoctor.pro.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.OutlinedButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.smartdoctor.pro.viewmodel.DoctorViewModel
import java.util.Locale

@Composable
fun AppRoot(vm: DoctorViewModel = viewModel()) {
    val state by vm.state.collectAsState()
    val context = androidx.compose.ui.platform.LocalContext.current
    val folderPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri: Uri? ->
        uri?.let {
            try {
                val flags = android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                try { context.contentResolver.takePersistableUriPermission(it, flags) }
                catch (_: SecurityException) { }
                vm.scan(it)
            } catch (_: Exception) { }
        }
    }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("SMARTPHONE", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
            Text("DOCTOR PRO", style = MaterialTheme.typography.headlineLarge)
            Text("Диагностика и контроль состояния устройства", color = MaterialTheme.colorScheme.onSurface.copy(alpha = .72f))

            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Состояние устройства", style = MaterialTheme.typography.titleLarge)
                    val health = state.healthScore
                    Text(health?.score?.toString() ?: "—", style = MaterialTheme.typography.displayMedium, color = MaterialTheme.colorScheme.primary)
                    Text(health?.status ?: "Запустите проверки, чтобы получить оценку")
                    health?.recommendations?.forEach { Text("• $it") }
                }
            }

            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Хранилище", style = MaterialTheme.typography.titleLarge)
                    Text("Выберите папку для безопасного анализа. Приложение только читает данные и ничего не удаляет.")
                    Button(onClick = { folderPicker.launch(null) }, enabled = !state.isScanning, modifier = Modifier.fillMaxWidth()) {
                        Text("Выбрать папку и сканировать")
                    }
                    if (state.isScanning) CircularProgressIndicator()
                    state.scanResult?.let { result ->
                        HorizontalDivider()
                        Text("Файлов: ${result.scannedFiles} · Папок: ${result.scannedDirectories}")
                        Text("Объём: ${formatBytes(result.totalBytes)}")
                        Text("Крупных файлов (от 100 МБ): ${result.largeFiles.size}")
                        result.largeFiles.take(5).forEach { Text("• ${it.name} — ${formatBytes(it.sizeBytes)}") }
                        if (result.errors.isNotEmpty()) Text("Предупреждений: ${result.errors.size}")
                    }
                }
            }

            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Сеть", style = MaterialTheme.typography.titleLarge)
                    OutlinedButton(onClick = vm::checkNetwork, modifier = Modifier.fillMaxWidth()) { Text("Проверить интернет и DNS") }
                    state.networkResult?.let {
                        Text(it.message)
                        Text("DNS: ${if (it.dnsResolved) "доступен" else "ошибка"}")
                        Text("HTTPS: ${if (it.httpsReachable) "доступен" else "ошибка"}")
                        it.latencyMs?.let { ms -> Text("Время ответа: ${ms} мс") }
                    }
                }
            }

            state.message?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Text("Важно: приложение не может автоматически диагностировать все аппаратные неисправности Android. Результаты относятся только к выполненным проверкам.", style = MaterialTheme.typography.bodySmall)
        }
    }
}

private fun formatBytes(bytes: Long): String {
    if (bytes < 1024) return "$bytes Б"
    val units = listOf("КБ", "МБ", "ГБ", "ТБ")
    var value = bytes.toDouble()
    var index = -1
    do { value /= 1024.0; index++ } while (value >= 1024 && index < units.lastIndex)
    return String.format(Locale.getDefault(), "%.1f %s", value, units[index])
}
