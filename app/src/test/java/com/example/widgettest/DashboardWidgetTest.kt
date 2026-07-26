package com.example.widgettest

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import com.example.ui.screens.dashboard.DashboardScreen
import com.example.ui.theme.KasirCellulerTheme
import com.example.ui.viewmodel.AuthViewModel
import com.example.ui.viewmodel.KasirViewModel
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class DashboardWidgetTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun dashboard_rendersHeaderAndQuickMenu() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val authViewModel = AuthViewModel(app)
        val kasirViewModel = KasirViewModel(app)

        composeTestRule.setContent {
            KasirCellulerTheme {
                DashboardScreen(
                    authViewModel = authViewModel,
                    kasirViewModel = kasirViewModel,
                    onNavigate = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        // Verify key headers and shortcut labels exist on dashboard
        composeTestRule.onNodeWithText("Kasir Celluler").assertIsDisplayed()
        composeTestRule.onNodeWithText("Menu Utama").assertIsDisplayed()

        // Capture screenshot verification
        composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/dashboard_screen.png")
    }
}
