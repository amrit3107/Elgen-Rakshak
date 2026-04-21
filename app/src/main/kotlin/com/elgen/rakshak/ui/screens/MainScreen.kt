package com.elgen.rakshak.ui.screens

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.elgen.rakshak.navigation.BottomTab
import com.elgen.rakshak.ui.components.ElgenBottomBar

@Composable
fun MainScreen(onLogout: () -> Unit) {
    var currentTab by remember { mutableStateOf<BottomTab>(BottomTab.Home) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            ElgenBottomBar(
                currentTab = currentTab,
                onTabSelected = { currentTab = it }
            )
        }
    ) { paddingValues ->
        when (currentTab) {
            is BottomTab.Home -> HomeScreen(
                modifier = Modifier.padding(paddingValues)
            )
            is BottomTab.Scan -> ScanScreen(
                modifier = Modifier.padding(paddingValues)
            )
            is BottomTab.Profile -> ProfileScreen(
                modifier = Modifier.padding(paddingValues),
                onLogout = onLogout
            )
        }
    }
}
