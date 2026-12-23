package com.smartdoctor.pro

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.smartdoctor.pro.ui.AppRoot
import com.smartdoctor.pro.ui.theme.SmartDoctorTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { SmartDoctorTheme { AppRoot() } }
    }
}
