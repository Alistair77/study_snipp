package com.aininja.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.aininja.app.ui.navigation.AINinjaNavGraph
import com.aininja.app.ui.screens.splash.AnimatedSplashScreen
import com.aininja.app.ui.theme.AINinjaTheme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AINinjaTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    var showSplash by remember { mutableStateOf(true) }

                    AnimatedVisibility(
                        visible = showSplash,
                        enter = fadeIn(),
                        exit = fadeOut(animationSpec = androidx.compose.animation.core.tween(400))
                    ) {
                        AnimatedSplashScreen(
                            onSplashFinished = { showSplash = false }
                        )
                    }

                    AnimatedVisibility(
                        visible = !showSplash,
                        enter = fadeIn(animationSpec = androidx.compose.animation.core.tween(500))
                    ) {
                        val navController = rememberNavController()
                        AINinjaNavGraph(navController = navController)
                    }
                }
            }
        }
    }
}
