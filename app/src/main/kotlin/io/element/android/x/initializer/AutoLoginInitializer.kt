/*
 * Copyright (c) 2025 Element Creations Ltd.
 * Copyright 2022-2025 New Vector Ltd.
 *
 * SPDX-License-Identifier: AGPL-3.0-only OR LicenseRef-Element-Commercial.
 * Please see LICENSE files in the repository root for full details.
 */

package io.element.android.x.initializer

import android.content.Context
import androidx.startup.Initializer
import io.element.android.libraries.architecture.bindings
import io.element.android.libraries.matrix.impl.paths.SessionPathsFactory
import io.element.android.libraries.sessionstorage.api.LoginType
import io.element.android.libraries.sessionstorage.api.SessionData
import io.element.android.libraries.sessionstorage.api.SessionStore
import io.element.android.x.config.AutoLoginConfig
import io.element.android.x.di.AppBindings
import kotlinx.coroutines.runBlocking
import timber.log.Timber
import java.io.File
import java.util.Date

private val loggerTag = "AutoLoginInitializer"

/**
 * Initializer that automatically creates a session with predefined credentials
 * if auto-login is enabled and no sessions exist.
 */
class AutoLoginInitializer : Initializer<Unit> {
    override fun create(context: Context) {
        if (!AutoLoginConfig.enabled) {
            Timber.tag(loggerTag).d("Auto-login is disabled")
            return
        }

        val appBindings = context.bindings<AppBindings>()
        val sessionStore = appBindings.sessionStore()
        
        // Check if sessions already exist
        val existingSessions = runBlocking {
            sessionStore.numberOfSessions()
        }
        
        if (existingSessions > 0) {
            Timber.tag(loggerTag).d("Sessions already exist ($existingSessions), skipping auto-login")
            return
        }

        Timber.tag(loggerTag).d("No sessions found, creating auto-login session...")
        
        // Create session paths using the same structure as the app
        // Base directory is typically context.filesDir, cache directory is context.cacheDir
        val baseDirectory = context.filesDir
        val cacheDirectory = context.cacheDir
        val sessionPathsFactory = SessionPathsFactory(baseDirectory, cacheDirectory)
        val sessionPaths = sessionPathsFactory.create()
        
        // Ensure directories exist
        sessionPaths.fileDirectory.mkdirs()
        sessionPaths.cacheDirectory.mkdirs()
        
        // Create session data
        val sessionData = SessionData(
            userId = AutoLoginConfig.userId,
            deviceId = AutoLoginConfig.deviceId,
            accessToken = AutoLoginConfig.accessToken,
            refreshToken = AutoLoginConfig.refreshToken,
            homeserverUrl = AutoLoginConfig.getHomeserverUrl(),
            oidcData = null,
            slidingSyncProxy = null,
            loginTimestamp = Date(),
            isTokenValid = true,
            loginType = LoginType.CUSTOM,
            passphrase = null,
            sessionPath = sessionPaths.fileDirectory.absolutePath,
            cachePath = sessionPaths.cacheDirectory.absolutePath,
            position = 0, // Will be set by addSession
            lastUsageIndex = 0, // Will be set by addSession
            userDisplayName = null,
            userAvatarUrl = null,
        )
        
        // Add session to store
        runBlocking {
            try {
                sessionStore.addSession(sessionData)
                Timber.tag(loggerTag).i("Auto-login session created successfully for user: ${AutoLoginConfig.userId}")
            } catch (e: Exception) {
                Timber.tag(loggerTag).e(e, "Failed to create auto-login session")
            }
        }
    }

    override fun dependencies(): List<Class<out Initializer<*>>> {
        // Run after CrashInitializer and PlatformInitializer to ensure logging is set up
        return listOf(CrashInitializer::class.java, PlatformInitializer::class.java)
    }
}

