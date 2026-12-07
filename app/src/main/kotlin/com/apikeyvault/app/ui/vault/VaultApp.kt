package com.apikeyvault.app.ui.vault

import android.Manifest
import android.app.Activity
import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PersistableBundle
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.apikeyvault.app.model.ApiKeyEntry
import com.apikeyvault.app.network.AppUpdateNotifier
import com.apikeyvault.app.ui.theme.LocalAppBackdrop
import com.apikeyvault.app.ui.theme.backdrop.backdrops.layerBackdrop
import com.apikeyvault.app.ui.theme.backdrop.backdrops.rememberLayerBackdrop
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val GOOGLE_DRIVE_PACKAGE = "com.google.android.apps.docs"

@Composable
fun VaultApp(
  viewModel: VaultViewModel,
  biometricAvailable: Boolean,
  onRequestBiometricUnlock: (onSuccess: () -> Unit) -> Unit,
  onBlockScreenshotsChanged: (Boolean) -> Unit,
  onLaunchCreateBackup: (suggestedName: String, onResult: (Uri?) -> Unit) -> Unit,
  onLaunchOpenBackup: (onResult: (Uri?) -> Unit) -> Unit,
) {
  val context = LocalContext.current
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()

  var showOpeningSplash by rememberSaveable { mutableStateOf(true) }
  var showAddEditSheet by remember { mutableStateOf(false) }
  var editingEntry by remember { mutableStateOf<ApiKeyEntry?>(null) }
  var selectedDetailEntryId by remember { mutableStateOf<String?>(null) }
  var showSettingsSheet by remember { mutableStateOf(false) }

  var pendingExportPassphrase by rememberSaveable { mutableStateOf<String?>(null) }
  var pendingImportPassphrase by rememberSaveable { mutableStateOf<String?>(null) }
  var pendingImportMerge by rememberSaveable { mutableStateOf(true) }

  val googleDriveInstalled = remember(context) {
    runCatching {
      context.packageManager.getPackageInfo(GOOGLE_DRIVE_PACKAGE, 0)
      true
    }.getOrDefault(false)
  }

  val handleExportUri: (Uri?) -> Unit = { uri ->
    val passphrase = pendingExportPassphrase
    pendingExportPassphrase = null
    if (uri != null && passphrase != null) {
      scope.launch {
        viewModel.exportEncryptedBackup(passphrase)
          .onSuccess { jsonText ->
            runCatching {
              context.contentResolver.openOutputStream(uri)?.use { out ->
                out.write(jsonText.toByteArray(Charsets.UTF_8))
              } ?: error("Unable to open destination file")
            }.onSuccess {
              viewModel.notifyMessage("Backup saved")
            }.onFailure { err ->
              viewModel.notifyMessage("Backup failed: ${err.message}")
            }
          }
          .onFailure { err ->
            viewModel.notifyMessage("Backup failed: ${err.message}")
          }
      }
    }
  }

  val handleImportUri: (Uri?) -> Unit = { uri ->
    val passphrase = pendingImportPassphrase
    val merge = pendingImportMerge
    pendingImportPassphrase = null
    if (uri != null && passphrase != null) {
      scope.launch {
        val jsonText = runCatching {
          context.contentResolver.openInputStream(uri)?.use { input ->
            input.readBytes().toString(Charsets.UTF_8)
          } ?: error("Unable to read backup file")
        }
        jsonText.onSuccess { text ->
          viewModel.importEncryptedBackup(text, passphrase, merge)
            .onSuccess { count ->
              viewModel.notifyMessage("Restored $count key(s)")
            }
            .onFailure {
              viewModel.notifyMessage("Restore failed: wrong password or invalid file")
            }
        }.onFailure { err ->
          viewModel.notifyMessage("Restore failed: ${err.message}")
        }
      }
    }
  }

  LaunchedEffect(uiState.settings.blockScreenshots) {
    onBlockScreenshotsChanged(uiState.settings.blockScreenshots)
  }

  LaunchedEffect(Unit) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      val granted = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.POST_NOTIFICATIONS,
      ) == PackageManager.PERMISSION_GRANTED
      if (!granted) {
        context.findActivity()?.let { activity ->
          ActivityCompat.requestPermissions(
            activity,
            arrayOf(Manifest.permission.POST_NOTIFICATIONS),
            1001,
          )
        }
      }
    }
  }

  LaunchedEffect(Unit) {
    viewModel.events.collect { event ->
      val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
      when (event) {
        is VaultEvent.CopyToClipboard -> {
          val clip = ClipData.newPlainText(event.label, event.value).apply {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
              description.extras = PersistableBundle().apply {
                putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true)
              }
            }
          }
          clipboard.setPrimaryClip(clip)
          val msg = if (event.autoClearSeconds > 0) {
            "Copied ${event.label} (clears in ${event.autoClearSeconds}s)"
          } else {
            "Copied ${event.label}"
          }
          scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg)
          }
        }
        VaultEvent.ClearClipboard -> {
          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            clipboard.clearPrimaryClip()
          } else {
            clipboard.setPrimaryClip(ClipData.newPlainText("", ""))
          }
          scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar("Clipboard cleared")
          }
        }
        is VaultEvent.ShowMessage -> {
          scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(event.message)
          }
        }
        is VaultEvent.UpdateAvailable -> {
          AppUpdateNotifier.showUpdateNotification(context, event.update)
        }
      }
    }
  }

  Box(modifier = Modifier.fillMaxSize()) {
    if (uiState.isLocked) {
      LaunchedEffect(uiState.isLocked, uiState.settings.biometricEnabled, biometricAvailable, showOpeningSplash) {
        if (!showOpeningSplash && uiState.isLocked && uiState.settings.biometricEnabled && biometricAvailable) {
          onRequestBiometricUnlock { viewModel.unlockWithBiometricSuccess() }
        }
      }

      LockScreen(
        biometricAvailable = biometricAvailable,
        biometricEnabled = uiState.settings.biometricEnabled,
        errorMessage = uiState.unlockError,
        onUnlockWithPin = viewModel::unlockWithPin,
        onClearError = viewModel::clearUnlockError,
        onRequestBiometric = {
          onRequestBiometricUnlock { viewModel.unlockWithBiometricSuccess() }
        },
      )
    } else {
      val settingsBackdrop = rememberLayerBackdrop()

      Box(
        modifier = Modifier
          .fillMaxSize()
          .layerBackdrop(settingsBackdrop),
      ) {
        VaultHomeScreen(
          uiState = uiState,
          snackbarHostState = snackbarHostState,
          onSearchQueryChange = viewModel::onSearchQueryChange,
          onEnvironmentSelected = viewModel::onEnvironmentSelected,
          onToggleReveal = viewModel::toggleReveal,
          onCopyKey = viewModel::copyApiKey,
          onTogglePin = viewModel::togglePin,
          onEntryClick = { entry -> selectedDetailEntryId = entry.id },
          onAddClick = {
            editingEntry = null
            showAddEditSheet = true
          },
          onCycleTheme = viewModel::toggleDarkLightTheme,
          onSettingsClick = { showSettingsSheet = true },
          onLockClick = viewModel::lockVault,
          onOpenUpdate = { url ->
            runCatching {
              context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
            }
          },
          onDismissUpdate = viewModel::dismissUpdateBanner,
        )
      }

      val detailEntry = selectedDetailEntryId?.let { id -> uiState.entries.find { it.id == id } }
      if (detailEntry != null) {
        KeyDetailSheet(
          entry = detailEntry,
          isRevealed = detailEntry.id in uiState.revealedIds,
          isCopied = detailEntry.id == uiState.lastCopiedId,
          onDismiss = { selectedDetailEntryId = null },
          onToggleReveal = { viewModel.toggleReveal(detailEntry.id) },
          onCopyKey = { viewModel.copyApiKey(detailEntry) },
          onCopyEndpoint = { url -> viewModel.copyPlainValue("Endpoint", url) },
          onTogglePin = { viewModel.togglePin(detailEntry.id) },
          onEdit = {
            selectedDetailEntryId = null
            editingEntry = detailEntry
            showAddEditSheet = true
          },
          onDeleteConfirmed = {
            selectedDetailEntryId = null
            viewModel.deleteEntry(detailEntry.id, detailEntry.serviceName)
          },
        )
      }

      if (showAddEditSheet) {
        AddEditKeySheet(
          existingEntry = editingEntry,
          onDismiss = {
            showAddEditSheet = false
            editingEntry = null
          },
          onSave = { entry ->
            viewModel.saveEntry(entry)
            showAddEditSheet = false
            editingEntry = null
          },
        )
      }

      AnimatedVisibility(
        visible = showSettingsSheet,
        enter = fadeIn(tween(200)) + slideInVertically(animationSpec = tween(240)) { it / 3 },
        exit = fadeOut(tween(180)) + slideOutVertically(animationSpec = tween(200)) { it / 2 },
      ) {
        CompositionLocalProvider(LocalAppBackdrop provides settingsBackdrop) {
          SettingsAndBackupSheet(
            settings = uiState.settings,
            biometricAvailable = biometricAvailable,
            googleDriveInstalled = googleDriveInstalled,
            entryCount = uiState.entries.size,
            onDismiss = { showSettingsSheet = false },
            onSetPin = viewModel::setMasterPin,
            onRemovePin = viewModel::removeMasterPin,
            onSelectThemeMode = viewModel::setThemeMode,
            onToggleBiometric = { enabled ->
              viewModel.updateSettings { it.copy(biometricEnabled = enabled) }
            },
            onToggleLockOnBackground = { enabled ->
              viewModel.updateSettings { it.copy(lockOnBackground = enabled) }
            },
            onToggleBlockScreenshots = { enabled ->
              viewModel.updateSettings { it.copy(blockScreenshots = enabled) }
            },
            onSelectClipboardTimeout = { seconds ->
              viewModel.updateSettings { it.copy(autoClearClipboardSeconds = seconds) }
            },
            onRequestGoogleDriveBackup = { passphrase ->
              showSettingsSheet = false
              scope.launch {
                viewModel.exportEncryptedBackup(passphrase)
                  .onSuccess { jsonText ->
                    launchGoogleDriveBackup(context, jsonText, googleDriveInstalled)
                      .onFailure { err ->
                        viewModel.notifyMessage("Unable to open Drive: ${err.message}")
                      }
                  }
                  .onFailure { err ->
                    viewModel.notifyMessage("Backup failed: ${err.message}")
                  }
              }
            },
            onRequestExport = { passphrase ->
              pendingExportPassphrase = passphrase
              showSettingsSheet = false
              val stamp = SimpleDateFormat("yyyyMMdd-HHmm", Locale.US).format(Date())
              onLaunchCreateBackup("api-vault-backup-$stamp.json", handleExportUri)
            },
            onRequestImport = { passphrase, merge ->
              pendingImportPassphrase = passphrase
              pendingImportMerge = merge
              showSettingsSheet = false
              onLaunchOpenBackup(handleImportUri)
            },
            onCheckUpdates = {
              showSettingsSheet = false
              viewModel.checkForAppUpdates(silent = false)
            },
          )
        }
      }
    }

    AnimatedVisibility(
      visible = showOpeningSplash,
      enter = fadeIn(tween(150)),
      exit = fadeOut(tween(380)) + scaleOut(targetScale = 1.06f, animationSpec = tween(380)),
    ) {
      VaultOpeningSplash(onFinished = { showOpeningSplash = false })
    }
  }
}

