package io.hermes.dialup

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Hilt application root (spec B1: "@HiltAndroidApp, @AndroidEntryPoint").
 *
 * Required so @AndroidEntryPoint entry points (MainActivity) and @HiltViewModel
 * composables resolve against the SingletonComponent at runtime.
 */
@HiltAndroidApp
class DialupApplication : Application()
