package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.WavingHand
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.ui.model.GreetingLanguage
import com.example.ui.model.HelloWorldUiState
import com.example.ui.model.SupportedGreetings

@Composable
fun HelloWorldScreen(
  uiState: HelloWorldUiState,
  isDarkTheme: Boolean,
  onSelectLanguage: (GreetingLanguage) -> Unit,
  onSayHello: () -> Unit,
  onOpenPersonalize: () -> Unit,
  onDismissPersonalize: () -> Unit,
  onUpdateName: (String) -> Unit,
  onResetName: () -> Unit,
  onToggleTheme: () -> Unit,
) {
  val haptic = LocalHapticFeedback.current
  val waveRotation = remember { Animatable(0f) }
  val badgeScale = remember { Animatable(1f) }

  LaunchedEffect(uiState.wavePulseId) {
    if (uiState.wavePulseId > 0) {
      badgeScale.snapTo(1.18f)
      waveRotation.snapTo(0f)
      waveRotation.animateTo(
        targetValue = 22f,
        animationSpec = spring(
          dampingRatio = Spring.DampingRatioHighBouncy,
          stiffness = Spring.StiffnessMedium,
        ),
      )
      waveRotation.animateTo(
        targetValue = -16f,
        animationSpec = spring(
          dampingRatio = Spring.DampingRatioMediumBouncy,
          stiffness = Spring.StiffnessMedium,
        ),
      )
      waveRotation.animateTo(
        targetValue = 0f,
        animationSpec = spring(
          dampingRatio = Spring.DampingRatioMediumBouncy,
          stiffness = Spring.StiffnessMediumLow,
        ),
      )
      badgeScale.animateTo(
        targetValue = 1f,
        animationSpec = spring(
          dampingRatio = Spring.DampingRatioMediumBouncy,
          stiffness = Spring.StiffnessLow,
        ),
      )
    }
  }

  val backgroundBrush = Brush.verticalGradient(
    colors = listOf(
      MaterialTheme.colorScheme.background,
      MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (isDarkTheme) 0.45f else 0.55f),
      MaterialTheme.colorScheme.background,
    )
  )

  Scaffold(
    modifier = Modifier
      .fillMaxSize()
      .background(backgroundBrush),
    containerColor = Color.Transparent,
    contentWindowInsets = WindowInsets.safeDrawing,
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .widthIn(max = 560.dp)
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        TopAppHeader(
          isDarkTheme = isDarkTheme,
          onToggleTheme = onToggleTheme,
        )

        Spacer(modifier = Modifier.height(20.dp))

        GreetingHeroCard(
          uiState = uiState,
          waveRotation = waveRotation.value,
          badgeScale = badgeScale.value,
        )

        Spacer(modifier = Modifier.height(24.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Button(
            onClick = {
              haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
              onSayHello()
            },
            modifier = Modifier
              .weight(1.3f)
              .height(56.dp)
              .testTag("say_hello_button"),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.primary,
              contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
            elevation = ButtonDefaults.buttonElevation(
              defaultElevation = 2.dp,
              pressedElevation = 0.dp,
            ),
          ) {
            Icon(
              imageVector = Icons.Rounded.WavingHand,
              contentDescription = null,
              modifier = Modifier
                .size(20.dp)
                .graphicsLayer { rotationZ = waveRotation.value },
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = stringResource(R.string.action_say_hello),
              style = MaterialTheme.typography.labelLarge,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }

          OutlinedButton(
            onClick = onOpenPersonalize,
            modifier = Modifier
              .weight(1f)
              .height(56.dp)
              .testTag("personalize_button"),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            colors = ButtonDefaults.outlinedButtonColors(
              contentColor = MaterialTheme.colorScheme.onBackground,
            ),
          ) {
            Icon(
              imageVector = Icons.Rounded.Edit,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = stringResource(R.string.action_personalize),
              style = MaterialTheme.typography.labelLarge,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        Spacer(modifier = Modifier.height(16.dp))

        GreetingCounterPill(waveCount = uiState.waveCount)

        Spacer(modifier = Modifier.height(28.dp))

        Text(
          text = stringResource(R.string.language_section_title),
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onBackground,
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        )

        Spacer(modifier = Modifier.height(12.dp))

        LazyRow(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          contentPadding = PaddingValues(horizontal = 2.dp),
        ) {
          items(
            items = SupportedGreetings,
            key = { it.id },
          ) { language ->
            LanguageGreetingChip(
              language = language,
              selected = language.id == uiState.selectedLanguage.id,
              onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onSelectLanguage(language)
              },
            )
          }
        }

        Spacer(modifier = Modifier.height(24.dp))
      }
    }
  }

  if (uiState.showPersonalizeDialog) {
    PersonalizeNameDialog(
      currentName = uiState.customName,
      onDismiss = onDismissPersonalize,
      onSave = onUpdateName,
      onReset = onResetName,
    )
  }
}

@Composable
private fun TopAppHeader(
  isDarkTheme: Boolean,
  onToggleTheme: () -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier.size(36.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Rounded.Public,
            contentDescription = stringResource(R.string.cd_greeting_icon),
            tint = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.size(20.dp),
          )
        }
      }
      Column {
        Text(
          text = stringResource(R.string.app_name),
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
          text = stringResource(R.string.eyebrow_greeting),
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }

    IconButton(
      onClick = onToggleTheme,
      modifier = Modifier.testTag("theme_toggle_button"),
    ) {
      Icon(
        imageVector = if (isDarkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
        contentDescription = stringResource(R.string.cd_theme_toggle),
        tint = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.size(22.dp),
      )
    }
  }
}

