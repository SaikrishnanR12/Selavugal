package com.sai.selavugal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sai.selavugal.ui.screens.CashScreen
import com.sai.selavugal.ui.screens.HistoryScreen
import com.sai.selavugal.ui.screens.ItemsScreen
import com.sai.selavugal.ui.screens.LedgerScreen
import com.sai.selavugal.ui.screens.SavingsScreen
import com.sai.selavugal.ui.screens.TodayScreen
import com.sai.selavugal.ui.theme.PaperRaised
import com.sai.selavugal.ui.theme.SelavugalTheme
import com.sai.selavugal.ui.theme.Violet
import com.sai.selavugal.viewmodel.ExpenseViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val viewModel: ExpenseViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SelavugalTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AppRoot(viewModel)
                }
            }
        }
    }
}

private sealed class AppMode {
    data class Tab(val index: Int) : AppMode()
    object Savings : AppMode()
    object Cash : AppMode()
    object Items : AppMode()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppRoot(viewModel: ExpenseViewModel) {
    var mode by remember { mutableStateOf<AppMode>(AppMode.Tab(0)) }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val selectedItemColors = NavigationBarItemDefaults.colors(
        selectedIconColor = Color.White,
        selectedTextColor = Violet,
        indicatorColor = Violet,
        unselectedIconColor = Violet.copy(alpha = 0.45f),
        unselectedTextColor = Violet.copy(alpha = 0.45f)
    )

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Column(Modifier.padding(vertical = 20.dp)) {
                    Text(
                        "Selavugal",
                        style = androidx.compose.material3.MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )
                    Spacer(Modifier.height(16.dp))
                    // Cash is deliberately not shown as its own drawer item. Tapping "Savings"
                    // six times in quick succession (like enabling Developer Options) opens Cash
                    // instead -- no toast, no hint, just like the request asked for.
                    var savingsTapCount by remember { mutableStateOf(0) }
                    var pendingNavJob by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }
                    NavigationDrawerItem(
                        label = { Text("Savings") },
                        icon = { Icon(Icons.Default.Savings, contentDescription = null) },
                        selected = mode is AppMode.Savings,
                        onClick = {
                            savingsTapCount++
                            pendingNavJob?.cancel()
                            pendingNavJob = scope.launch {
                                kotlinx.coroutines.delay(900)
                                mode = if (savingsTapCount >= 6) AppMode.Cash else AppMode.Savings
                                savingsTapCount = 0
                                drawerState.close()
                            }
                        },
                        colors = NavigationDrawerItemDefaults.colors(selectedContainerColor = Violet.copy(alpha = 0.12f)),
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                    NavigationDrawerItem(
                        label = { Text("Items") },
                        icon = { Icon(Icons.Default.ListAlt, contentDescription = null) },
                        selected = mode is AppMode.Items,
                        onClick = {
                            mode = AppMode.Items
                            scope.launch { drawerState.close() }
                        },
                        colors = NavigationDrawerItemDefaults.colors(selectedContainerColor = Violet.copy(alpha = 0.12f)),
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Selavugal", fontWeight = FontWeight.Bold) },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Open menu")
                        }
                    }
                )
            },
            bottomBar = {
                NavigationBar(
                    modifier = Modifier.clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)),
                    containerColor = PaperRaised,
                    tonalElevation = 8.dp
                ) {
                    NavigationBarItem(
                        selected = mode == AppMode.Tab(0),
                        onClick = { mode = AppMode.Tab(0) },
                        icon = { Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null) },
                        label = { Text("Today") },
                        colors = selectedItemColors
                    )
                    NavigationBarItem(
                        selected = mode == AppMode.Tab(1),
                        onClick = { mode = AppMode.Tab(1) },
                        icon = { Icon(Icons.Default.CalendarMonth, contentDescription = null) },
                        label = { Text("History") },
                        colors = selectedItemColors
                    )
                    NavigationBarItem(
                        selected = mode == AppMode.Tab(2),
                        onClick = { mode = AppMode.Tab(2) },
                        icon = { Icon(Icons.AutoMirrored.Filled.TrendingUp, contentDescription = null) },
                        label = { Text("Ledger") },
                        colors = selectedItemColors
                    )
                }
            }
        ) { padding ->
            Box(modifier = Modifier.padding(padding)) {
                AnimatedContent(
                    targetState = mode,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "modeSwitch"
                ) { currentMode ->
                    when (currentMode) {
                        is AppMode.Tab -> when (currentMode.index) {
                            0 -> TodayScreen(viewModel)
                            1 -> HistoryScreen(viewModel)
                            else -> LedgerScreen(viewModel)
                        }
                        AppMode.Savings -> SavingsScreen(viewModel)
                        AppMode.Cash -> CashScreen(viewModel)
                        AppMode.Items -> ItemsScreen(viewModel)
                    }
                }
            }
        }
    }
}
