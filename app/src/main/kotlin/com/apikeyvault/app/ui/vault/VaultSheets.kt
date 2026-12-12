package com.apikeyvault.app.ui.vault

import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.foundation.layout.offset
import kotlin.math.roundToInt
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PhonelinkLock
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Screenshot
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import com.apikeyvault.app.model.ThemeMode
import com.apikeyvault.app.ui.theme.LiquidGlassCard
import com.apikeyvault.app.ui.theme.LiquidGlassWell
import com.apikeyvault.app.ui.theme.LocalVaultDarkTheme
import com.apikeyvault.app.ui.theme.accentGradientColors
import com.apikeyvault.app.ui.theme.liquidGlassSurface
import com.apikeyvault.app.crypto.maskApiKey
import com.apikeyvault.app.model.ApiKeyEntry
import com.apikeyvault.app.model.KeyEnvironment
import com.apikeyvault.app.model.VaultSettings
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.util.Date
import java.util.UUID

@Composable
private fun glassSheetContainerColor(): Color =
  if (LocalVaultDarkTheme.current) Color(0xFF140B24).copy(alpha = 0.90f)
  else Color(0xFFFFF8F3).copy(alpha = 0.90f)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddEditKeySheet(
  existingEntry: ApiKeyEntry?,
  onDismiss: () -> Unit,
  onSave: (ApiKeyEntry) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val context = LocalContext.current
  var serviceName by rememberSaveable { mutableStateOf(existingEntry?.serviceName ?: "") }
  var label by rememberSaveable { mutableStateOf(existingEntry?.label ?: "") }
  var environment by rememberSaveable { mutableStateOf(existingEntry?.environment ?: KeyEnvironment.PRODUCTION) }
  var category by rememberSaveable { mutableStateOf(existingEntry?.category ?: ApiKeyEntry.DEFAULT_CATEGORIES.first()) }
  var apiKey by rememberSaveable { mutableStateOf(existingEntry?.apiKey ?: "") }
  var endpoint by rememberSaveable { mutableStateOf(existingEntry?.endpointOrBaseUrl ?: "") }
  var notes by rememberSaveable { mutableStateOf(existingEntry?.notes ?: "") }
  var isPinned by rememberSaveable { mutableStateOf(existingEntry?.isPinned ?: false) }
  var showKey by rememberSaveable { mutableStateOf(existingEntry == null) }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
    containerColor = glassSheetContainerColor(),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .navigationBarsPadding()
        .padding(horizontal = 20.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        PlatformIconBadge(
          serviceName = serviceName,
          apiKey = apiKey,
          endpointUrl = endpoint,
          size = 48.dp,
          cornerRadius = 15.dp,
        )
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = if (existingEntry == null) "Add API Key" else "Edit API Key",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
          )
          val detectedDomain = PlatformIconResolver.resolveDomain(serviceName, apiKey, endpoint)
          if (detectedDomain != null) {
            Text(
              text = "Icon detected: $detectedDomain",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.primary,
            )
          }
        }
      }

      if (existingEntry == null) {
        Row(
          modifier = Modifier.horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          ApiKeyEntry.QUICK_SERVICES.forEach { preset ->
            SuggestionChip(
              onClick = { serviceName = preset },
              label = { Text(preset) },
            )
          }
        }
      }

      OutlinedTextField(
        value = serviceName,
        onValueChange = { serviceName = it },
        label = { Text("Service / Provider *") },
        placeholder = { Text("e.g. OpenAI, Stripe, GitHub") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
      )

      OutlinedTextField(
        value = label,
        onValueChange = { label = it },
        label = { Text("Key Label (optional)") },
        placeholder = { Text("e.g. Prod Backend, Billing Service") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
      )

      Text("Environment", style = MaterialTheme.typography.labelLarge)
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        KeyEnvironment.entries.forEach { env ->
          FilterChip(
            selected = environment == env,
            onClick = { environment = env },
            label = { Text(env.displayName) },
          )
        }
      }

      Text("Category", style = MaterialTheme.typography.labelLarge)
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        ApiKeyEntry.DEFAULT_CATEGORIES.forEach { cat ->
          FilterChip(
            selected = category == cat,
            onClick = { category = cat },
            label = { Text(cat) },
          )
        }
      }

      OutlinedTextField(
        value = apiKey,
        onValueChange = { apiKey = it },
        label = { Text("API Key / Secret *") },
        placeholder = { Text("Paste or enter key") },
        visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
        trailingIcon = {
          Row {
            IconButton(
              onClick = {
                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                val clipText = clipboard.primaryClip
                  ?.takeIf { it.itemCount > 0 }
                  ?.getItemAt(0)
                  ?.coerceToText(context)
                  ?.toString()
                  ?.trim()
                if (!clipText.isNullOrEmpty()) {
                  apiKey = clipText
                }
              },
            ) {
              Icon(Icons.Outlined.ContentPaste, contentDescription = "Paste from clipboard")
            }
            IconButton(onClick = { showKey = !showKey }) {
              Icon(
                imageVector = if (showKey) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                contentDescription = if (showKey) "Hide key" else "Show key",
              )
            }
          }
        },
        modifier = Modifier.fillMaxWidth(),
      )

      OutlinedTextField(
        value = endpoint,
        onValueChange = { endpoint = it },
        label = { Text("Base URL / Endpoint (optional)") },
        placeholder = { Text("https://api.example.com/v1") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
      )

      OutlinedTextField(
        value = notes,
        onValueChange = { notes = it },
        label = { Text("Notes / Scopes (optional)") },
        minLines = 2,
        maxLines = 4,
        modifier = Modifier.fillMaxWidth(),
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text("Pin to top of vault", style = MaterialTheme.typography.bodyLarge)
        Switch(checked = isPinned, onCheckedChange = { isPinned = it })
      }

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = 4.dp, bottom = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        OutlinedButton(
          onClick = onDismiss,
          modifier = Modifier.weight(1f),
        ) {
          Text("Cancel")
        }
        Button(
          onClick = {
            val trimmedService = serviceName.trim()
            val trimmedKey = apiKey.trim()
            if (trimmedService.isNotEmpty() && trimmedKey.isNotEmpty()) {
              onSave(
                ApiKeyEntry(
                  id = existingEntry?.id ?: UUID.randomUUID().toString(),
                  serviceName = trimmedService,
                  label = label.trim(),
                  environment = environment,
                  category = category,
                  apiKey = trimmedKey,
                  endpointOrBaseUrl = endpoint.trim(),
                  notes = notes.trim(),
                  isPinned = isPinned,
                  createdAtMillis = existingEntry?.createdAtMillis ?: System.currentTimeMillis(),
                  updatedAtMillis = System.currentTimeMillis(),
                  lastCopiedAtMillis = existingEntry?.lastCopiedAtMillis,
                )
              )
            }
          },
          enabled = serviceName.isNotBlank() && apiKey.isNotBlank(),
          modifier = Modifier.weight(1f),
        ) {
          Text(if (existingEntry == null) "Save Key" else "Update Key")
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KeyDetailSheet(
  entry: ApiKeyEntry,
  isRevealed: Boolean,
  isCopied: Boolean = false,
  onDismiss: () -> Unit,
  onToggleReveal: () -> Unit,
  onCopyKey: () -> Unit,
  onCopyEndpoint: (String) -> Unit,
  onTogglePin: () -> Unit,
  onEdit: () -> Unit,
  onDeleteConfirmed: () -> Unit,
) {
  var showDeleteConfirm by remember { mutableStateOf(false) }
  val dateFormat = remember { DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT) }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
    containerColor = glassSheetContainerColor(),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .navigationBarsPadding()
        .padding(horizontal = 20.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        PlatformIconBadge(
          serviceName = entry.serviceName,
          apiKey = entry.apiKey,
          endpointUrl = entry.endpointOrBaseUrl,
          size = 48.dp,
          cornerRadius = 15.dp,
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = entry.serviceName,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
          )
          if (entry.label.isNotBlank()) {
            Text(
              text = entry.label,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
        IconButton(onClick = onTogglePin) {
          Icon(
            imageVector = Icons.Outlined.PushPin,
            contentDescription = if (entry.isPinned) "Unpin" else "Pin",
            tint = if (entry.isPinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        EnvironmentBadge(entry.environment)
        Surface(
          shape = MaterialTheme.shapes.small,
          color = MaterialTheme.colorScheme.secondaryContainer,
        ) {
          Text(
            text = entry.category,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }
      }

      LiquidGlassWell(
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(14.dp)) {
          Text(
            text = "API Key",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = if (isRevealed) entry.apiKey else maskApiKey(entry.apiKey),
            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
          )
          Spacer(modifier = Modifier.height(10.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onToggleReveal, shape = CircleShape, modifier = Modifier.weight(1f)) {
              Icon(
                imageVector = if (isRevealed) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(if (isRevealed) "Hide" else "Reveal")
            }
            Button(onClick = onCopyKey, shape = CircleShape, modifier = Modifier.weight(1f)) {
              Icon(
                imageVector = if (isCopied) Icons.Outlined.Check else Icons.Outlined.ContentCopy,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(if (isCopied) "Copied" else "Copy")
            }
          }
        }
      }

      if (entry.endpointOrBaseUrl.isNotBlank()) {
        Surface(
          shape = MaterialTheme.shapes.medium,
          color = MaterialTheme.colorScheme.surfaceContainerLow,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Endpoint",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Text(entry.endpointOrBaseUrl, style = MaterialTheme.typography.bodyMedium)
            }
            IconButton(onClick = { onCopyEndpoint(entry.endpointOrBaseUrl) }) {
              Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy endpoint")
            }
          }
        }
      }

      if (entry.notes.isNotBlank()) {
        Column {
          Text(
            text = "Notes",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(entry.notes, style = MaterialTheme.typography.bodyMedium)
        }
      }

      Text(
        text = "Updated ${dateFormat.format(Date(entry.updatedAtMillis))}",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(bottom = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        OutlinedButton(
          onClick = { showDeleteConfirm = true },
          colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
          modifier = Modifier.weight(1f),
        ) {
          Icon(Icons.Outlined.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("Delete")
        }
        Button(onClick = onEdit, modifier = Modifier.weight(1f)) {
          Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("Edit")
        }
      }
    }
  }

  if (showDeleteConfirm) {
    AlertDialog(
      onDismissRequest = { showDeleteConfirm = false },
      title = { Text("Delete ${entry.serviceName}?") },
      text = { Text("This permanently removes the key from your encrypted vault.") },
      confirmButton = {
        Button(
          onClick = {
            showDeleteConfirm = false
            onDeleteConfirmed()
          },
          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
        ) {
          Text("Delete")
        }
      },
      dismissButton = {
        TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
      },
    )
  }
}

@Composable
fun SettingsAndBackupSheet(
  settings: VaultSettings,
  biometricAvailable: Boolean,
  googleDriveInstalled: Boolean,
  entryCount: Int,
  onDismiss: () -> Unit,
  onSetPin: (String) -> Unit,
  onRemovePin: () -> Unit,
  onSelectThemeMode: (ThemeMode) -> Unit,
  onToggleBiometric: (Boolean) -> Unit,
  onToggleLockOnBackground: (Boolean) -> Unit,
  onToggleBlockScreenshots: (Boolean) -> Unit,
  onSelectClipboardTimeout: (Int) -> Unit,
  onRequestGoogleDriveBackup: (passphrase: String) -> Unit,
  onRequestExport: (passphrase: String) -> Unit,
  onRequestImport: (passphrase: String, merge: Boolean) -> Unit,
  onCheckUpdates: () -> Unit = {},
) {
  var showPinDialog by remember { mutableStateOf(false) }
  var showDriveBackupDialog by remember { mutableStateOf(false) }
  var showExportDialog by remember { mutableStateOf(false) }
  var showImportDialog by remember { mutableStateOf(false) }
  var showDeveloperDialog by remember { mutableStateOf(false) }
  val backupDateFormat = remember { DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT) }
  val darkTheme = LocalVaultDarkTheme.current
  val scope = rememberCoroutineScope()
  val density = LocalDensity.current
  val dragOffsetY = remember { Animatable(0f) }
  val dismissThresholdPx = with(density) { 120.dp.toPx() }
  val scrollState = rememberScrollState()
  val sheetShape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp)
  val sheetGlassTint = if (darkTheme) {
    Color(0xFF0A0514).copy(alpha = 0.85f)
  } else {
    Color(0xFFFFF8F3).copy(alpha = 0.85f)
  }
  val switchColors = SwitchDefaults.colors(
    checkedThumbColor = Color.White,
    checkedTrackColor = MaterialTheme.colorScheme.primary,
    uncheckedThumbColor = if (darkTheme) Color(0xFFE9D5FF) else Color(0xFF644D42),
    uncheckedTrackColor = if (darkTheme) Color(0xFF281A42) else Color(0xFFEDDCD2),
    uncheckedBorderColor = if (darkTheme) Color(0xFFA855F7).copy(alpha = 0.65f) else Color(0xFFC15F3C).copy(alpha = 0.55f),
    disabledCheckedThumbColor = Color.White.copy(alpha = 0.7f),
    disabledCheckedTrackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
    disabledUncheckedThumbColor = (if (darkTheme) Color(0xFFE9D5FF) else Color(0xFF644D42)).copy(alpha = 0.65f),
    disabledUncheckedTrackColor = if (darkTheme) Color(0xFF281A42).copy(alpha = 0.75f) else Color(0xFFEDDCD2).copy(alpha = 0.75f),
    disabledUncheckedBorderColor = if (darkTheme) Color(0xFFA855F7).copy(alpha = 0.45f) else Color(0xFFC15F3C).copy(alpha = 0.40f),
  )
  val itemColors = ListItemDefaults.colors(containerColor = Color.Transparent)

  BackHandler(onBack = onDismiss)

  Box(modifier = Modifier.fillMaxSize()) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(Color.Black.copy(alpha = if (darkTheme) 0.34f else 0.22f))
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          onClick = onDismiss,
        ),
    )

    Column(
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .statusBarsPadding()
        .padding(top = 48.dp)
        .offset { IntOffset(0, dragOffsetY.value.roundToInt()) }
        .fillMaxWidth()
        .liquidGlassSurface(
          shape = sheetShape,
          surfaceTint = sheetGlassTint,
          blurRadiusDp = 20f,
          enableLens = false,
          highlightAlpha = if (darkTheme) 0.72f else 0.90f,
        )
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          onClick = {},
        ),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .pointerInput(dismissThresholdPx) {
            detectVerticalDragGestures(
              onDragEnd = {
                scope.launch {
                  if (dragOffsetY.value >= dismissThresholdPx) {
                    onDismiss()
                  } else {
                    dragOffsetY.animateTo(0f, tween(180))
                  }
                }
              },
              onDragCancel = {
                scope.launch { dragOffsetY.animateTo(0f, tween(180)) }
              },
              onVerticalDrag = { change, dragAmount ->
                change.consume()
                scope.launch {
                  dragOffsetY.snapTo((dragOffsetY.value + dragAmount).coerceAtLeast(0f))
                }
              },
            )
          },
      ) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp, bottom = 4.dp),
          contentAlignment = Alignment.Center,
        ) {
          Box(
            modifier = Modifier
              .width(38.dp)
              .height(4.dp)
              .clip(CircleShape)
              .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)),
          )
        }

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 12.dp, top = 4.dp, bottom = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "Settings & Backup",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f),
          )
          IconButton(onClick = onDismiss) {
            Icon(
              imageVector = Icons.Outlined.Close,
              contentDescription = "Close Settings",
            )
          }
        }
      }

      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(scrollState)
          .navigationBarsPadding()
          .padding(bottom = 56.dp),
      ) {

      Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)) {
        Text("Appearance", style = MaterialTheme.typography.bodyLarge)
        Spacer(modifier = Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          ThemeMode.entries.forEach { mode ->
            FilterChip(
              selected = settings.themeMode == mode,
              onClick = { onSelectThemeMode(mode) },
              label = { Text(mode.displayName) },
            )
          }
        }
      }

      HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

      ListItem(
        colors = itemColors,
        leadingContent = { Icon(Icons.Outlined.Lock, contentDescription = null) },
        headlineContent = {
          Text(if (settings.isLockConfigured) "Master PIN Enabled" else "Set Master PIN")
        },
        supportingContent = {
          Text(
            if (settings.isLockConfigured) "Tap to change or disable vault lock"
            else "Protect your vault with a PIN"
          )
        },
        trailingContent = {
          Row {
            if (settings.isLockConfigured) {
              TextButton(onClick = onRemovePin) { Text("Disable") }
            }
            TextButton(onClick = { showPinDialog = true }) {
              Text(if (settings.isLockConfigured) "Change" else "Set PIN")
            }
          }
        },
      )

      ListItem(
        colors = itemColors,
        leadingContent = { Icon(Icons.Outlined.Fingerprint, contentDescription = null) },
        headlineContent = { Text("Biometric Unlock") },
        supportingContent = {
          Text(
            when {
              !biometricAvailable -> "No biometrics or device credential enrolled"
              !settings.isLockConfigured -> "Set a Master PIN first to enable biometrics"
              else -> "Unlock quickly with fingerprint or face"
            }
          )
        },
        trailingContent = {
          Switch(
            checked = settings.isLockConfigured && settings.biometricEnabled,
            enabled = settings.isLockConfigured && biometricAvailable,
            colors = switchColors,
            onCheckedChange = onToggleBiometric,
          )
        },
      )

      ListItem(
        colors = itemColors,
        leadingContent = { Icon(Icons.Outlined.PhonelinkLock, contentDescription = null) },
        headlineContent = { Text("Auto-lock on background") },
        supportingContent = {
          Text(
            if (settings.isLockConfigured) "Lock vault immediately when leaving the app"
            else "Locks on exit once a Master PIN is set"
          )
        },
        trailingContent = {
          Switch(
            checked = settings.lockOnBackground,
            colors = switchColors,
            onCheckedChange = onToggleLockOnBackground,
          )
        },
      )

      ListItem(
        colors = itemColors,
        leadingContent = { Icon(Icons.Outlined.Screenshot, contentDescription = null) },
        headlineContent = { Text("Block screenshots") },
        supportingContent = { Text("Hide keys from screenshots and app switcher") },
        trailingContent = {
          Switch(
            checked = settings.blockScreenshots,
            colors = switchColors,
            onCheckedChange = onToggleBlockScreenshots,
          )
        },
      )

      Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
        Text("Auto-clear clipboard", style = MaterialTheme.typography.bodyLarge)
        Spacer(modifier = Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          listOf(0 to "Off", 15 to "15s", 30 to "30s", 60 to "60s").forEach { (secs, label) ->
            FilterChip(
              selected = settings.autoClearClipboardSeconds == secs,
              onClick = { onSelectClipboardTimeout(secs) },
              label = { Text(label) },
            )
          }
        }
      }

      HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

      Text(
        text = "Backup & Google Drive",
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp),
      )

      if (settings.lastBackupAtMillis != null) {
        Text(
          text = "Last backup: ${backupDateFormat.format(Date(settings.lastBackupAtMillis))}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(horizontal = 20.dp, vertical = 2.dp),
        )
      }

      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Button(
          onClick = { showDriveBackupDialog = true },
          enabled = entryCount > 0,
          shape = CircleShape,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Icon(Icons.Outlined.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(8.dp))
          Text(if (googleDriveInstalled) "Save Backup to Google Drive" else "Share / Save to Drive")
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          OutlinedButton(
            onClick = { showExportDialog = true },
            enabled = entryCount > 0,
            shape = CircleShape,
            modifier = Modifier.weight(1f),
          ) {
            Icon(Icons.Outlined.FileUpload, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Save File")
          }
          OutlinedButton(
            onClick = { showImportDialog = true },
            shape = CircleShape,
            modifier = Modifier.weight(1f),
          ) {
            Icon(Icons.Outlined.FileDownload, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Restore")
          }
        }
      }

      HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

      ListItem(
        colors = itemColors,
        leadingContent = {
          Icon(
            imageVector = Icons.Outlined.SystemUpdate,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
          )
        },
        headlineContent = { Text("Check for App Updates") },
        supportingContent = { Text("Check GitHub releases for newer versions") },
        modifier = Modifier.clickable(onClick = onCheckUpdates),
      )

      Spacer(modifier = Modifier.height(6.dp))

      LiquidGlassWell(
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp)
          .clickable { showDeveloperDialog = true },
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.Center,
        ) {
          Icon(
            imageVector = Icons.Outlined.Code,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "Developed by VJXKULHARI",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }
      }
    }
  }

  if (showPinDialog) {
    SetPinDialog(
      onDismiss = { showPinDialog = false },
      onConfirm = { pin ->
        showPinDialog = false
        onSetPin(pin)
      },
    )
  }

  if (showDriveBackupDialog) {
    PassphraseDialog(
      title = "Save to Google Drive",
      subtitle = "Set a backup password to protect your $entryCount key(s) before uploading to Google Drive.",
      confirmLabel = "Open Google Drive",
      requireConfirmation = true,
      showMergeOption = false,
      onDismiss = { showDriveBackupDialog = false },
      onConfirm = { passphrase, _ ->
        showDriveBackupDialog = false
        onRequestGoogleDriveBackup(passphrase)
      },
    )
  }

  if (showExportDialog) {
    PassphraseDialog(
      title = "Save Backup File",
      subtitle = "Choose a backup password for your $entryCount key(s).",
      confirmLabel = "Choose Folder",
      requireConfirmation = true,
      showMergeOption = false,
      onDismiss = { showExportDialog = false },
      onConfirm = { passphrase, _ ->
        showExportDialog = false
        onRequestExport(passphrase)
      },
    )
  }

  if (showImportDialog) {
    PassphraseDialog(
      title = "Restore Backup",
      subtitle = "Enter your backup password, then select the file from Google Drive or device storage.",
      confirmLabel = "Pick File",
      requireConfirmation = false,
      showMergeOption = true,
      onDismiss = { showImportDialog = false },
      onConfirm = { passphrase, merge ->
        showImportDialog = false
        onRequestImport(passphrase, merge)
      },
    )
  }

  if (showDeveloperDialog) {
    DeveloperCreditDialog(onDismiss = { showDeveloperDialog = false })
  }
}

