package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.local.CakeKachingDatabase
import com.example.data.repository.LocalAdvisorService
import com.example.data.repository.LocalFinanceRepository
import com.example.ui.components.CakeKachingScaffold
import com.example.ui.components.CakeTab
import com.example.ui.screens.AkaunScreen
import com.example.ui.screens.ChatAiScreen
import com.example.ui.screens.ChatInputBar
import com.example.ui.screens.CukaiLhdnScreen
import com.example.ui.screens.LaporanScreen
import com.example.ui.screens.SimpananScreen
import com.example.ui.screens.SplashAuthScreen
import com.example.ui.screens.TetapanScreen
import com.example.ui.screens.WelcomeOnboardingScreen
import com.example.ui.theme.CakeKachingTheme
import com.example.ui.viewmodel.AiChatStatus
import com.example.ui.viewmodel.CakeKachingViewModel
import com.example.ui.viewmodel.DataUiState

private const val ROUTE_CHAT_AI = "chat_ai"
private const val ROUTE_LAPORAN = "laporan"
private const val ROUTE_CUKAI_LHDN = "cukai_lhdn"
private const val ROUTE_SIMPANAN = "simpanan"
private const val ROUTE_AKAUN = "akaun"
private const val ROUTE_TETAPAN = "tetapan"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            CakeKachingTheme {
                AppContent()
            }
        }
    }
}

@Composable
fun AppContent() {
    val viewModel: CakeKachingViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val db = CakeKachingDatabase.getInstance(app)
                CakeKachingViewModel(
                    localRepository = LocalFinanceRepository(db.cakeKachingDao()),
                    localAdvisor = LocalAdvisorService()
                )
            }
        }
    )

    var hasEnteredSession by rememberSaveable { mutableStateOf(false) }
    var hasCompletedWelcome by rememberSaveable { mutableStateOf(false) }
    var initialRouteAfterWelcome by rememberSaveable { mutableStateOf(ROUTE_CHAT_AI) }
    var prefillQuickExpense by rememberSaveable { mutableStateOf(false) }

    when {
        // Page 1: Log Masuk / Skip screen
        !hasEnteredSession -> {
            SplashAuthScreen(
                onLocalLogin = { displayName, email ->
                    viewModel.updateLocalIdentity(displayName, email)
                    hasEnteredSession = true
                },
                onSkipLogin = {
                    hasEnteredSession = true
                }
            )
        }
        // Page 2: Next screen right after Login or Skip -> Quick Shortcut Hub
        !hasCompletedWelcome -> {
            WelcomeOnboardingScreen(
                onContinueToMain = {
                    initialRouteAfterWelcome = ROUTE_CHAT_AI
                    prefillQuickExpense = false
                    hasCompletedWelcome = true
                },
                onQuickExpenseShortcut = {
                    initialRouteAfterWelcome = ROUTE_CHAT_AI
                    prefillQuickExpense = true
                    hasCompletedWelcome = true
                },
                onSavingsShortcut = {
                    initialRouteAfterWelcome = ROUTE_SIMPANAN
                    prefillQuickExpense = false
                    hasCompletedWelcome = true
                },
                onTaxShortcut = {
                    initialRouteAfterWelcome = ROUTE_CUKAI_LHDN
                    prefillQuickExpense = false
                    hasCompletedWelcome = true
                },
                onAccountShortcut = {
                    initialRouteAfterWelcome = ROUTE_AKAUN
                    prefillQuickExpense = false
                    hasCompletedWelcome = true
                },
                onBackToLogin = {
                    hasEnteredSession = false
                    hasCompletedWelcome = false
                }
            )
        }
        // Page 3: Main CakeKaching! screens backed by Room local SQLite storage
        else -> {
            CakeKachingNavShell(
                viewModel = viewModel,
                initialRoute = initialRouteAfterWelcome,
                onConsumeInitialRoute = { initialRouteAfterWelcome = ROUTE_CHAT_AI },
                prefillQuickExpense = prefillQuickExpense,
                onConsumePrefill = { prefillQuickExpense = false },
                onOpenWelcome = {
                    hasCompletedWelcome = false
                },
                onSwitchProfileClick = {
                    hasCompletedWelcome = false
                    hasEnteredSession = false
                }
            )
        }
    }
}

