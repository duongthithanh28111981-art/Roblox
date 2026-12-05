package com.ducthang.shop

import android.graphics.Bitmap
import kotlin.math.sqrt

object AimEngine {
    // Đã đổi thành var để có thể thay đổi khi chọn Game khác
    var TARGET_PACKAGE = "com.garena.ffvn"
    
    var enabled = false
    var smooth = 2.0f 
    var fovRadius = 3000f 
    
    fun processFrame(bmp: Bitmap): Boolean {
        if (!enabled || AimService.instance == null) return false

        val width = bmp.width
        val height = bmp.height
        val cx = width / 2f
        val cy = height / 2f

        var bestX = -1f
        var bestY = -1f
        var bestDist = Float.MAX_VALUE
        val step = 2 

        for (y in 0 until height step step) {
            for (x in 0 until width step step) {
                val pixel = bmp.getPixel(x, y)
                val r = (pixel shr 16) and 0xFF
                val g = (pixel shr 8) and 0xFF
                val b = pixel and 0xFF

                if (r > 150 && g < 100 && b < 100) {
                    val dx = x - cx
                    val dy = y - cy
                    val dist = sqrt(dx * dx + dy * dy)
                    
                    if (dist < fovRadius && dist < bestDist) {
                        bestDist = dist
                        bestX = x.toFloat()
                        bestY = y.toFloat()
                    }
                }
            }
        }

        if (bestX != -1f && bestY != -1f) {
            val targetY = bestY + 65f 
            val dx = (bestX - cx) * smooth
            val dy = (targetY - cy) * smooth
            
            if (dx * dx + dy * dy > 5) {
                AimService.instance?.swipe(cx, cy, cx + dx, cy + dy, 1)
            }
            return true
        }
        return false
    }
}