private tailrec fun Context.findActivity(): Activity? =
  when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
  }

private fun launchGoogleDriveBackup(
  context: Context,
  backupJson: String,
  googleDriveInstalled: Boolean,
): Result<Unit> = runCatching {
  val backupDir = File(context.cacheDir, "backups").apply { mkdirs() }
  backupDir.listFiles()?.forEach { it.delete() }

  val stamp = SimpleDateFormat("yyyyMMdd-HHmm", Locale.US).format(Date())
  val file = File(backupDir, "api-vault-backup-$stamp.json")
  file.writeText(backupJson, Charsets.UTF_8)

  val contentUri = FileProvider.getUriForFile(
    context,
    "${context.packageName}.fileprovider",
    file,
  )

  val sendIntent = Intent(Intent.ACTION_SEND).apply {
    type = "application/json"
    putExtra(Intent.EXTRA_STREAM, contentUri)
    putExtra(Intent.EXTRA_SUBJECT, file.name)
    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    if (googleDriveInstalled) {
      `package` = GOOGLE_DRIVE_PACKAGE
    }
  }

  val targetIntent = if (googleDriveInstalled) {
    sendIntent
  } else {
    Intent.createChooser(sendIntent, "Save API Vault Backup")
  }
  context.startActivity(targetIntent)
}
