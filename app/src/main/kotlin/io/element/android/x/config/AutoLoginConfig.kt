/*
 * Copyright (c) 2025 Element Creations Ltd.
 * Copyright 2022-2025 New Vector Ltd.
 *
 * SPDX-License-Identifier: AGPL-3.0-only OR LicenseRef-Element-Commercial.
 * Please see LICENSE files in the repository root for full details.
 */

package io.element.android.x.config

/**
 * Configuration for automatic login.
 * 
 * To use auto-login, set [enabled] to true and provide your credentials below.
 * 
 * IMPORTANT: Replace these values with your actual credentials before building.
 */
object AutoLoginConfig {
    /**
     * Set to true to enable automatic login on app startup.
     * Set to false to disable auto-login and use the normal login flow.
     */
    const val enabled = false

    /**
     * The Matrix server name (e.g., "chat.doktouri.com" or "matrix.org")
     */
    const val serverName = "chat.doktouri.com"

    /**
     * The access token for authentication
     */
    const val accessToken = "syt_YXlvdWJ0ZXN0_RUwzPppoFGVjqgAOLFUz_2Bs0GT"

    /**
     * The user ID (e.g., "@ayoubtest:chat.doktouri.com")
     */
    const val userId = "@ayoubtest:chat.doktouri.com"

    /**
     * The device ID
     */
    const val deviceId = "LTHHKTCHZR"

    /**
     * Optional refresh token. Set to null if not available.
     */
    const val refreshToken: String = ""

    /**
     * Constructs the homeserver URL from the server name.
     * Defaults to https://{serverName} format.
     */
    fun getHomeserverUrl(): String {
        return if (serverName.startsWith("http://") || serverName.startsWith("https://")) {
            serverName
        } else {
            "https://$serverName"
        }
    }
}

