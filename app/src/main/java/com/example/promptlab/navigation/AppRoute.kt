package com.example.promptlab.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/**
 * Every screen in the app.
 * Serializable, so the back stack survives rotation and process death.
 */
@Serializable
sealed interface AppRoute : NavKey {

    @Serializable
    data object Chat : AppRoute

    @Serializable
    data object Sampler : AppRoute

    @Serializable
    data object Roast : AppRoute

    @Serializable
    data object Interview : AppRoute

    @Serializable
    data class Quiz(val topic: String? = null) : AppRoute
}

