package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.auth.GoogleAuthClient
import com.example.data.UserAccountEntity
import com.example.ui.GooglePendingProfile
import com.example.ui.effects.AwaazGlowButton
import com.example.ui.effects.AwaazGlowSurface
import com.example.ui.theme.LocalAwaazPalette

@Composable
fun LoginRegisterScreen(
  savedAccounts: List<UserAccountEntity>,
  googlePendingProfile: GooglePendingProfile?,
  isGoogleBusy: Boolean,
  authErrorMessage: String?,
  isDarkTheme: Boolean,
  onToggleAppearance: () -> Unit,
  onContinueWithEmail: (name: String, email: String, ageInput: String, isAdmin: Boolean) -> Unit,
  onClickContinueWithGoogle: () -> Unit,
  onConfirmGoogleProfile: (name: String, email: String, ageInput: String) -> Unit,
  onCancelGoogleConfirmation: () -> Unit,
  onSwitchAccount: (String) -> Unit,
  onClearError: () -> Unit,
) {
  val palette = LocalAwaazPalette.current
  val scrollState = rememberScrollState()

  var nameInput by remember { mutableStateOf("") }
  var emailInput by remember { mutableStateOf("") }
  var ageInput by remember { mutableStateOf("") }
  var signInAsAdmin by remember { mutableStateOf(false) }

  var confirmedGoogleName by remember(googlePendingProfile) {
    mutableStateOf(googlePendingProfile?.suggestedName.orEmpty())
  }

  LaunchedEffect(googlePendingProfile) {
    if (googlePendingProfile != null) {
      nameInput = googlePendingProfile.suggestedName
      emailInput = googlePendingProfile.email
      confirmedGoogleName = googlePendingProfile.suggestedName
    }
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(palette.background),
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .statusBarsPadding()
        .navigationBarsPadding()
        .verticalScroll(scrollState)
        .padding(horizontal = 20.dp, vertical = 16.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
      ) {
        AwaazGlowSurface(
          onClick = onToggleAppearance,
          shape = CircleShape,
          color = palette.card,
          border = BorderStroke(1.dp, palette.border),
          modifier = Modifier.size(48.dp),
        ) {
          Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            Icon(
              imageVector = if (isDarkTheme) Icons.Filled.LightMode else Icons.Filled.DarkMode,
              contentDescription = "Switch appearance mode",
              tint = palette.primary,
            )
          }
        }
      }

      Column(
        modifier = Modifier.widthIn(max = 560.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Spacer(modifier = Modifier.height(4.dp))
        Surface(
          shape = RoundedCornerShape(24.dp),
          color = palette.primary,
          shadowElevation = 4.dp,
          modifier = Modifier.size(84.dp),
        ) {
          Image(
            painter = painterResource(id = R.drawable.img_awaaz_icon),
            contentDescription = "AWAAZ Speaker Logo",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
          )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = stringResource(id = R.string.app_name),
            style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Black),
            color = if (palette.isDark) palette.textPrimary else palette.primaryDark,
          )
          Icon(
            imageVector = Icons.Rounded.Verified,
            contentDescription = "Verified campus support network",
            tint = palette.verifiedBlue,
            modifier = Modifier.size(20.dp),
          )
        }
        Text(
          text = stringResource(id = R.string.tagline_safe_community),
          style = MaterialTheme.typography.bodyMedium,
          color = palette.textSecondary,
        )

        Spacer(modifier = Modifier.height(20.dp))

        if (savedAccounts.isNotEmpty() && googlePendingProfile == null) {
          Surface(
            shape = RoundedCornerShape(20.dp),
            color = palette.card,
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(14.dp)) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.SwapHoriz,
                  contentDescription = null,
                  tint = palette.primary,
                  modifier = Modifier.size(18.dp),
                )
                Text(
                  text = "Continue with a saved account",
                  style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                  color = palette.textPrimary,
                )
              }
              Spacer(modifier = Modifier.height(10.dp))
              LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(savedAccounts, key = { it.uid }) { account ->
                  AwaazGlowSurface(
                    onClick = { onSwitchAccount(account.uid) },
                    shape = RoundedCornerShape(14.dp),
                    color = palette.pill,
                    border = BorderStroke(1.dp, palette.chipOutline),
                  ) {
                    Row(
                      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                      Icon(
                        imageVector = Icons.Filled.AccountCircle,
                        contentDescription = null,
                        tint = palette.primary,
                        modifier = Modifier.size(20.dp),
                      )
                      Column {
                        Text(
                          text = if (account.isAdmin) "${account.displayName} (Admin)" else account.displayName,
                          style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                          color = palette.textPrimary,
                        )
                        Text(
                          text = account.email,
                          style = MaterialTheme.typography.labelSmall,
                          color = palette.textSecondary,
                        )
                      }
                    }
                  }
                }
              }
            }
          }
          Spacer(modifier = Modifier.height(16.dp))
        }

        Surface(
          shape = RoundedCornerShape(24.dp),
          color = palette.card,
          border = BorderStroke(1.dp, palette.border),
          shadowElevation = 2.dp,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            if (googlePendingProfile != null) {
              Text(
                text = "Confirm Your Google Profile",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = palette.textPrimary,
              )
              Text(
                text = "Confirm or edit your display name for your personalized greeting and profile.",
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary,
              )
              OutlinedTextField(
                value = googlePendingProfile.email,
                onValueChange = {},
                readOnly = true,
                label = { Text("Google Email Address") },
                leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                  focusedBorderColor = palette.primary,
                  unfocusedBorderColor = palette.border,
                ),
              )
              OutlinedTextField(
                value = confirmedGoogleName,
                onValueChange = {
                  confirmedGoogleName = it
                  onClearError()
                },
                label = { Text("Confirm Display Name") },
                leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("google_confirm_name_input"),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                  focusedBorderColor = palette.primary,
                  unfocusedBorderColor = palette.border,
                ),
              )
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                AwaazGlowSurface(
                  onClick = onCancelGoogleConfirmation,
                  shape = RoundedCornerShape(16.dp),
                  color = palette.pill,
                  border = BorderStroke(1.dp, palette.border),
                  modifier = Modifier
                    .weight(1f)
                    .height(52.dp),
                ) {
                  Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    Text("Back", style = MaterialTheme.typography.labelLarge, color = palette.textPrimary)
                  }
                }
                AwaazGlowButton(
                  onClick = {
                    onConfirmGoogleProfile(confirmedGoogleName, googlePendingProfile.email, ageInput)
                  },
                  colors = ButtonDefaults.buttonColors(containerColor = palette.primary),
                  modifier = Modifier
                    .weight(1.5f)
                    .height(52.dp)
                    .testTag("google_confirm_button"),
                ) {
                  Text("Save & Enter AWAAZ", color = Color.White, fontWeight = FontWeight.SemiBold)
                }
              }
            } else {
              Text(
                text = "Sign In or Create Account",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = palette.textPrimary,
              )
              Text(
                text = "Enter your name and email address, or sign in directly with Google.",
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary,
              )

              OutlinedTextField(
                value = nameInput,
                onValueChange = {
                  nameInput = it
                  onClearError()
                },
                label = { Text("Enter Your Name") },
                placeholder = { Text("e.g., Ayesha Khan") },
                leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("login_name_input"),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                  focusedBorderColor = palette.primary,
                  unfocusedBorderColor = palette.border,
                ),
              )

              OutlinedTextField(
                value = emailInput,
                onValueChange = {
                  emailInput = it
                  onClearError()
                },
                label = { Text("Enter Your Email Address") },
                placeholder = { Text("student@university.edu") },
                leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("login_email_input"),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                  focusedBorderColor = palette.primary,
                  unfocusedBorderColor = palette.border,
                ),
              )

              OutlinedTextField(
                value = ageInput,
                onValueChange = {
                  if (it.length <= 2 && it.all(Char::isDigit)) ageInput = it
                },
                label = { Text("Age (Optional)") },
                placeholder = { Text("20") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("login_age_input"),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                  focusedBorderColor = palette.primary,
                  unfocusedBorderColor = palette.border,
                ),
              )

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "Admin Console Access",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = palette.textPrimary,
                  )
                  Text(
                    text = "Enable to acknowledge urgent requests, post impact stories & moderate",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textSecondary,
                  )
                }
                Switch(
                  checked = signInAsAdmin,
                  onCheckedChange = { signInAsAdmin = it },
                )
              }

              AnimatedVisibility(visible = !authErrorMessage.isNullOrBlank()) {
                Surface(
                  shape = RoundedCornerShape(14.dp),
                  color = palette.liveRed.copy(alpha = 0.12f),
                  border = BorderStroke(1.dp, palette.liveRed.copy(alpha = 0.45f)),
                  modifier = Modifier
                    .fillMaxWidth()
                    .testTag("login_error_banner"),
                ) {
                  Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Filled.ErrorOutline,
                      contentDescription = null,
                      tint = palette.liveRed,
                    )
                    Text(
                      text = authErrorMessage.orEmpty(),
                      style = MaterialTheme.typography.bodySmall,
                      color = palette.liveRed,
                    )
                  }
                }
              }

              AwaazGlowButton(
                onClick = {
                  onContinueWithEmail(nameInput, emailInput, ageInput, signInAsAdmin)
                },
                colors = ButtonDefaults.buttonColors(containerColor = palette.primary),
                modifier = Modifier
                  .fillMaxWidth()
                  .height(52.dp)
                  .testTag("login_continue_button"),
              ) {
                Text(
                  text = "Continue",
                  style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                  color = Color.White,
                )
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                HorizontalDivider(modifier = Modifier.weight(1f), color = palette.border)
                Text(
                  text = "OR",
                  style = MaterialTheme.typography.labelSmall,
                  color = palette.textSecondary,
                )
                HorizontalDivider(modifier = Modifier.weight(1f), color = palette.border)
              }

              AwaazGlowSurface(
                onClick = onClickContinueWithGoogle,
                enabled = !isGoogleBusy,
                shape = RoundedCornerShape(16.dp),
                color = palette.cardElevated,
                border = BorderStroke(1.2.dp, palette.chipOutline),
                modifier = Modifier
                  .fillMaxWidth()
                  .height(52.dp)
                  .testTag("login_google_button"),
              ) {
                Row(
                  modifier = Modifier.fillMaxSize(),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.Center,
                ) {
                  if (isGoogleBusy) {
                    CircularProgressIndicator(
                      modifier = Modifier.size(20.dp),
                      strokeWidth = 2.dp,
                      color = palette.primary,
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                      text = "Opening Google Account Picker…",
                      style = MaterialTheme.typography.labelLarge,
                      color = palette.textPrimary,
                    )
                  } else {
                    Box(
                      modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(palette.softTint),
                      contentAlignment = Alignment.Center,
                    ) {
                      Text(
                        text = "G",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = palette.primary,
                      )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                      text = "Continue with Google",
                      style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                      color = palette.textPrimary,
                    )
                  }
                }
              }

              if (!GoogleAuthClient.isGoogleConfigured()) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = null,
                    tint = palette.textSecondary,
                    modifier = Modifier.size(14.dp),
                  )
                  Text(
                    text = "Google Sign-In activates once GOOGLE_WEB_CLIENT_ID is added in AI Studio Secrets.",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textSecondary,
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}