@Composable
private fun GreetingHeroCard(
  uiState: HelloWorldUiState,
  waveRotation: Float,
  badgeScale: Float,
) {
  val language = uiState.selectedLanguage
  val greetingText = remember(language, uiState.customName) {
    language.formatGreeting(uiState.customName.ifBlank { null })
  }
  val hasCustomName = uiState.customName.isNotBlank()

  ElevatedCard(
    modifier = Modifier
      .fillMaxWidth()
      .testTag("greeting_hero_card"),
    shape = MaterialTheme.shapes.extraLarge,
    colors = CardDefaults.elevatedCardColors(
      containerColor = MaterialTheme.colorScheme.surface,
    ),
    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .aspectRatio(16f / 9f)
          .zIndex(1f),
      ) {
        Image(
          painter = painterResource(id = R.drawable.img_hello_dawn_1798039950410),
          contentDescription = stringResource(R.string.cd_dawn_banner),
          contentScale = ContentScale.Crop,
          modifier = Modifier
            .fillMaxSize()
            .clip(
              RoundedCornerShape(
                topStart = 32.dp,
                topEnd = 32.dp,
                bottomStart = 0.dp,
                bottomEnd = 0.dp,
              )
            ),
        )

        Surface(
          shape = CircleShape,
          color = MaterialTheme.colorScheme.surface,
          tonalElevation = 4.dp,
          shadowElevation = 6.dp,
          border = BorderStroke(2.dp, MaterialTheme.colorScheme.primaryContainer),
          modifier = Modifier
            .align(Alignment.BottomCenter)
            .offset(y = 26.dp)
            .size(56.dp)
            .graphicsLayer {
              scaleX = badgeScale
              scaleY = badgeScale
              rotationZ = waveRotation
            },
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Rounded.WavingHand,
              contentDescription = stringResource(R.string.cd_wave_icon),
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(28.dp),
            )
          }
        }
      }

      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(start = 24.dp, end = 24.dp, top = 40.dp, bottom = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Surface(
          shape = CircleShape,
          color = MaterialTheme.colorScheme.secondaryContainer,
        ) {
          Text(
            text = stringResource(
              R.string.greeting_badge_language,
              language.languageName,
              language.nativeLabel,
            ),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
          )
        }

        Spacer(modifier = Modifier.height(16.dp))

        AnimatedContent(
          targetState = greetingText to language.isRtl,
          transitionSpec = {
            (fadeIn(tween(220)) + slideInVertically { it / 4 }) togetherWith
              (fadeOut(tween(150)) + slideOutVertically { -it / 4 })
          },
          label = "greeting_text_transition",
        ) { (text, isRtl) ->
          CompositionLocalProvider(
            LocalLayoutDirection provides if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
          ) {
            Text(
              text = text,
              style = MaterialTheme.typography.displayLarge,
              color = MaterialTheme.colorScheme.onSurface,
              textAlign = TextAlign.Center,
              modifier = Modifier.testTag("greeting_headline_text"),
            )
          }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
          text = stringResource(R.string.pronunciation_label, language.pronunciation),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.primary,
          textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(14.dp))

        Text(
          text = if (hasCustomName) {
            stringResource(R.string.greeting_subtitle_named, uiState.customName)
          } else {
            stringResource(R.string.greeting_subtitle_default)
          },
          style = MaterialTheme.typography.bodyLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
        )
      }
    }
  }
}

