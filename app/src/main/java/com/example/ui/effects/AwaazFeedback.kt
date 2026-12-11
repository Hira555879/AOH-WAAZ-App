package com.example.ui.effects

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.SoundPool
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.LocalAwaazPalette
import kotlinx.coroutines.delay

/**
 * Plays a soft, non-overlapping UI click sound via SoundPool while respecting
 * device ringer/mute settings and the user's in-app sound toggle.
 */
class AwaazSoundManager(context: Context) {
  private val appContext = context.applicationContext
  private val audioManager = appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
  private var soundPool: SoundPool? = null
  private var clickSoundId: Int = 0
  private var isLoaded = false
  private var lastPlayMs = 0L

  @Volatile
  var isClickSoundEnabled: Boolean = true

  init {
    runCatching {
      val attrs = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
        .build()
      val pool = SoundPool.Builder()
        .setMaxStreams(1)
        .setAudioAttributes(attrs)
        .build()
      pool.setOnLoadCompleteListener { _, sampleId, status ->
        if (status == 0 && sampleId == clickSoundId) {
          isLoaded = true
        }
      }
      clickSoundId = pool.load(appContext, R.raw.ui_click, 1)
      soundPool = pool
    }
  }

  fun playClick() {
    if (!isClickSoundEnabled || !isLoaded) return
    val now = System.currentTimeMillis()
    if (now - lastPlayMs < 75L) return // Prevent rapid-tap overlap
    val am = audioManager
    if (am != null) {
      if (am.ringerMode != AudioManager.RINGER_MODE_NORMAL) return
      val mediaVol = am.getStreamVolume(AudioManager.STREAM_MUSIC)
      val systemVol = am.getStreamVolume(AudioManager.STREAM_SYSTEM)
      if (mediaVol <= 0 && systemVol <= 0) return
    }
    lastPlayMs = now
    runCatching {
      soundPool?.play(clickSoundId, 0.35f, 0.35f, 1, 0, 1.0f)
    }
  }

  fun release() {
    runCatching {
      soundPool?.release()
    }
    soundPool = null
    isLoaded = false
  }
}

val LocalAwaazSound = compositionLocalOf<AwaazSoundManager?> { null }

/**
 * Adds a subtle, smooth radial glow/light bloom behind interactive buttons and cards when tapped,
 * along with gentle tactile spring scaling.
 */
fun Modifier.awaazTapGlow(
  glowColor: Color? = null,
  triggerKey: Long = 0L,
  isPressed: Boolean = false,
  cornerRadius: Dp = 20.dp,
): Modifier = composed {
  val palette = LocalAwaazPalette.current
  val resolvedColor = glowColor ?: palette.glowColor
  val active = isPressed || triggerKey > 0L

  val glowAlpha by animateFloatAsState(
    targetValue = if (isPressed) 0.38f else if (triggerKey > 0L) 0.28f else 0f,
    animationSpec = tween(durationMillis = if (active) 110 else 260),
    label = "tap_glow_alpha",
  )
  val scale by animateFloatAsState(
    targetValue = if (isPressed) 0.975f else 1f,
    animationSpec = spring(
      dampingRatio = Spring.DampingRatioMediumBouncy,
      stiffness = Spring.StiffnessMedium,
    ),
    label = "tap_glow_scale",
  )

  this
    .scale(scale)
    .drawBehind {
      if (glowAlpha > 0.01f) {
        val radius = maxOf(size.width, size.height) * 0.72f
        val pad = 8.dp.toPx()
        drawRoundRect(
          brush = Brush.radialGradient(
            colors = listOf(
              resolvedColor.copy(alpha = glowAlpha),
              resolvedColor.copy(alpha = glowAlpha * 0.35f),
              Color.Transparent,
            ),
            center = center,
            radius = radius,
          ),
          topLeft = androidx.compose.ui.geometry.Offset(-pad, -pad),
          size = androidx.compose.ui.geometry.Size(size.width + pad * 2, size.height + pad * 2),
          cornerRadius = androidx.compose.ui.geometry.CornerRadius(cornerRadius.toPx() + pad),
        )
      }
    }
}

@Composable
fun AwaazGlowButton(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  shape: Shape = RoundedCornerShape(18.dp),
  colors: ButtonColors = ButtonDefaults.buttonColors(),
  contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
  glowColor: Color? = null,
  content: @Composable RowScope.() -> Unit,
) {
  val soundManager = LocalAwaazSound.current
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  var pulseTimestamp by remember { mutableLongStateOf(0L) }

  LaunchedEffect(pulseTimestamp) {
    if (pulseTimestamp > 0L) {
      delay(220L)
      pulseTimestamp = 0L
    }
  }

  Button(
    onClick = {
      soundManager?.playClick()
      pulseTimestamp = System.currentTimeMillis()
      onClick()
    },
    enabled = enabled,
    shape = shape,
    colors = colors,
    contentPadding = contentPadding,
    interactionSource = interactionSource,
    modifier = modifier.awaazTapGlow(
      glowColor = glowColor,
      triggerKey = pulseTimestamp,
      isPressed = isPressed,
    ),
    content = content,
  )
}

@Composable
fun AwaazGlowSurface(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  shape: Shape = RoundedCornerShape(18.dp),
  color: Color = LocalAwaazPalette.current.card,
  border: BorderStroke? = null,
  shadowElevation: Dp = 0.dp,
  glowColor: Color? = null,
  content: @Composable () -> Unit,
) {
  val soundManager = LocalAwaazSound.current
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  var pulseTimestamp by remember { mutableLongStateOf(0L) }

  LaunchedEffect(pulseTimestamp) {
    if (pulseTimestamp > 0L) {
      delay(220L)
      pulseTimestamp = 0L
    }
  }

  Surface(
    onClick = {
      soundManager?.playClick()
      pulseTimestamp = System.currentTimeMillis()
      onClick()
    },
    enabled = enabled,
    shape = shape,
    color = color,
    border = border,
    shadowElevation = shadowElevation,
    interactionSource = interactionSource,
    modifier = modifier.awaazTapGlow(
      glowColor = glowColor,
      triggerKey = pulseTimestamp,
      isPressed = isPressed,
    ),
    content = content,
  )
}
