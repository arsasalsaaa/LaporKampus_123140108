package com.laporkampus

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.laporkampus.db.DriverFactory // Mengimpor DriverFactory untuk menyambungkan SQLite Android

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            App(
                driverFactory = DriverFactory(applicationContext) // Mengirimkan instance DriverFactory dengan Context aplikasi Android
            )
        }
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App()
}