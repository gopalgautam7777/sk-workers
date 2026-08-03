package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Construction
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.QuickActionType
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.PaymentListScreen
import com.example.ui.screens.ReportScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.WorkListScreen
import com.example.ui.screens.WorkerDetailScreen
import com.example.ui.screens.WorkerListScreen
import com.example.ui.theme.SKWorkersTheme
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.PaymentViewModel
import com.example.ui.viewmodel.ReportViewModel
import com.example.ui.viewmodel.WorkViewModel
import com.example.ui.viewmodel.WorkerViewModel

sealed class Screen(val title: String) {
    object Splash : Screen("Splash")
    object Main : Screen("SK Workers")
    object WorkerDetail : Screen("मिस्त्री Profile")
    object Settings : Screen("एप सेटिङ")
}

enum class BottomTab(val title: String, val icon: ImageVector) {
    DASHBOARD("ड्यासबोर्ड", Icons.Default.Dashboard),
    WORKERS("मिस्त्री", Icons.Default.Engineering),
    WORK("काम", Icons.Default.Construction),
    PAYMENTS("भुक्तानी", Icons.Default.Payments),
    REPORTS("रिपोर्ट", Icons.Default.Assessment)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val mainViewModel: MainViewModel = viewModel()
            val workerViewModel: WorkerViewModel = viewModel()
            val workViewModel: WorkViewModel = viewModel()
            val paymentViewModel: PaymentViewModel = viewModel()
            val reportViewModel: ReportViewModel = viewModel()

            val appSettings by mainViewModel.settings.collectAsStateWithLifecycle()
            val isDarkMode = appSettings?.isDarkMode ?: false

            SKWorkersTheme(darkTheme = isDarkMode) {
                SKWorkersApp(
                    mainViewModel = mainViewModel,
                    workerViewModel = workerViewModel,
                    workViewModel = workViewModel,
                    paymentViewModel = paymentViewModel,
                    reportViewModel = reportViewModel
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SKWorkersApp(
    mainViewModel: MainViewModel,
    workerViewModel: WorkerViewModel,
    workViewModel: WorkViewModel,
    paymentViewModel: PaymentViewModel,
    reportViewModel: ReportViewModel
) {
    var currentScreen by remember { mutableStateOf<Screen>(Screen.Splash) }
    var selectedTab by remember { mutableStateOf(BottomTab.DASHBOARD) }
    var selectedWorkerIdForDetail by remember { mutableStateOf<Long?>(null) }

    var triggerAddWorkerModal by remember { mutableStateOf(false) }
    var triggerAddWorkModal by remember { mutableStateOf(false) }
    var triggerAddPaymentModal by remember { mutableStateOf(false) }

    if (currentScreen == Screen.Splash) {
        SplashScreen(onSplashFinished = { currentScreen = Screen.Main })
        return
    }

    Scaffold(
        topBar = {
            if (currentScreen == Screen.Main || currentScreen == Screen.Settings) {
                TopAppBar(
                    title = {
                        Text(
                            text = if (currentScreen == Screen.Settings) "एप सेटिङ" else "SK Workers",
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                    },
                    actions = {
                        if (currentScreen == Screen.Main) {
                            IconButton(onClick = { currentScreen = Screen.Settings }) {
                                Icon(
                                    imageVector = Icons.Default.Settings,
                                    contentDescription = "Settings",
                                    tint = Color.White
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        titleContentColor = Color.White
                    )
                )
            }
        },
        bottomBar = {
            if (currentScreen == Screen.Main) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.primary
                ) {
                    BottomTab.values().forEach { tab ->
                        NavigationBarItem(
                            selected = selectedTab == tab,
                            onClick = { selectedTab = tab },
                            icon = { Icon(tab.icon, contentDescription = tab.title) },
                            label = { Text(tab.title, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer
                            ),
                            modifier = Modifier.testTag("tab_${tab.name.lowercase()}")
                        )
                    }
                }
            }
        }
    ) { padding ->
        val modifier = Modifier
            .fillMaxSize()
            .padding(padding)

        Box(modifier = modifier) {
            when (currentScreen) {
                Screen.Settings -> {
                    SettingsScreen(viewModel = mainViewModel)
                }

                Screen.WorkerDetail -> {
                    val workerId = selectedWorkerIdForDetail ?: 0L
                    WorkerDetailScreen(
                        workerId = workerId,
                        viewModel = workerViewModel,
                        reportViewModel = reportViewModel,
                        onBack = { currentScreen = Screen.Main }
                    )
                }

                Screen.Main -> {
                    when (selectedTab) {
                        BottomTab.DASHBOARD -> DashboardScreen(
                            viewModel = mainViewModel,
                            onNavigateToWorkers = { selectedTab = BottomTab.WORKERS },
                            onNavigateToWork = { selectedTab = BottomTab.WORK },
                            onNavigateToPayments = { selectedTab = BottomTab.PAYMENTS },
                            onQuickActionSelected = { action ->
                                when (action) {
                                    QuickActionType.ADD_WORKER -> {
                                        triggerAddWorkerModal = true
                                        selectedTab = BottomTab.WORKERS
                                    }

                                    QuickActionType.MARK_ATTENDANCE -> {
                                        selectedTab = BottomTab.WORKERS
                                    }

                                    QuickActionType.GIVE_ADVANCE -> {
                                        selectedTab = BottomTab.WORKERS
                                    }

                                    QuickActionType.ADD_WORK_RECORD -> {
                                        triggerAddWorkModal = true
                                        selectedTab = BottomTab.WORK
                                    }

                                    QuickActionType.RECEIVE_PAYMENT -> {
                                        triggerAddPaymentModal = true
                                        selectedTab = BottomTab.PAYMENTS
                                    }
                                }
                            }
                        )

                        BottomTab.WORKERS -> WorkerListScreen(
                            viewModel = workerViewModel,
                            onSelectWorker = { worker ->
                                selectedWorkerIdForDetail = worker.id
                                currentScreen = Screen.WorkerDetail
                            },
                            showAddDialogInitially = triggerAddWorkerModal,
                            onAddDialogClosed = { triggerAddWorkerModal = false }
                        )

                        BottomTab.WORK -> WorkListScreen(
                            viewModel = workViewModel,
                            showAddDialogInitially = triggerAddWorkModal,
                            onAddDialogClosed = { triggerAddWorkModal = false }
                        )

                        BottomTab.PAYMENTS -> PaymentListScreen(
                            viewModel = paymentViewModel,
                            showAddDialogInitially = triggerAddPaymentModal,
                            onAddDialogClosed = { triggerAddPaymentModal = false }
                        )

                        BottomTab.REPORTS -> ReportScreen(
                            viewModel = reportViewModel
                        )
                    }
                }

                else -> {}
            }
        }
    }
}