@Composable
private fun DeveloperCreditDialog(
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  val uriHandler = LocalUriHandler.current
  val darkTheme = LocalVaultDarkTheme.current
  val accentColors = accentGradientColors(darkTheme)
  var avatarBitmap by remember { mutableStateOf<ImageBitmap?>(null) }

  LaunchedEffect(Unit) {
    avatarBitmap = PlatformIconCache.loadImageUrl(
      context = context,
      url = "https://avatars.githubusercontent.com/vjxkulhari?v=4",
      cacheKey = "github_avatar_vjxkulhari",
    )
  }

  Dialog(onDismissRequest = onDismiss) {
    LiquidGlassCard(
      shape = RoundedCornerShape(30.dp),
      elevation = 16.dp,
      opaqueGlass = true,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(11.dp),
      ) {
        val loadedAvatar = avatarBitmap
        if (loadedAvatar != null) {
          Image(
            bitmap = loadedAvatar,
            contentDescription = "VJXKULHARI",
            contentScale = ContentScale.Crop,
            modifier = Modifier
              .size(76.dp)
              .clip(CircleShape)
              .border(2.dp, Brush.linearGradient(accentColors), CircleShape),
          )
        } else {
          Box(
            modifier = Modifier
              .size(76.dp)
              .clip(CircleShape)
              .background(Brush.linearGradient(accentColors))
              .border(1.5.dp, Color.White.copy(alpha = 0.6f), CircleShape),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = "VK",
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.Bold,
              color = Color.White,
            )
          }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text(
            text = "VJXKULHARI",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = "Developer • API Vault",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        DeveloperLinkRow(
          icon = Icons.Outlined.Code,
          title = "GitHub",
          subtitle = "github.com/vjxkulhari",
          onClick = { runCatching { uriHandler.openUri("https://github.com/vjxkulhari") } },
        )

        DeveloperLinkRow(
          leadingIcon = { InstagramGlyph(tint = MaterialTheme.colorScheme.primary) },
          title = "Instagram",
          subtitle = "instagram.com/vjxkulhari",
          onClick = { runCatching { uriHandler.openUri("https://www.instagram.com/vjxkulhari") } },
        )

        DeveloperLinkRow(
          icon = Icons.Outlined.Badge,
          title = "LinkedIn",
          subtitle = "linkedin.com/in/vjxkulhari",
          onClick = { runCatching { uriHandler.openUri("https://www.linkedin.com/in/vjxkulhari/") } },
        )

        DeveloperLinkRow(
          icon = Icons.Outlined.Language,
          title = "Portfolio",
          subtitle = "vjxkulhari.netlify.app",
          onClick = { runCatching { uriHandler.openUri("https://vjxkulhari.netlify.app/") } },
        )

        Spacer(modifier = Modifier.height(2.dp))

        Button(
          onClick = onDismiss,
          shape = CircleShape,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text("Close")
        }
      }
    }
  }
}

