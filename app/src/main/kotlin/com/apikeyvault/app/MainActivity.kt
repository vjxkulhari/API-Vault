package com.apikeyvault.app

import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.apikeyvault.app.ui.theme.APIKeyVaultTheme
import com.apikeyvault.app.ui.theme.resolveDarkTheme
import com.apikeyvault.app.ui.vault.VaultApp
import com.apikeyvault.app.ui.vault.VaultViewModel

class MainActivity : FragmentActivity() {

  private var pendingCreateBackupCallback: ((Uri?) -> Unit)? = null
  private var pendingOpenBackupCallback: ((Uri?) -> Unit)? = null

  private val viewModel: VaultViewModel by viewModels {
    VaultViewModel.Factory(applicationContext)
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    applyImmersiveFullscreen()

    lifecycle.addObserver(
      LifecycleEventObserver { _, event ->
        if (event == Lifecycle.Event.ON_STOP && !isChangingConfigurations) {
          viewModel.onAppBackgrounded()
        }
      }
    )

    val biometricAvailable = canUseBiometrics()

    setContent {
      val uiState by viewModel.uiState.collectAsStateWithLifecycle()
      val isDark = resolveDarkTheme(uiState.settings.themeMode)

      LaunchedEffect(isDark) {
        val barStyle = if (isDark) {
          SystemBarStyle.dark(Color.TRANSPARENT)
        } else {
          SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        }
        enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)
        applyImmersiveFullscreen()
      }

      APIKeyVaultTheme(darkTheme = isDark) {
        Surface(
          modifier = Modifier.fillMaxSize(),
          color = MaterialTheme.colorScheme.background,
        ) {
          VaultApp(
            viewModel = viewModel,
            biometricAvailable = biometricAvailable,
            onRequestBiometricUnlock = ::promptBiometricUnlock,
            onBlockScreenshotsChanged = ::applyScreenshotProtection,
            onLaunchCreateBackup = ::launchCreateBackupDocument,
            onLaunchOpenBackup = ::launchOpenBackupDocument,
          )
        }
      }
    }
  }

  override fun onWindowFocusChanged(hasFocus: Boolean) {
    super.onWindowFocusChanged(hasFocus)
    if (hasFocus) {
      applyImmersiveFullscreen()
    }
  }

  private fun applyImmersiveFullscreen() {
    val controller = WindowCompat.getInsetsController(window, window.decorView)
    controller.systemBarsBehavior =
      WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    controller.hide(WindowInsetsCompat.Type.systemBars())
  }

  private fun applyScreenshotProtection(block: Boolean) {
    if (block) {
      window.setFlags(
        WindowManager.LayoutParams.FLAG_SECURE,
        WindowManager.LayoutParams.FLAG_SECURE,
      )
    } else {
      window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
    }
  }

  private fun canUseBiometrics(): Boolean {
    val manager = BiometricManager.from(this)
    val result = manager.canAuthenticate(
      BiometricManager.Authenticators.BIOMETRIC_STRONG or
        BiometricManager.Authenticators.DEVICE_CREDENTIAL
    )
    return result == BiometricManager.BIOMETRIC_SUCCESS
  }

  private fun promptBiometricUnlock(onSuccess: () -> Unit) {
    val executor = ContextCompat.getMainExecutor(this)
    val prompt = BiometricPrompt(
      this,
      executor,
      object : BiometricPrompt.AuthenticationCallback() {
        override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
          super.onAuthenticationSucceeded(result)
          onSuccess()
        }
      },
    )
    val promptInfo = BiometricPrompt.PromptInfo.Builder()
      .setTitle("Unlock API Vault")
      .setSubtitle("Verify your identity to continue")
      .setAllowedAuthenticators(
        BiometricManager.Authenticators.BIOMETRIC_STRONG or
          BiometricManager.Authenticators.DEVICE_CREDENTIAL
      )
      .build()
    prompt.authenticate(promptInfo)
  }

  private fun launchCreateBackupDocument(suggestedName: String, onResult: (Uri?) -> Unit) {
    pendingCreateBackupCallback = onResult
    val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
      addCategory(Intent.CATEGORY_OPENABLE)
      type = "application/json"
      putExtra(Intent.EXTRA_TITLE, suggestedName)
    }
    @Suppress("DEPRECATION")
    startActivityForResult(intent, REQUEST_CODE_CREATE_BACKUP)
  }

  private fun launchOpenBackupDocument(onResult: (Uri?) -> Unit) {
    pendingOpenBackupCallback = onResult
    val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
      addCategory(Intent.CATEGORY_OPENABLE)
      type = "*/*"
      putExtra(Intent.EXTRA_MIME_TYPES, arrayOf("application/json", "text/plain", "*/*"))
    }
    @Suppress("DEPRECATION")
    startActivityForResult(intent, REQUEST_CODE_OPEN_BACKUP)
  }

  @Suppress("DEPRECATION")
  override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
    super.onActivityResult(requestCode, resultCode, data)
    val uri = if (resultCode == RESULT_OK) data?.data else null
    when (requestCode) {
      REQUEST_CODE_CREATE_BACKUP -> {
        pendingCreateBackupCallback?.invoke(uri)
        pendingCreateBackupCallback = null
      }
      REQUEST_CODE_OPEN_BACKUP -> {
        pendingOpenBackupCallback?.invoke(uri)
        pendingOpenBackupCallback = null
      }
    }
  }

  companion object {
    private const val REQUEST_CODE_CREATE_BACKUP = 1002
    private const val REQUEST_CODE_OPEN_BACKUP = 1003
  }
}
