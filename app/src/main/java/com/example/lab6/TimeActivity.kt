package com.example.lab6

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.lab6.ui.theme.Lab6Theme

class TimeActivity : ComponentActivity() {
    private val TAG = "Lifecycle_TimeActivity"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "onCreate")

        val selectedZoneIds = intent.getStringArrayListExtra(AppConstants.EXTRA_SELECTED_ZONES)
            ?: emptyList()

        setContent {
            Lab6Theme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    ClocksScreen(zoneIds = selectedZoneIds)
                }
            }
        }
    }

    override fun onStart() { super.onStart(); Log.d(TAG, "onStart") }
    override fun onResume() { super.onResume(); Log.d(TAG, "onResume") }
    override fun onPause() { super.onPause(); Log.d(TAG, "onPause") }
    override fun onStop() { super.onStop(); Log.d(TAG, "onStop") }
    override fun onRestart() { super.onRestart(); Log.d(TAG, "onRestart") }
    override fun onDestroy() { super.onDestroy(); Log.d(TAG, "onDestroy") }
}