@Composable
private fun CakeKachingNavShell(
    viewModel: CakeKachingViewModel,
    initialRoute: String,
    onConsumeInitialRoute: () -> Unit,
    prefillQuickExpense: Boolean,
    onConsumePrefill: () -> Unit,
    onOpenWelcome: () -> Unit,
    onSwitchProfileClick: () -> Unit
) {
    val dashboardState by viewModel.dashboardState.collectAsStateWithLifecycle()
    val aiStatus by viewModel.aiStatus.collectAsStateWithLifecycle()
    val actionMessage by viewModel.actionMessage.collectAsStateWithLifecycle()
    val selectedMonth by viewModel.selectedMonth.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(actionMessage) {
        val msg = actionMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearActionMessage()
        }
    }

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val actualRoute = backStackEntry?.destination?.route
    val currentRoute = actualRoute ?: initialRoute

    val activeTab = when (currentRoute) {
        ROUTE_LAPORAN, ROUTE_CUKAI_LHDN -> CakeTab.LAPORAN
        ROUTE_SIMPANAN -> CakeTab.SIMPANAN
        ROUTE_AKAUN -> CakeTab.AKAUN
        ROUTE_TETAPAN -> CakeTab.TETAPAN
        else -> CakeTab.CHAT_AI
    }

    var chatInput by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(prefillQuickExpense) {
        if (prefillQuickExpense) {
            chatInput = "Belanja hari ini RM "
            onConsumePrefill()
        }
    }

    LaunchedEffect(initialRoute, actualRoute, dashboardState is DataUiState.Success) {
        if (dashboardState is DataUiState.Success &&
            actualRoute != null &&
            initialRoute != ROUTE_CHAT_AI
        ) {
            if (actualRoute != initialRoute) {
                navController.navigate(initialRoute) {
                    popUpTo(ROUTE_CHAT_AI) { saveState = true }
                    launchSingleTop = true
                }
            }
            onConsumeInitialRoute()
        }
    }

    CakeKachingScaffold(
        activeTab = activeTab,
        onSelectTab = { tab ->
            navController.navigate(tab.route) {
                popUpTo(ROUTE_CHAT_AI) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        },
        snackbarHostState = snackbarHostState,
        showBackToReport = currentRoute == ROUTE_CUKAI_LHDN,
        onBackClick = { navController.popBackStack() },
        onOpenSplashClick = onOpenWelcome,
        bottomOverlayBar = if (currentRoute == ROUTE_CHAT_AI && dashboardState is DataUiState.Success) {
            {
                ChatInputBar(
                    inputText = chatInput,
                    isSending = aiStatus is AiChatStatus.Thinking,
                    onInputTextChange = { chatInput = it },
                    onQuickRecordClick = { chatInput = "Makan tengah hari RM " },
                    onSendClick = {
                        val toSend = chatInput
                        chatInput = ""
                        viewModel.sendChatMessage(toSend)
                    }
                )
            }
        } else null
    ) { contentModifier ->
        when (val state = dashboardState) {
            is DataUiState.Loading -> {
                Box(
                    modifier = contentModifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = "Memuatkan data kewangan anda...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            is DataUiState.Error -> {
                Box(
                    modifier = contentModifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Gagal memuatkan data",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.error
                        )
                        Text(
                            text = state.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            is DataUiState.Success -> {
                val data = state.data
                NavHost(
                    navController = navController,
                    startDestination = ROUTE_CHAT_AI,
                    modifier = contentModifier
                ) {
                    composable(ROUTE_CHAT_AI) {
                        ChatAiScreen(
                            data = data,
                            aiStatus = aiStatus,
                            inputText = chatInput,
                            onInputTextChange = { chatInput = it },
                            onSendMessage = { msg ->
                                chatInput = ""
                                viewModel.sendChatMessage(msg)
                            },
                            onDismissError = { viewModel.dismissAiError() }
                        )
                    }
                    composable(ROUTE_LAPORAN) {
                        LaporanScreen(
                            data = data,
                            selectedMonth = selectedMonth,
                            onSelectMonth = { viewModel.selectMonth(it) },
                            onAskAiSavings = {
                                viewModel.askAiSavingsTipsFromReport()
                                navController.navigate(ROUTE_CHAT_AI) {
                                    popUpTo(ROUTE_CHAT_AI) { inclusive = true }
                                    launchSingleTop = true
                                }
                            },
                            onOpenCukaiLhdn = {
                                navController.navigate(ROUTE_CUKAI_LHDN)
                            }
                        )
                    }
                    composable(ROUTE_CUKAI_LHDN) {
                        CukaiLhdnScreen(
                            data = data,
                            onAddTaxReceipt = { relief, amount ->
                                viewModel.addTaxReliefReceipt(relief, amount)
                            },
                            onBackToLaporan = {
                                navController.popBackStack()
                            }
                        )
                    }
                    composable(ROUTE_SIMPANAN) {
                        SimpananScreen(
                            data = data,
                            onAddGoal = { title, subtitle, initial, target, icon ->
                                viewModel.addSavingsGoal(title, subtitle, initial, target, icon)
                            },
                            onTransferTipClick = {
                                viewModel.transferToEmergencyOrFirstGoal(150.0)
                            },
                            onDepositToGoal = { goal, amount ->
                                viewModel.depositToGoal(goal, amount)
                            }
                        )
                    }
                    composable(ROUTE_AKAUN) {
                        AkaunScreen(
                            data = data,
                            onSaveSettings = { gross, cimb, tng, shopee, tiktok ->
                                viewModel.saveAccountSettings(gross, cimb, tng, shopee, tiktok)
                            }
                        )
                    }
                    composable(ROUTE_TETAPAN) {
                        TetapanScreen(
                            data = data,
                            onOpenAkaun = {
                                navController.navigate(ROUTE_AKAUN) {
                                    popUpTo(ROUTE_CHAT_AI) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            onViewOnboarding = onOpenWelcome,
                            onSwitchProfileClick = onSwitchProfileClick
                        )
                    }
                }
            }
        }
    }
}
