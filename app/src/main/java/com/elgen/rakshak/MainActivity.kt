package com.elgen.rakshak

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.elgen.rakshak.ui.navigation.ElgenNavGraph
import com.elgen.rakshak.ui.theme.ElgenBackground
import com.elgen.rakshak.ui.theme.ElgenRakshakTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ElgenRakshakTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = ElgenBackground,
                ) {
                    val navController = rememberNavController()
                    ElgenNavGraph(navController = navController)
                }
            }
        }
    }
}
