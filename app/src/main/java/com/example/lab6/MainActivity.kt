package com.example.lab6

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.lab6.ui.theme.Lab6Theme

class MainActivity : ComponentActivity() {
    private val TAG = "Lifecycle_MainActivity"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "onCreate")
        setContent {
            Lab6Theme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    ZoneSelectionScreen(
                        onShowTimeClick = { selectedZoneIds ->
                            val intent = Intent(this, TimeActivity::class.java).apply {
                                putStringArrayListExtra(
                                    AppConstants.EXTRA_SELECTED_ZONES,
                                    ArrayList(selectedZoneIds)
                                )
                            }
                            startActivity(intent)
                        }
                    )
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