@Composable
private fun InstagramGlyph(tint: Color, modifier: Modifier = Modifier) {
  Canvas(modifier = modifier.size(20.dp)) {
    val stroke = 1.75.dp.toPx()
    val inset = stroke / 2f
    val boxSize = size.minDimension - stroke
    val corner = boxSize * 0.28f
    drawRoundRect(
      color = tint,
      topLeft = Offset(inset, inset),
      size = Size(boxSize, boxSize),
      cornerRadius = CornerRadius(corner, corner),
      style = Stroke(width = stroke),
    )
    drawCircle(
      color = tint,
      radius = boxSize * 0.24f,
      center = center,
      style = Stroke(width = stroke),
    )
    drawCircle(
      color = tint,
      radius = stroke * 0.65f,
      center = Offset(size.width * 0.72f, size.height * 0.28f),
    )
  }
}

@Composable
private fun DeveloperLinkRow(
  title: String,
  subtitle: String,
  onClick: () -> Unit,
  icon: ImageVector? = null,
  leadingIcon: (@Composable () -> Unit)? = null,
) {
  LiquidGlassWell(
    shape = RoundedCornerShape(16.dp),
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onClick),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      if (leadingIcon != null) {
        leadingIcon()
      } else if (icon != null) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(20.dp),
        )
      }
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.SemiBold,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      Icon(
        imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
        contentDescription = "Open $title",
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(18.dp),
      )
    }
  }
}

