package com.apikeyvault.app.model

import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
enum class KeyEnvironment(val displayName: String, val shortBadge: String) {
  PRODUCTION("Production", "PROD"),
  STAGING("Staging", "STAGE"),
  DEVELOPMENT("Development", "DEV"),
  PERSONAL("Personal", "PERSONAL"),
}

@Serializable
data class ApiKeyEntry(
  val id: String = UUID.randomUUID().toString(),
  val serviceName: String,
  val label: String = "",
  val environment: KeyEnvironment = KeyEnvironment.PRODUCTION,
  val category: String = DEFAULT_CATEGORIES.first(),
  val apiKey: String,
  val endpointOrBaseUrl: String = "",
  val notes: String = "",
  val isPinned: Boolean = false,
  val createdAtMillis: Long = System.currentTimeMillis(),
  val updatedAtMillis: Long = System.currentTimeMillis(),
  val lastCopiedAtMillis: Long? = null,
) {
  companion object {
    val DEFAULT_CATEGORIES = listOf("AI & ML", "Cloud", "Payments", "DevTools", "Database", "Other")
    val QUICK_SERVICES = listOf("OpenAI", "Anthropic", "Gemini", "GitHub", "Stripe", "AWS", "Supabase")
  }
}

@Serializable
enum class ThemeMode(val displayName: String) {
  SYSTEM("System"),
  DARK("Dark"),
  LIGHT("Light"),
}

@Serializable
data class VaultSettings(
  val pinHashBase64: String? = null,
  val pinSaltBase64: String? = null,
  val biometricEnabled: Boolean = false,
  val lockOnBackground: Boolean = true,
  val blockScreenshots: Boolean = false,
  val autoClearClipboardSeconds: Int = 30,
  val themeMode: ThemeMode = ThemeMode.SYSTEM,
  val lastBackupAtMillis: Long? = null,
) {
  val isLockConfigured: Boolean
    get() = !pinHashBase64.isNullOrBlank() && !pinSaltBase64.isNullOrBlank()
}

@Serializable
data class VaultPayload(
  val version: Int = 1,
  val entries: List<ApiKeyEntry> = emptyList(),
  val settings: VaultSettings = VaultSettings(),
)

@Serializable
data class EncryptedExportEnvelope(
  val format: String = "apikeyvault-v1",
  val kdf: String = "PBKDF2WithHmacSHA256",
  val iterations: Int = 120_000,
  val saltBase64: String,
  val ivBase64: String,
  val ciphertextBase64: String,
)