@Composable
private fun GreetingCounterPill(waveCount: Int) {
  val label = when (waveCount) {
    0 -> stringResource(R.string.wave_counter_zero)
    1 -> stringResource(R.string.wave_counter_single)
    else -> stringResource(R.string.wave_counter_plural, waveCount)
  }

  Surface(
    shape = CircleShape,
    color = if (waveCount > 0) {
      MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
    } else {
      MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f)
    },
    modifier = Modifier.testTag("wave_counter_pill"),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Box(
        modifier = Modifier
          .size(8.dp)
          .clip(CircleShape)
          .background(
            if (waveCount > 0) MaterialTheme.colorScheme.tertiary
            else MaterialTheme.colorScheme.outline
          )
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        color = if (waveCount > 0) {
          MaterialTheme.colorScheme.onPrimaryContainer
        } else {
          MaterialTheme.colorScheme.onSurfaceVariant
        },
      )
    }
  }
}

@Composable
private fun LanguageGreetingChip(
  language: GreetingLanguage,
  selected: Boolean,
  onClick: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = if (selected) {
      MaterialTheme.colorScheme.primary
    } else {
      MaterialTheme.colorScheme.surface
    },
    border = if (selected) {
      null
    } else {
      BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    },
    tonalElevation = if (selected) 2.dp else 0.dp,
    modifier = Modifier
      .height(52.dp)
      .clip(RoundedCornerShape(16.dp))
      .clickable(onClick = onClick)
      .semantics { this.selected = selected }
      .testTag("language_chip_${language.id}"),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
      verticalArrangement = Arrangement.Center,
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = language.greetingWord,
        style = MaterialTheme.typography.labelLarge,
        color = if (selected) {
          MaterialTheme.colorScheme.onPrimary
        } else {
          MaterialTheme.colorScheme.onSurface
        },
        maxLines = 1,
      )
      Text(
        text = language.languageName,
        style = MaterialTheme.typography.labelMedium,
        color = if (selected) {
          MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
        } else {
          MaterialTheme.colorScheme.onSurfaceVariant
        },
        maxLines = 1,
      )
    }
  }
}

@Composable
private fun PersonalizeNameDialog(
  currentName: String,
  onDismiss: () -> Unit,
  onSave: (String) -> Unit,
  onReset: () -> Unit,
) {
  var draftName by rememberSaveable(currentName) { mutableStateOf(currentName) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text(
        text = stringResource(R.string.personalize_dialog_title),
        style = MaterialTheme.typography.headlineMedium,
      )
    },
    text = {
      OutlinedTextField(
        value = draftName,
        onValueChange = { if (it.length <= 32) draftName = it },
        singleLine = true,
        label = { Text(stringResource(R.string.personalize_input_label)) },
        placeholder = { Text(stringResource(R.string.personalize_input_placeholder)) },
        trailingIcon = {
          if (draftName.isNotEmpty()) {
            IconButton(
              onClick = { draftName = "" },
              modifier = Modifier.testTag("clear_name_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Clear,
                contentDescription = stringResource(R.string.cd_clear_name),
                modifier = Modifier.size(18.dp),
              )
            }
          }
        },
        keyboardOptions = KeyboardOptions(
          capitalization = KeyboardCapitalization.Words,
          imeAction = ImeAction.Done,
        ),
        keyboardActions = KeyboardActions(
          onDone = { onSave(draftName) },
        ),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("custom_name_input"),
        shape = RoundedCornerShape(16.dp),
      )
    },
    confirmButton = {
      Button(
        onClick = { onSave(draftName) },
        modifier = Modifier.testTag("save_name_button"),
      ) {
        Text(stringResource(R.string.personalize_save))
      }
    },
    dismissButton = {
      Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        if (currentName.isNotBlank()) {
          TextButton(
            onClick = onReset,
            modifier = Modifier.testTag("reset_name_button"),
          ) {
            Text(stringResource(R.string.personalize_reset))
          }
        }
        TextButton(
          onClick = onDismiss,
          modifier = Modifier.testTag("cancel_name_button"),
        ) {
          Text(stringResource(R.string.personalize_cancel))
        }
      }
    },
  )
}
