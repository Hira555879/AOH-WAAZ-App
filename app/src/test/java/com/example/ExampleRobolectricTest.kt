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
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `app name is AWAAZ and contains no beta references`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    val tagline = context.getString(R.string.tagline_safe_community)
    assertEquals("AWAAZ", appName)
    assertFalse(appName.contains("beta", ignoreCase = true))
    assertFalse(tagline.contains("beta", ignoreCase = true))
  }
}