@Composable
private fun SetPinDialog(
  onDismiss: () -> Unit,
  onConfirm: (String) -> Unit,
) {
  var pin by remember { mutableStateOf("") }
  var confirmPin by remember { mutableStateOf("") }
  val error = when {
    pin.isNotEmpty() && pin.length < 4 -> "Minimum 4 digits"
    confirmPin.isNotEmpty() && pin != confirmPin -> "PINs do not match"
    else -> null
  }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Set Master PIN") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
          value = pin,
          onValueChange = { pin = it },
          label = { Text("New PIN (min 4 digits)") },
          visualTransformation = PasswordVisualTransformation(),
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = confirmPin,
          onValueChange = { confirmPin = it },
          label = { Text("Confirm PIN") },
          visualTransformation = PasswordVisualTransformation(),
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
          singleLine = true,
          isError = error != null,
          supportingText = error?.let { { Text(it) } },
          modifier = Modifier.fillMaxWidth(),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = { onConfirm(pin) },
        enabled = pin.length >= 4 && pin == confirmPin,
      ) {
        Text("Save PIN")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Cancel") }
    },
  )
}

@Composable
private fun PassphraseDialog(
  title: String,
  subtitle: String,
  confirmLabel: String,
  requireConfirmation: Boolean,
  showMergeOption: Boolean,
  onDismiss: () -> Unit,
  onConfirm: (passphrase: String, merge: Boolean) -> Unit,
) {
  var passphrase by remember { mutableStateOf("") }
  var confirm by remember { mutableStateOf("") }
  var merge by remember { mutableStateOf(true) }
  var showPass by remember { mutableStateOf(false) }

  val error = when {
    passphrase.isNotEmpty() && passphrase.length < 6 -> "Use at least 6 characters"
    requireConfirmation && confirm.isNotEmpty() && passphrase != confirm -> "Passphrases do not match"
    else -> null
  }
  val valid = passphrase.length >= 6 && (!requireConfirmation || passphrase == confirm)

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(title) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(subtitle, style = MaterialTheme.typography.bodySmall)
        OutlinedTextField(
          value = passphrase,
          onValueChange = { passphrase = it },
          label = { Text("Backup Passphrase") },
          visualTransformation = if (showPass) VisualTransformation.None else PasswordVisualTransformation(),
          trailingIcon = {
            IconButton(onClick = { showPass = !showPass }) {
              Icon(
                if (showPass) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                contentDescription = null,
              )
            }
          },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        if (requireConfirmation) {
          OutlinedTextField(
            value = confirm,
            onValueChange = { confirm = it },
            label = { Text("Confirm Passphrase") },
            visualTransformation = if (showPass) VisualTransformation.None else PasswordVisualTransformation(),
            singleLine = true,
            isError = error != null,
            supportingText = error?.let { { Text(it) } },
            modifier = Modifier.fillMaxWidth(),
          )
        } else if (error != null) {
          Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }

        if (showMergeOption) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = merge, onCheckedChange = { merge = it })
            Text(
              text = if (merge) "Merge with existing keys" else "Replace existing keys",
              style = MaterialTheme.typography.bodyMedium,
            )
          }
        }
      }
    },
    confirmButton = {
      Button(onClick = { onConfirm(passphrase, merge) }, enabled = valid) {
        Text(confirmLabel)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Cancel") }
    },
  )
}
