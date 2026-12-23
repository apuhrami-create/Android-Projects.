package com.smartdoctor.pro.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.smartdoctor.pro.data.ScanResult
import com.smartdoctor.pro.system.FileCleaner
import com.smartdoctor.pro.system.HealthInputs
import com.smartdoctor.pro.system.HealthScore
import com.smartdoctor.pro.system.HealthScorer
import com.smartdoctor.pro.system.NetworkCheckResult
import com.smartdoctor.pro.system.NetworkDiagnostics
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import android.os.StatFs
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class DoctorUiState(
    val isScanning: Boolean = false,
    val scanResult: ScanResult? = null,
    val networkResult: NetworkCheckResult? = null,
    val healthScore: HealthScore? = null,
    val message: String? = null
)

class DoctorViewModel(application: Application) : AndroidViewModel(application) {
    private val _state = MutableStateFlow(DoctorUiState())
    val state: StateFlow<DoctorUiState> = _state.asStateFlow()

    fun scan(uri: Uri) {
        if (_state.value.isScanning) return
        viewModelScope.launch {
            _state.value = _state.value.copy(isScanning = true, message = null)
            try {
                val result = FileCleaner(getApplication()).scan(uri)
                val score = calculateScore(result.errors.size)
                _state.value = _state.value.copy(isScanning = false, scanResult = result, healthScore = score)
            } catch (e: Exception) {
                _state.value = _state.value.copy(isScanning = false, message = "Ошибка сканирования: ${e.message ?: "неизвестная ошибка"}")
            }
        }
    }

    fun checkNetwork() {
        viewModelScope.launch {
            try {
                val result = NetworkDiagnostics().check()
                _state.value = _state.value.copy(networkResult = result, healthScore = calculateScore(_state.value.scanResult?.errors?.size ?: 0, result.httpsReachable))
            } catch (e: Exception) {
                _state.value = _state.value.copy(message = "Ошибка сетевой проверки: ${e.message}")
            }
        }
    }

    private suspend fun calculateScore(errors: Int, network: Boolean = _state.value.networkResult?.httpsReachable ?: true): HealthScore {
        val percent = withContext(Dispatchers.IO) {
            val stat = StatFs(getApplication<Application>().filesDir.absolutePath)
            ((stat.availableBytes.toDouble() / stat.totalBytes.coerceAtLeast(1L)) * 100).toInt().coerceIn(0, 100)
        }
        return HealthScorer.calculate(HealthInputs(percent, network, errors))
    }
}
