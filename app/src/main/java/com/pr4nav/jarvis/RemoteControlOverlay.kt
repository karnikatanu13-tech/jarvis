package com.pr4nav.jarvis
import android.accessibilityservice.AccessibilityService
import android.animation.ValueAnimator
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.view.animation.DecelerateInterpolator
import kotlin.math.hypot

class RemoteControlOverlay(private val service: AccessibilityService) : View(service) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var cursorX = 0f
    private var cursorY = 0f
    private var targetX = 0f
    private var targetY = 0f
    private var cursorVisible = false
    private var pulse = 0f
    private var scrollProgress = 0f
    private var scrollDown = true
    private var animator: ValueAnimator? = null
    private var pulseAnimator: ValueAnimator? = null

    init {
        setLayerType(View.LAYER_TYPE_SOFTWARE, null)
        paint.strokeWidth = 3f
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (!cursorVisible) return
        val p = pulse
        paint.style = Paint.Style.FILL
        paint.alpha = 210
        paint.setShadowLayer(14f, 0f, 3f, 0xAA000000.toInt())
        paint.color = 0xFFF5F7FF.toInt()
        canvas.drawCircle(cursorX, cursorY, 11f, paint)
        paint.clearShadowLayer()
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 3f
        paint.alpha = (230 * (1f - p)).toInt().coerceIn(0,230)
        paint.color = 0xFF63E6FF.toInt()
        canvas.drawCircle(cursorX, cursorY, 14f + 28f * p, paint)
        if (scrollProgress > 0f) drawScroll(canvas)
    }

    private fun drawScroll(canvas: Canvas) {
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 5f
        paint.alpha = (220 * scrollProgress).toInt()
        paint.color = 0xFF63E6FF.toInt()
        val dir = if (scrollDown) 1 else -1
        val startY = cursorY - dir * 35f
        val endY = cursorY + dir * 55f * scrollProgress
        canvas.drawLine(cursorX, startY, cursorX, endY, paint)
        val path = Path()
        path.moveTo(cursorX - 12f, endY - dir * 12f)
        path.lineTo(cursorX, endY)
        path.lineTo(cursorX + 12f, endY - dir * 12f)
        canvas.drawPath(path, paint)
    }

    private fun animateTo(x: Float, y: Float, duration: Long) {
        targetX = x; targetY = y
        animator?.cancel()
        val sx = cursorX
        val sy = cursorY
        animator = ValueAnimator.ofFloat(0f, 1f).apply {
            this.duration = duration
            interpolator = DecelerateInterpolator()
            addUpdateListener {
                val t = it.animatedValue as Float
                cursorX = sx + (targetX - sx) * t
                cursorY = sy + (targetY - sy) * t
                invalidate()
            }
            start()
        }
    }
    fun showTap(x: Float, y: Float) {
        if (!cursorVisible) {
            cursorX = x; cursorY = y
            cursorVisible = true
        }
        animateTo(x, y, 220)
        pulseAnimator?.cancel()
        pulseAnimator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 360
            addUpdateListener {
                pulse = it.animatedValue as Float
                invalidate()
            }
            start()
        }
        postDelayed({ cursorVisible = false; invalidate() }, 650)
    }

    fun showScroll(x: Float, y: Float, down: Boolean) {
        if (!cursorVisible) {
            cursorX = x; cursorY = y
            cursorVisible = true
        }
        scrollDown = down
        animateTo(x, y, 180)
        ValueAnimator.ofFloat(0f, 1f, 0f).apply {
            duration = 650
            addUpdateListener {
                scrollProgress = it.animatedValue as Float
                invalidate()
            }
            start()
        }
        postDelayed({ cursorVisible = false; scrollProgress = 0f; invalidate() }, 750)
    }

    fun detach() {
        animator?.cancel()
        pulseAnimator?.cancel()
        try { (service.getSystemService(WindowManager::class.java)).removeView(this) } catch (_: Exception) {}
    }

    companion object {
        fun attach(service: AccessibilityService): RemoteControlOverlay {
            val view = RemoteControlOverlay(service)
            val wm = service.getSystemService(WindowManager::class.java)
            val params = WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                android.graphics.PixelFormat.TRANSLUCENT
            ).apply { gravity = Gravity.TOP or Gravity.START }
            wm.addView(view, params)
            return view
        }
    }
}
