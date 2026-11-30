package com.clearpath

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.clearpath.onboarding.VoiceSetupStep
import com.clearpath.permissions.ClearPathPermission
import com.clearpath.ui.PermissionRationaleDialog
import com.clearpath.ui.ClearPathViewModel
import com.clearpath.navigation.NavigationUiState
import com.clearpath.permissions.PermissionSnapshot
import com.clearpath.settings.ClearPathSettings
import com.clearpath.ui.AssistScreen
import com.clearpath.ui.AssistUiState
import com.clearpath.ui.NavigationScreen
import com.clearpath.ui.theme.ClearPathTheme
import com.clearpath.voice.VoicePhase
import com.clearpath.voice.VoiceUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ClearPathUiRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun assistScreen_displaysPrimaryVoiceButtonAndHandlesTap() {
        var tapped = false
        composeRule.setContent {
            ClearPathTheme {
                AssistScreen(
                    voiceState = VoiceUiState(phase = VoicePhase.IDLE),
                    assistState = AssistUiState(),
                    settings = ClearPathSettings(),
                    permissions = PermissionSnapshot(),
                    isCameraReady = false,
                    onBindCamera = { _, _ -> },
                    onPrimaryVoiceTap = { tapped = true },
                    onEndSession = {},
                    onRepeatLast = {},
                    onDescribeScene = {},
                    onReadText = {},
                    onToggleSceneWatch = {},
                    onTogglePreviewVisible = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("primary_voice_button").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("latest_answer_text").assertIsDisplayed()
        assertTrue(tapped)
    }

    @Test
    fun navigationScreen_rendersAccessibleControls() {
        composeRule.setContent {
            ClearPathTheme {
                NavigationScreen(
                    navState = NavigationUiState(),
                    voiceState = VoiceUiState(),
                    onStartCompass = {},
                    onWhereAmI = {},
                    onDestinationChange = {},
                    onSearchAndRoute = {},
                    onSelectCandidate = {},
                    onOpenInMapsApp = {},
                    onCheckPathAhead = {},
                    onCheckRouteStatus = {},
                    onStopNavigation = {},
                    onPrimaryVoiceTap = {},
                    onEndSession = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("where_am_i_button").assertIsDisplayed()
        composeRule.onNodeWithTag("nearest_pharmacy_button").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_check_path_camera_button").assertIsDisplayed()
        composeRule.onNodeWithTag("open_phone_maps_button").assertIsDisplayed()
        composeRule.onNodeWithTag("compass_heading_text").assertIsDisplayed()
    }

    @Test
    fun onboardingScreen_rendersMusicEqualizerWithoutTapToSpeakAndBottomActions() {
        composeRule.setContent {
            ClearPathTheme {
                com.clearpath.ui.OnboardingScreen(
                    onboardingState = com.clearpath.onboarding.OnboardingUiState(
                        isPreferencesLoaded = true,
                        hasCompletedOnboarding = false
                    ),
                    voiceState = VoiceUiState(),
                    liveState = com.clearpath.voice.GeminiLiveState(isActive = true, isAiSpeaking = true),
                    decibelBands = List(com.clearpath.voice.DECIBEL_BAND_COUNT) { 0.5f },
                    audioLevel = 0.6f,
                    settings = ClearPathSettings(),
                    permissions = PermissionSnapshot(hasMicrophone = true),
                    onGrantAllPermissions = {},
                    onGrantSinglePermission = {},
                    onSwitchToManual = {},
                    onSwitchToVoice = {},
                    onSkip = {},
                    onManualStepChange = {},
                    onSelectAndSampleLiveVoice = {},
                    onSelectAndSampleVoice = {},
                    onSpeechRateChange = {},
                    onContinuousConvoChange = {},
                    onHapticsChange = {},
                    onWakePhraseModeChange = {},
                    onAutoListenOnOpenChange = {},
                    onFinishManualSetup = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("onboarding_decibel_visualizer").assertIsDisplayed()
        composeRule.onNodeWithTag("onboarding_manual_button").assertIsDisplayed()
        composeRule.onNodeWithTag("onboarding_skip_button").assertIsDisplayed()
        composeRule.onAllNodes(androidx.compose.ui.test.hasText("TAP TO SPEAK", ignoreCase = true))
            .let { nodes ->
                org.junit.Assert.assertEquals(0, nodes.fetchSemanticsNodes().size)
            }
    }

    @Test
    fun assistScreen_displaysLiveCameraShareControls() {
        var shareTapped = false
        var fullscreenTapped = false
        var interpreterTapped = false
        var sceneryTapped = false
        composeRule.setContent {
            ClearPathTheme {
                AssistScreen(
                    voiceState = VoiceUiState(),
                    assistState = AssistUiState(),
                    settings = ClearPathSettings(),
                    permissions = PermissionSnapshot(hasCamera = true, hasMicrophone = true),
                    isCameraReady = true,
                    onBindCamera = { _, _ -> },
                    onPrimaryVoiceTap = {},
                    onEndSession = {},
                    onRepeatLast = {},
                    onDescribeScene = {},
                    onReadText = {},
                    onToggleSceneWatch = {},
                    onTogglePreviewVisible = {},
                    isLiveCameraShareActive = true,
                    onToggleLiveCameraShare = { shareTapped = true },
                    onOpenFullScreenCamera = { fullscreenTapped = true },
                    onToggleInterpreterMode = { interpreterTapped = true },
                    onScenerySummary = { sceneryTapped = true }
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("live_camera_share_button").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("flip_camera_button").assertIsDisplayed()
        composeRule.onNodeWithTag("fullscreen_camera_button").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("listen_translate_button").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("scenery_summary_button").assertIsDisplayed().performClick()
        assertTrue(shareTapped)
        assertTrue(fullscreenTapped)
        assertTrue(interpreterTapped)
        assertTrue(sceneryTapped)
    }

    @Test
    fun permissionWaitingDialog_disablesRepeatConfirmAndAnnouncesStatus() {
        composeRule.setContent {
            ClearPathTheme {
                PermissionRationaleDialog(
                    permission = ClearPathPermission.CAMERA,
                    isWaiting = true,
                    onConfirm = {},
                    onDismiss = {}
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("confirm_permission_button").assertIsNotEnabled()
        composeRule.onNodeWithText("Waiting for Android permission result...").assertIsDisplayed()
    }

    @Test
    fun permissionDismiss_clearsWaitingAndDoesNotAdvanceOnboarding() {
        val viewModel = ClearPathViewModel(
            ApplicationProvider.getApplicationContext<Application>()
        )

        viewModel.requestAllOnboardingConsentPermissions()
        val permission = viewModel.assistState.value.pendingPermissionPrompt
        assertNotNull(permission)
        assertTrue(viewModel.beginPermissionRequest(permission!!))
        assertTrue(viewModel.assistState.value.isWaitingForPermissionResult)

        viewModel.dismissPermissionPrompt()

        assertFalse(viewModel.assistState.value.isWaitingForPermissionResult)
        assertNull(viewModel.assistState.value.pendingPermissionPrompt)
        assertFalse(viewModel.onboardingState.value.awaitingPermissionBatch)
        assertEquals(
            VoiceSetupStep.WELCOME_AND_CONSENT,
            viewModel.onboardingState.value.voiceStep
        )
    }

    @Test
    fun permissionConfirm_ignoresRepeatTapWhileWaiting() {
        val viewModel = ClearPathViewModel(
            ApplicationProvider.getApplicationContext<Application>()
        )

        viewModel.requestAllOnboardingConsentPermissions()
        val permission = viewModel.assistState.value.pendingPermissionPrompt!!

        assertTrue(viewModel.beginPermissionRequest(permission))
        assertFalse(viewModel.beginPermissionRequest(permission))
    }

    @Test
    fun permissionGrantedResultAdvancesToNextPermission() {
        val viewModel = ClearPathViewModel(
            ApplicationProvider.getApplicationContext<Application>()
        )

        viewModel.requestAllOnboardingConsentPermissions()
        val first = viewModel.assistState.value.pendingPermissionPrompt!!
        assertTrue(viewModel.beginPermissionRequest(first))

        viewModel.onPermissionResult(first, granted = true)

        assertFalse(viewModel.assistState.value.isWaitingForPermissionResult)
        assertTrue(viewModel.onboardingState.value.awaitingPermissionBatch)
        assertNotNull(viewModel.assistState.value.pendingPermissionPrompt)
        assertEquals(
            VoiceSetupStep.WELCOME_AND_CONSENT,
            viewModel.onboardingState.value.voiceStep
        )
    }

    @Test
    fun permissionDenialAdvancesToNextPermissionNotOnboardingStep() {
        val viewModel = ClearPathViewModel(
            ApplicationProvider.getApplicationContext<Application>()
        )

        viewModel.requestAllOnboardingConsentPermissions()
        val first = viewModel.assistState.value.pendingPermissionPrompt!!
        assertTrue(viewModel.beginPermissionRequest(first))

        viewModel.onPermissionResult(first, granted = false)

        assertFalse(viewModel.assistState.value.isWaitingForPermissionResult)
        assertTrue(viewModel.onboardingState.value.awaitingPermissionBatch)
        assertNotNull(viewModel.assistState.value.pendingPermissionPrompt)
        assertEquals(
            VoiceSetupStep.WELCOME_AND_CONSENT,
            viewModel.onboardingState.value.voiceStep
        )
    }

    @Test
    fun permissionDenialContinuesRemainingBatchAndDoesNotDeadEnd() {
        val viewModel = ClearPathViewModel(
            ApplicationProvider.getApplicationContext<Application>()
        )

        viewModel.requestAllOnboardingConsentPermissions()

        while (viewModel.onboardingState.value.awaitingPermissionBatch) {
            val permission = viewModel.assistState.value.pendingPermissionPrompt ?: break
            viewModel.beginPermissionRequest(permission)
            viewModel.onPermissionResult(permission, granted = false)
        }

        assertFalse(viewModel.onboardingState.value.awaitingPermissionBatch)
        assertNull(viewModel.assistState.value.pendingPermissionPrompt)
        assertEquals(
            VoiceSetupStep.CHOOSE_VOICE,
            viewModel.onboardingState.value.voiceStep
        )
    }
}
