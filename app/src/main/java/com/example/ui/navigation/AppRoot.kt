package com.example.ui.navigation

import android.app.Application
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.core.signOut
import com.example.data.AiRepository
import com.example.data.KumiRepository
import com.example.ui.components.NeuroAtmosphereBackground
import com.example.ui.screens.AiCopilotScreen
import com.example.ui.screens.CantorLabScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.ManifestScreen
import com.example.ui.theme.AlephSky
import com.example.ui.theme.DeepSlate
import com.example.ui.theme.SlateCard
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.viewmodel.AiViewModel
import com.example.viewmodel.KumiViewModel
import com.google.firebase.auth.FirebaseUser

enum class KumiTab(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    DASHBOARD("dashboard", R.string.nav_dashboard, Icons.Filled.Dashboard, Icons.Outlined.Dashboard),
    LAB("cantor_lab", R.string.nav_lab, Icons.Filled.Science, Icons.Outlined.Science),
    AI("ai_copilot", R.string.nav_ai, Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome),
    MANIFEST("manifest", R.string.nav_manifest, Icons.Filled.Description, Icons.Outlined.Description)
}

@Composable
fun AppRoot(currentUser: FirebaseUser) {
    val context = LocalContext.current
    val application = context.applicationContext as Application
    val uid = currentUser.uid
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val repository = remember(uid) { KumiRepository(application) }
    val aiRepository = remember(uid) { AiRepository() }

    val kumiViewModel: KumiViewModel = viewModel(
        key = "kumi_$uid",
        factory = viewModelFactory {
            initializer { KumiViewModel(application, repository) }
        }
    )
    val aiViewModel: AiViewModel = viewModel(
        key = "ai_$uid",
        factory = viewModelFactory {
            initializer { AiViewModel(aiRepository, repository) }
        }
    )

    var selectedTabName by rememberSaveable { mutableStateOf(KumiTab.DASHBOARD.name) }
    val selectedTab = remember(selectedTabName) {
        KumiTab.entries.firstOrNull { it.name == selectedTabName } ?: KumiTab.DASHBOARD
    }

    // Back navigation from secondary tabs returns to Dashboard
    BackHandler(enabled = selectedTab != KumiTab.DASHBOARD) {
        selectedTabName = KumiTab.DASHBOARD.name
    }

    val statusMessage by kumiViewModel.statusMessage.collectAsStateWithLifecycle()
    val aiUiState by aiViewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(statusMessage) {
        val msg = statusMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        kumiViewModel.clearStatusMessage()
    }

    NeuroAtmosphereBackground {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = {
                    SnackbarHost(snackbarHostState) { data ->
                        Snackbar(
                            snackbarData = data,
                            containerColor = SlateCard,
                            contentColor = TextPrimary
                        )
                    }
                },
                bottomBar = {
                    if (!useRail) {
                        NavigationBar(
                            containerColor = DeepSlate.copy(alpha = 0.94f),
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            KumiTab.entries.forEach { tab ->
                                val isSelected = tab == selectedTab
                                NavigationBarItem(
                                    selected = isSelected,
                                    onClick = { selectedTabName = tab.name },
                                    icon = {
                                        Icon(
                                            imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = stringResource(tab.labelRes)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = stringResource(tab.labelRes),
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = AlephSky,
                                        selectedTextColor = AlephSky,
                                        indicatorColor = AlephSky.copy(alpha = 0.16f),
                                        unselectedIconColor = TextMuted,
                                        unselectedTextColor = TextMuted
                                    ),
                                    modifier = Modifier.testTag("nav_${tab.route}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail) {
                        NavigationRail(
                            containerColor = DeepSlate.copy(alpha = 0.92f),
                            modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                        ) {
                            KumiTab.entries.forEach { tab ->
                                val isSelected = tab == selectedTab
                                NavigationRailItem(
                                    selected = isSelected,
                                    onClick = { selectedTabName = tab.name },
                                    icon = {
                                        Icon(
                                            imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = stringResource(tab.labelRes)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = stringResource(tab.labelRes),
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = AlephSky,
                                        selectedTextColor = AlephSky,
                                        indicatorColor = AlephSky.copy(alpha = 0.16f),
                                        unselectedIconColor = TextMuted,
                                        unselectedTextColor = TextMuted
                                    )
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        val contentModifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 720.dp)

                        when (selectedTab) {
                            KumiTab.DASHBOARD -> DashboardScreen(
                                viewModel = kumiViewModel,
                                userName = currentUser.displayName.orEmpty(),
                                onNavigateToLab = { selectedTabName = KumiTab.LAB.name },
                                onNavigateToAi = { selectedTabName = KumiTab.AI.name },
                                onEmitCommand = { prompt, logLabel ->
                                    kumiViewModel.recordReferenceCheck(logLabel, "CMD-CO")
                                    aiViewModel.sendMessage(prompt)
                                    selectedTabName = KumiTab.AI.name
                                },
                                isAiBusy = aiUiState.isLoading,
                                modifier = contentModifier
                            )
                            KumiTab.LAB -> CantorLabScreen(
                                viewModel = kumiViewModel,
                                modifier = contentModifier
                            )
                            KumiTab.AI -> AiCopilotScreen(
                                viewModel = aiViewModel,
                                modifier = contentModifier
                            )
                            KumiTab.MANIFEST -> ManifestScreen(
                                viewModel = kumiViewModel,
                                userEmail = currentUser.email.orEmpty(),
                                userName = currentUser.displayName.orEmpty(),
                                onSignOut = {
                                    signOut(credentialManager = credentialManager, scope = scope)
                                },
                                onAskAi = { prompt, logLabel ->
                                    kumiViewModel.recordReferenceCheck(logLabel, "LIC-AI")
                                    aiViewModel.sendMessage(prompt)
                                    selectedTabName = KumiTab.AI.name
                                },
                                modifier = contentModifier
                            )
                        }
                    }
                }
            }
        }
    }
}
