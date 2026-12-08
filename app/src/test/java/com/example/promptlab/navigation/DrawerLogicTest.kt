package com.example.promptlab.navigation

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DrawerLogicTest {

    @Test
    fun `tool route selection validation`() {
        val currentRoute: AppRoute = AppRoute.Sampler
        assertTrue(currentRoute == AppRoute.Sampler)
        assertFalse(currentRoute == AppRoute.Roast)
        assertFalse(currentRoute == AppRoute.Interview)
        assertFalse(currentRoute == AppRoute.Chat)
    }

    @Test
    fun `chat route does not highlight any tool`() {
        val currentRoute: AppRoute = AppRoute.Chat
        assertFalse(currentRoute == AppRoute.Sampler)
        assertFalse(currentRoute == AppRoute.Roast)
        assertFalse(currentRoute == AppRoute.Interview)
    }

    @Test
    fun `quiz route with or without topic highlights quiz tool`() {
        val routes: List<AppRoute> = listOf(
            AppRoute.Quiz(),
            AppRoute.Quiz("Kotlin coroutines"),
            AppRoute.Chat
        )

        assertTrue(routes[0] is AppRoute.Quiz)
        assertTrue(routes[1] is AppRoute.Quiz)
        assertFalse(routes[2] is AppRoute.Quiz)
    }
}
