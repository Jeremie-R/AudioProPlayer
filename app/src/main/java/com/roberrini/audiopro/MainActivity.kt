package com.roberrini.audiopro

import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.fragment.app.FragmentActivity
import com.roberrini.audiopro.ui.AudioProApp
import com.roberrini.audiopro.ui.AudioProTheme

// FragmentActivity because the cast device picker is a dialog fragment.
class MainActivity : FragmentActivity() {
    private val vm: SpeakerViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // The app is always dark, so the system bars need light icons even in the phone's light theme.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        setContent {
            AudioProTheme { AudioProApp(vm) }
        }
    }

    // Poll the speaker only while the app is on screen.
    override fun onStart() {
        super.onStart()
        vm.setForeground(true)
    }

    override fun onStop() {
        vm.setForeground(false)
        super.onStop()
    }
}
