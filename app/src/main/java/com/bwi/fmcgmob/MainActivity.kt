package com.bwi.fmcgmob

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bwi.fmcgmob.di.LocalAppGraph
import com.bwi.fmcgmob.navigation.AppNavGraph
import com.bwi.fmcgmob.navigation.AppRoute
import com.bwi.fmcgmob.presentation.auth.SplashViewModel
import com.bwi.fmcgmob.ui.theme.FMCGMOBTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val graph = (application as FmcgApplication).appGraph
        enableEdgeToEdge()
        setContent {
            CompositionLocalProvider(LocalAppGraph provides graph) {
                FMCGMOBTheme {
                    val splashViewModel: SplashViewModel = viewModel { graph.splashViewModel() }
                    val loggedIn = splashViewModel.isLoggedIn
                    when (loggedIn) {
                        null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                        else -> AppNavGraph(
                            startDestination = if (loggedIn) AppRoute.Main.route else AppRoute.Login.route,
                        )
                    }
                }
            }
        }
    }
}
