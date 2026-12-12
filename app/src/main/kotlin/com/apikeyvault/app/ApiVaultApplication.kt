package com.apikeyvault.app

import android.app.Activity
import android.app.Application
import android.content.ComponentName
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle

class ApiVaultApplication : Application() {

  private var startedActivities = 0
  private var pendingDisableAlias: ComponentName? = null

  override fun onCreate() {
    super.onCreate()
    registerActivityLifecycleCallbacks(
      object : ActivityLifecycleCallbacks {
        override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) = Unit

        override fun onActivityStarted(activity: Activity) {
          startedActivities++
        }

        override fun onActivityResumed(activity: Activity) = Unit
        override fun onActivityPaused(activity: Activity) = Unit

        override fun onActivityStopped(activity: Activity) {
          startedActivities = (startedActivities - 1).coerceAtLeast(0)
          if (startedActivities == 0) {
            flushPendingDisable()
          }
        }

        override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit
        override fun onActivityDestroyed(activity: Activity) = Unit
      }
    )
    syncLauncherIconWithSystemTheme(resources.configuration, deferDisableIfForeground = true)
  }

  override fun onConfigurationChanged(newConfig: Configuration) {
    super.onConfigurationChanged(newConfig)
    syncLauncherIconWithSystemTheme(newConfig, deferDisableIfForeground = startedActivities > 0)
  }

  private fun syncLauncherIconWithSystemTheme(
    configuration: Configuration,
    deferDisableIfForeground: Boolean,
  ) {
    val isSystemDark =
      (configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES

    val lightAlias = ComponentName(packageName, "$packageName.LauncherLightAlias")
    val darkAlias = ComponentName(packageName, "$packageName.LauncherDarkAlias")
    val pm = packageManager

    val targetAlias = if (isSystemDark) darkAlias else lightAlias
    val otherAlias = if (isSystemDark) lightAlias else darkAlias

    val targetState = pm.getComponentEnabledSetting(targetAlias)
    val otherState = pm.getComponentEnabledSetting(otherAlias)

    val needsTargetEnable = targetState != PackageManager.COMPONENT_ENABLED_STATE_ENABLED
    val needsOtherDisable = otherState != PackageManager.COMPONENT_ENABLED_STATE_DISABLED

    if (!needsTargetEnable && !needsOtherDisable) {
      pendingDisableAlias = null
      return
    }

    if (deferDisableIfForeground) {
      // Enable the matching alias immediately, but defer disabling the launching alias until
      // the app moves to the background so Android does not close the foreground task.
      if (needsTargetEnable) {
        pm.setComponentEnabledSetting(
          targetAlias,
          PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
          PackageManager.DONT_KILL_APP,
        )
      }
      pendingDisableAlias = if (needsOtherDisable) otherAlias else null
      return
    }

    pendingDisableAlias = null
    applyComponentStates(pm, targetAlias, needsTargetEnable, otherAlias, needsOtherDisable)
  }

  private fun flushPendingDisable() {
    val aliasToDisable = pendingDisableAlias ?: return
    pendingDisableAlias = null
    val pm = packageManager
    if (pm.getComponentEnabledSetting(aliasToDisable) != PackageManager.COMPONENT_ENABLED_STATE_DISABLED) {
      pm.setComponentEnabledSetting(
        aliasToDisable,
        PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
        PackageManager.DONT_KILL_APP,
      )
    }
  }

  private fun applyComponentStates(
    pm: PackageManager,
    targetAlias: ComponentName,
    needsTargetEnable: Boolean,
    otherAlias: ComponentName,
    needsOtherDisable: Boolean,
  ) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      val updates = buildList {
        if (needsTargetEnable) {
          add(
            PackageManager.ComponentEnabledSetting(
              targetAlias,
              PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
              PackageManager.DONT_KILL_APP,
            )
          )
        }
        if (needsOtherDisable) {
          add(
            PackageManager.ComponentEnabledSetting(
              otherAlias,
              PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
              PackageManager.DONT_KILL_APP,
            )
          )
        }
      }
      if (updates.isNotEmpty()) {
        pm.setComponentEnabledSettings(updates)
      }
    } else {
      if (needsTargetEnable) {
        pm.setComponentEnabledSetting(
          targetAlias,
          PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
          PackageManager.DONT_KILL_APP,
        )
      }
      if (needsOtherDisable) {
        pm.setComponentEnabledSetting(
          otherAlias,
          PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
          PackageManager.DONT_KILL_APP,
        )
      }
    }
  }
}
