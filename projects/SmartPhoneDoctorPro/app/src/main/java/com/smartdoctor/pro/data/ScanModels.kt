package com.smartdoctor.pro.data

data class ScanItem(
    val name: String,
    val uri: String,
    val sizeBytes: Long,
    val mimeType: String?,
    val isDirectory: Boolean
)

data class ScanResult(
    val scannedFiles: Int,
    val scannedDirectories: Int,
    val totalBytes: Long,
    val largeFiles: List<ScanItem>,
    val errors: List<String>,
    val completedAtEpochMs: Long = System.currentTimeMillis()
)
