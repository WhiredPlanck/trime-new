/*
 * SPDX-FileCopyrightText: 2015 - 2026 Rime community
 *
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package com.osfans.trime.data.theme

import android.graphics.drawable.Drawable
import android.view.View

/**
 * Keeps a decorated background sized to its view's measured bounds.
 *
 * Resolution is deferred until layout so image-backed theme values are not
 * decoded at full source resolution before the target size is known.
 */
class SizedBackground(
    private val view: View,
    private val create: (width: Int, height: Int) -> Drawable?,
) {
    private var lastWidth = -1
    private var lastHeight = -1
    private var released = false

    private val layoutListener =
        View.OnLayoutChangeListener { _, left, top, right, bottom, _, _, _, _ ->
            val width = right - left
            val height = bottom - top
            if (!released && width > 0 && height > 0 && (width != lastWidth || height != lastHeight)) {
                apply(width, height)
            }
        }

    init {
        view.addOnLayoutChangeListener(layoutListener)
    }

    /** Re-resolves the background for the current scheme and view size. */
    fun refresh() {
        released = false
        val width = view.width
        val height = view.height
        if (width > 0 && height > 0) apply(width, height)
    }

    /** Detaches the background so its bitmap can be reclaimed while hidden. */
    fun release() {
        released = true
        lastWidth = view.width
        lastHeight = view.height
        view.background = null
    }

    private fun apply(width: Int, height: Int) {
        lastWidth = width
        lastHeight = height
        view.background = create(width, height)
    }
}

fun ThemeScope.decorBackground(
    view: View,
    colorKey: String,
    borderColorKey: String? = null,
    borderPx: Int = 0,
    cornerRadius: Float = 0f,
    alpha: Int = 255,
): SizedBackground = SizedBackground(view) { width, height ->
    decorDrawable(
        colorKey = colorKey,
        borderColorKey = borderColorKey,
        borderPx = borderPx,
        cornerRadius = cornerRadius,
        alpha = alpha,
        targetWidth = width,
        targetHeight = height,
    )
}
