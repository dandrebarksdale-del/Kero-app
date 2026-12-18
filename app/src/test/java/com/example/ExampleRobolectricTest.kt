package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Kero", appName)
  }

  @Test
  fun `verify kero view model initial state`() {
    val viewModel = KeroViewModel()
    assertEquals(AppTab.PET, viewModel.petState.value.currentTab)
    assertEquals(KeroSkin.CLASSIC, viewModel.petState.value.skin)
    assertEquals(6, viewModel.snacksList.size)
    assertEquals(9, viewModel.phrasesList.size)
    assertEquals(7, viewModel.characterList.size)
  }
}
