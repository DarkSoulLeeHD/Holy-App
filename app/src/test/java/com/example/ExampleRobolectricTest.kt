package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.HolyFlavorsCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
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
    assertEquals("REMIX HOLY", appName)
  }

  @Test
  fun `verify 25 flavors loaded in catalog`() {
    assertEquals(25, HolyFlavorsCatalog.ALL_FLAVORS.size)
    assertNotNull(HolyFlavorsCatalog.getFlavorById("raspberry_raptor"))
  }
}
