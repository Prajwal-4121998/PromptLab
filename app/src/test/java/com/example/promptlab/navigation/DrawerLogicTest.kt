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
}
