package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("FoXus", appName)
  }

  @Test
  fun `gemini rest sse json and error parsers`() {
    val sampleSseJson = """{"candidates":[{"content":{"parts":[{"text":"Stay strong "},{"text":"and focused!"}]}}]}"""
    assertEquals("Stay strong and focused!", com.example.ai.FocusAiCoachService.extractRestChunkText(sampleSseJson))

    val sampleErr = """{"error":{"code":403,"message":"Unauthenticated access disabled"}}"""
    assertEquals("Unauthenticated access disabled", com.example.ai.FocusAiCoachService.extractRestErrorMessage(sampleErr))

    val interactionJson = """{"outputs":[{"type":"text","text":"Haan bilkul yaar! Chalo focus karte hain."}]}"""
    assertEquals("Haan bilkul yaar! Chalo focus karte hain.", com.example.ai.FocusAiCoachService.extractInteractionOutputText(interactionJson))
  }

  @Test
  fun `stamp entry json serialization round trip`() {
    val older = com.example.data.local.StampEntry(
      id = 100L,
      title = "Physics Revision",
      notes = "Finished optics problems",
      tag = "Science",
      focusMinutes = 45,
      startTimeMs = 1000L,
      endTimeMs = 2000L,
      createdAtMs = 5000L,
      imagePath = "/tmp/a.jpg",
      hasBorder = true,
      filterId = com.example.data.local.StampFilterPreset.WARM.id,
      isProductive = true
    )
    val newer = older.copy(
      id = 200L,
      title = "Morning session",
      createdAtMs = 9000L,
      hasBorder = false,
      filterId = com.example.data.local.StampFilterPreset.MONO.id
    )
    val raw = com.example.data.local.StampEntry.serializeList(listOf(older, newer))
    val parsed = com.example.data.local.StampEntry.parseList(raw)
    assertEquals(2, parsed.size)
    assertEquals("Morning session", parsed[0].title)
    assertFalse(parsed[0].hasBorder)
    assertEquals("mono", parsed[0].filterId)
    assertEquals("Physics Revision", parsed[1].title)
    assertEquals(45, parsed[1].focusMinutes)
  }
}
