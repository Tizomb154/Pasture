package com.farm.cattlemanager.core.media

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color

object TestBitmap {
    fun create(width: Int, height: Int): Bitmap {
        return Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).also {
            Canvas(it).drawColor(Color.GREEN)
        }
    }

    fun createWithColor(width: Int, height: Int, color: Int): Bitmap {
        return Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).also {
            Canvas(it).drawColor(color)
        }
    }
}
