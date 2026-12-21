package com.speedbump.app

import android.content.Intent
import android.content.pm.PackageManager
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.speedbump.core.data.apps.SafetyListProvider
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/** The home screen is where "Not now" lands, so it must never be something Speedbump can delay. */
@RunWith(AndroidJUnit4::class)
class SafetyListInstrumentedTest {

    @Test
    fun homeScreenCanNeverBeArmed() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val home = context.packageManager
            .resolveActivity(
                Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME),
                PackageManager.MATCH_DEFAULT_ONLY,
            )!!
            .activityInfo.packageName

        assertTrue("$home is not protected", home in SafetyListProvider(context).systemCriticalPackages())
    }
}
