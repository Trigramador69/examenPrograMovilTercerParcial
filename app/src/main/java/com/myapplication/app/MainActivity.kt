package com.myapplication.app

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DrawerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.myapplication.app.navigation.AppNavigation
import com.myapplication.app.navigation.NavigationDrawer
import com.myapplication.app.navigation.NavigationViewModel
import com.myapplication.app.ui.theme.MyApplicationTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlin.getValue

class MainActivity : ComponentActivity() {
    private val navigationViewModel: NavigationViewModel by viewModels()
    private var currentIntent: Intent? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        currentIntent = intent

        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                LaunchedEffect(Unit) {
                    Log.d("MainActivity", "onCreate - Procesando intent inicial")
                    navigationViewModel.handleDeepLink(currentIntent)
                }
                LaunchedEffect(Unit) {
                    snapshotFlow { currentIntent }
                        .distinctUntilChanged()
                        .collect { intent ->
                            Log.d("MainActivity", "Nuevo intent recibido: ${intent?.action}")
                            navigationViewModel.handleDeepLink(intent)
                        }
                }
                MainApp(navigationViewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        Log.d("MainActivity", "onNewIntent llamado")

        this.intent = intent
        currentIntent = intent

        navigationViewModel.handleDeepLink(intent)
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun NavigationDrawerHost(
        coroutineScope: CoroutineScope,
        drawerState: DrawerState,
        navigationViewModel: NavigationViewModel,
        navController : NavHostController
    ) {
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = { Text(stringResource(R.string.app_name)) },
                    modifier = Modifier.statusBarsPadding(),
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = androidx.compose.ui.graphics.Color.Transparent
                    ),
                    navigationIcon = {
                        IconButton(onClick = {
                            coroutineScope.launch {
                                drawerState.open()
                            }
                        }) {
                            Icon(
                                Icons.Default.Menu,
                                contentDescription = "Menu"
                            )
                        }
                    }
                )
            },
        ) {
            innnerPadding -> AppNavigation(
            navController = navController,
            navigationViewModel = navigationViewModel,
            modifier = Modifier.padding(innnerPadding))
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun MainApp( navigationViewModel: NavigationViewModel) {
        val navController: NavHostController = rememberNavController()
        val navBackStackEntry by
        navController.currentBackStackEntryAsState()
        val currentDestination = navBackStackEntry?.destination
        val navigationDrawerItems = listOf(
            NavigationDrawer.Profile,
            NavigationDrawer.Dollar,
            NavigationDrawer.Movie,
            NavigationDrawer.Github
        )
        val drawerState =
            rememberDrawerState(
                initialValue = androidx.compose.material3.DrawerValue.Closed
            )
        val coroutineScope = rememberCoroutineScope()

        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                ModalDrawerSheet(
                    modifier = Modifier.width(256.dp)
                ) {
                    Box(
                        modifier = Modifier.width(256.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            modifier = Modifier.width(120.dp),
                            painter = painterResource(id = R.drawable.ion_particle),
                            contentDescription = "Logo principal"
                        )
                    }
                    navigationDrawerItems.forEach { item ->
                        val isSelected = currentDestination?.route == item.route
                        NavigationDrawerItem(
                            icon = {
                                Icon(
                                    imageVector = if (isSelected) item.
                                    selectedIcon else item.unselectedIcon,
                                    contentDescription = item.label
                                )
                            },
                            label = { Text(item.label) },
                            selected = isSelected,
                            onClick = {
                                navController.navigate(item.route) {
                                    launchSingleTop = true
                                    restoreState = true
                                    popUpTo(
                                        navController.graph.startDestinationId) {
                                        saveState = true
                                    }
                                }
                                coroutineScope.launch {
                                    drawerState.close()
                                }
                            }
                        )
                    }
                }
            }
        ) {
            NavigationDrawerHost(coroutineScope, drawerState, navigationViewModel, navController)
        }
    }
}