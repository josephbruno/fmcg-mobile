package com.bwi.fmcgmob.di

import androidx.compose.runtime.compositionLocalOf

val LocalAppGraph = compositionLocalOf<AppGraph> {
    error("AppGraph not provided")
}
