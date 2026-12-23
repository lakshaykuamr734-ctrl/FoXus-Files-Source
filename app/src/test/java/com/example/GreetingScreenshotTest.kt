package com.example

import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.FocusScheduleEntity
import com.example.presentation.focus.ProceduralTreeGrowthCanvas
import com.example.presentation.planner.FocusSchedulesView
import com.example.ui.theme.MyApplicationTheme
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
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [34])
class GreetingScreenshotTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun tree_growth_screenshot() {
    composeTestRule.setContent {
      MyApplicationTheme {
        ProceduralTreeGrowthCanvas(
          progress = 0.75f,
          isPaused = false,
          isNight = false,
          modifier = Modifier.size(300.dp, 300.dp)
        )
      }
    }

    composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/greeting.png")
  }

  @Test
  fun schedule_screen_screenshot() {
    val sampleSchedule = FocusScheduleEntity(
      id = 1L,
      title = "Morning Study",
      subjectTag = "Deep Study",
      startHour = 6,
      startMinute = 0,
      durationMinutes = 120,
      daysOfWeek = "Mon,Tue,Wed,Thu,Fri",
      mode = "PLACEMENT",
      isEnabled = true
    )
    composeTestRule.setContent {
      MyApplicationTheme {
        FocusSchedulesView(
          schedules = listOf(sampleSchedule),
          canExactAlarm = true,
          hasNotifPermission = true,
          onOpenProgress = {},
          onToggleEnabled = {},
          onScheduleCardClicked = {},
          onAddSuggestedSchedule = {},
          onCreateSchedule = {},
          onFixNotifications = {},
          onFixExactAlarms = {}
        )
      }
    }

    composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/focus_schedules_screen.png")
  }

  @Test
  fun profile_overview_screenshot() {
    composeTestRule.setContent {
      MyApplicationTheme(darkTheme = true) {
        com.example.presentation.profile.ProfileOverviewCard(
          authUser = com.example.auth.AuthUser(
            uid = "u_demo",
            displayName = "Lakshay Kumar",
            email = "lakshaykumar734@gmail.com",
            photoUrl = null,
            isAnonymous = false,
            providerId = "google.com",
            isEmailVerified = true
          ),
          customDisplayName = "Lakshay Kumar",
          studyGoalNote = "Deep Work Daily 4h",
          avatarTreeId = com.example.domain.profile.CartoonAvatarCatalog.encode("cool_shades", "sunny_yellow"),
          cloudSyncStatus = com.example.data.sync.CloudSyncStatus.Synced(System.currentTimeMillis()),
          isProUnlocked = true,
          progress = com.example.domain.model.ForestProgress(forestLevel = 6, currentStreakDays = 4, bestStreakDays = 10),
          analytics = com.example.domain.analytics.ProductivityAnalyticsSummary(),
          plannerStats = com.example.domain.planner.PlannerStatsSummary(),
          rewardsSummary = com.example.domain.profile.ProfileRewardsEngine.buildRewardsSummary(
            progress = com.example.domain.model.ForestProgress(forestLevel = 6, currentStreakDays = 4, bestStreakDays = 10),
            ownedTreeIds = setOf(com.example.domain.tree.TreeCatalog.DEFAULT_TREE_ID),
            activeTreeId = com.example.domain.tree.TreeCatalog.DEFAULT_TREE_ID,
            speciesGrowthMap = com.example.domain.tree.TreeCatalog.ALL_TREES.associate {
              it.id to com.example.domain.tree.SpeciesGrowthProgress(treeId = it.id)
            },
            achievements = emptyList(),
            analytics = com.example.domain.analytics.ProductivityAnalyticsSummary(),
            plannerStats = com.example.domain.planner.PlannerStatsSummary()
          ),
          achievements = emptyList(),
          onEditProfileClicked = {}
        )
      }
    }

    composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/profile_overview_card.png")
  }

  @Test
  fun focus_active_screen_screenshot() {
    composeTestRule.setContent {
      MyApplicationTheme(darkTheme = true) {
        com.example.presentation.focus.FocusActiveView(
          remainingSeconds = 22 * 60L + 15L,
          elapsedSeconds = 2 * 60L + 45L,
          progress = 0.45f,
          sessionState = com.example.domain.model.SessionState.ACTIVE,
          focusMode = com.example.domain.model.FocusMode.STANDARD,
          movementEventsCount = 0,
          reducedMotion = true,
          selectedWallpaperId = "aurora",
          selectedMusicTrackId = "lofi_beats",
          onPauseClicked = {},
          onResumeClicked = {},
          onEndSessionClicked = {}
        )
      }
    }

    composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/focus_active_view.png")
  }

  @Test
  fun blocking_shield_screenshot() {
    composeTestRule.setContent {
      MyApplicationTheme(darkTheme = true) {
        com.example.blocking.BlockingShieldScreen(
          blockedPackage = "com.instagram.android",
          appName = "Instagram",
          isYouTube = false,
          reason = com.example.domain.blocking.BlockReason.APP_BLOCKED_FOCUS,
          onStayInFocus = {}
        )
      }
    }

    composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/blocking_shield.png")
  }
}
