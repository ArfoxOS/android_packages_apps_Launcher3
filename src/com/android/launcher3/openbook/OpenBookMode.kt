/*
 * Copyright (C) 2026 The ArfoxOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.launcher3.openbook

import android.content.Context
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import com.android.launcher3.Flags
import com.android.launcher3.R
import java.util.concurrent.atomic.AtomicBoolean

/** Tracks whether Arfox Desktop Mode (or the static desktop_form_factor overlay) is active. */
object OpenBookMode {
    private val initialized = AtomicBoolean(false)
    private val enabled = AtomicBoolean(false)

    @JvmStatic
    fun isEnabled(context: Context): Boolean {
        ensureInit(context)
        val isLargeScreen = context.resources.configuration.smallestScreenWidthDp >= 600
        return (isLargeScreen && enabled.get()) ||
            context.resources.getBoolean(R.bool.desktop_form_factor)
    }

    @JvmStatic
    fun isAllAppsSurface(context: Context): Boolean = Flags.allAppsSurface() || isEnabled(context)

    @JvmStatic
    fun isAllAppsSurfaceNoContext(): Boolean = Flags.allAppsSurface() || enabled.get()

    private fun ensureInit(context: Context) {
        if (!initialized.compareAndSet(false, true)) return
        val appContext = context.applicationContext ?: context
        val resolver = appContext.contentResolver
        val update = {
            enabled.set(
                Settings.Global.getInt(resolver, Settings.Global.ARFOX_DESKTOP_MODE, 0) != 0
            )
        }
        update()
        resolver.registerContentObserver(
            Settings.Global.getUriFor(Settings.Global.ARFOX_DESKTOP_MODE),
            false,
            object : ContentObserver(Handler(Looper.getMainLooper())) {
                override fun onChange(selfChange: Boolean) {
                    update()
                }
            },
        )
    }
}
