package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.AiCatalogScreen
import com.example.ui.AppTab
import com.example.ui.ChatScreen
import com.example.ui.MainViewModel
import com.example.ui.SavedConversationsScreen
import com.example.ui.UserProfileScreen
import com.example.ui.components.SettingsDialog
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainAppContent(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun MainAppContent(viewModel: MainViewModel) {
    val selectedPersona by viewModel.selectedPersona.collectAsStateWithLifecycle()
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    var showSettingsDialog by remember { mutableStateOf(false) }

    if (selectedPersona != null) {
        BackHandler {
            viewModel.selectPersona(null)
        }

        ChatScreen(
            persona = selectedPersona!!,
            viewModel = viewModel,
            onBack = { viewModel.selectPersona(null) },
            onOpenSettings = { showSettingsDialog = true }
        )

        if (showSettingsDialog) {
            SettingsDialog(
                persona = selectedPersona!!,
                viewModel = viewModel,
                onDismiss = { showSettingsDialog = false }
            )
        }
    } else {
        Scaffold(
            bottomBar = {
                NavigationBar(
                    containerColor = Color.White,
                    tonalElevation = 6.dp
                ) {
                    NavigationBarItem(
                        selected = currentTab == AppTab.CATALOG,
                        onClick = { viewModel.selectTab(AppTab.CATALOG) },
                        icon = { Icon(Icons.Default.GridView, contentDescription = "Modelos") },
                        label = { Text("Modelos IA", fontWeight = FontWeight.Bold, fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = Color(0xFFEADDFF)
                        ),
                        modifier = Modifier.testTag("tab_catalog")
                    )

                    NavigationBarItem(
                        selected = currentTab == AppTab.SAVED_CONVERSATIONS,
                        onClick = { viewModel.selectTab(AppTab.SAVED_CONVERSATIONS) },
                        icon = { Icon(Icons.Default.Bookmark, contentDescription = "Salvos") },
                        label = { Text("Salvos", fontWeight = FontWeight.Bold, fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = Color(0xFFEADDFF)
                        ),
                        modifier = Modifier.testTag("tab_saved")
                    )

                    NavigationBarItem(
                        selected = currentTab == AppTab.PROFILE,
                        onClick = { viewModel.selectTab(AppTab.PROFILE) },
                        icon = { Icon(Icons.Default.AccountCircle, contentDescription = "Conta") },
                        label = { Text("Minha Conta", fontWeight = FontWeight.Bold, fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = Color(0xFFEADDFF)
                        ),
                        modifier = Modifier.testTag("tab_profile")
                    )
                }
            }
        ) { paddingValues ->
            Box(modifier = Modifier.padding(paddingValues)) {
                when (currentTab) {
                    AppTab.CATALOG -> {
                        AiCatalogScreen(
                            viewModel = viewModel,
                            onSelectPersona = { persona -> viewModel.selectPersona(persona) }
                        )
                    }

                    AppTab.SAVED_CONVERSATIONS -> {
                        SavedConversationsScreen(
                            viewModel = viewModel,
                            onSelectPersona = { persona -> viewModel.selectPersona(persona) }
                        )
                    }

                    AppTab.PROFILE -> {
                        UserProfileScreen(viewModel = viewModel)
                    }
                }
            }
        }
    }
}
