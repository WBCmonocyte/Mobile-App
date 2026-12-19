package com.example.easysport.ui.navigation

import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.ComposeNavigator
import androidx.navigation.compose.composable
import androidx.navigation.createGraph
import androidx.navigation.navArgument
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.easysport.ui.home.HomeTab
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HomeTabNavigationTest {
    private fun withNavigation(test: NavHostController.() -> Unit) {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        instrumentation.runOnMainSync {
            val nav = NavHostController(instrumentation.targetContext)
            nav.navigatorProvider.addNavigator(ComposeNavigator())
            nav.graph = nav.createGraph(startDestination = Routes.HOME) {
                composable(Routes.HOME) {}
                composable(Routes.SEARCH) {}
                composable(Routes.NEWS) {}
                composable(Routes.ACCOUNT) {}
                composable(Routes.MAP_WITH_SPORT, listOf(navArgument("sport") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                })) {}
            }
            nav.test()
        }
    }

    @Test
    fun nearbyMapReturnsToHomeWithoutRestoringSearch() = withNavigation {
        repeat(2) {
            navigate(Routes.SEARCH)
            navigate(Routes.map())
            openHomeTab(HomeTab.HOME)
            assertEquals(Routes.HOME, currentDestination?.route)
            assertNull(previousBackStackEntry)
        }
    }

    @Test
    fun systemBackFromNearbyMapKeepsSearch() = withNavigation {
        navigate(Routes.SEARCH)
        navigate(Routes.map())
        popBackStack()
        assertEquals(Routes.SEARCH, currentDestination?.route)
    }

    @Test
    fun sportShortcutOverridesSavedMapAndTabsCanReturnHome() = withNavigation {
        openHomeTab(HomeTab.MAP, "Bóng đá")
        openHomeTab(HomeTab.HOME)
        openHomeTab(HomeTab.MAP, "Cầu lông")
        assertEquals("Cầu lông", currentBackStackEntry?.arguments?.getString("sport"))
        for (tab in listOf(HomeTab.MAP, HomeTab.NEWS, HomeTab.ACCOUNT)) {
            openHomeTab(tab)
            openHomeTab(HomeTab.HOME)
            assertEquals(Routes.HOME, currentDestination?.route)
            assertNull(previousBackStackEntry)
        }
    }
}
