package com.praisetechzw.netindicator.navigation.components

import android.database.ContentObserver
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext

/**
 * Shared navigation animation timings strictly kept within 150–400 ms.
 */
object NavMotionTokens {
    const val IconTransitionMs = 180
    const val FocusVisibilityMs = 200
    const val PillCompactMs = 220
    const val TitleSettleMs = 240
    const val PredictiveBackMs = 250
    const val StatusDotMs = 300
}

/**
 * Observes Android's system "Remove animations" / animator duration scale setting live.
 */
@Composable
fun rememberReducedMotion(): Boolean {
    val context = LocalContext.current

    fun readScaleZero(): Boolean = try {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f
        ) == 0f
    } catch (_: Exception) {
        false
    }

    var isReduced by remember(context) { mutableStateOf(readScaleZero()) }

    DisposableEffect(context) {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                isReduced = readScaleZero()
            }
        }
        val uri = Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE)
        try {
            context.contentResolver.registerContentObserver(uri, false, observer)
        } catch (_: Exception) {
            // Safe fallback on restricted test environments
        }
        onDispose {
            try {
                context.contentResolver.unregisterContentObserver(observer)
            } catch (_: Exception) {
                // Ignore
            }
        }
    }

    return isReduced
}

/**
 * Subtle tactile feedback helper respecting system touch-feedback preferences.
 */
object TabHaptics {
    fun tabTick(view: View) {
        val constant = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            HapticFeedbackConstants.SEGMENT_FREQUENT_TICK
        } else {
            HapticFeedbackConstants.CLOCK_TICK
        }
        view.performHapticFeedback(constant)
    }

    fun shortcutOpen(view: View) {
        view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
    }
}
