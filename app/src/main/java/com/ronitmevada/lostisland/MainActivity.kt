package com.ronitmevada.lostisland

import android.app.Activity
import android.opengl.GLSurfaceView
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.widget.FrameLayout
import android.widget.TextView
import kotlin.math.min

class MainActivity : Activity() {
    private lateinit var surface: GameSurface
    private lateinit var hud: TextView
    private lateinit var controls: ControlsView
    private val handler = Handler(Looper.getMainLooper())
    private val refreshHud = object : Runnable {
        override fun run() {
            if (!::surface.isInitialized || !::hud.isInitialized) return
            val game = surface.renderer
            val objective = when {
                game.gameWon -> "ISLAND ESCAPED!  •  YOU WIN"
                game.gameOver -> "YOU WERE DEFEATED  •  RESTART THE GAME"
                game.found >= 8 && game.defeated >= 4 -> "Reach the glowing portal at the north beach"
                else -> "Collect 8 relics • Defeat 4 guardians • Find treasure and healing orbs"
            }
            hud.text = "LOST ISLAND  •  HP ${game.health}%  •  STAMINA ${game.stamina}%  •  GOLD ${game.coins}\nRELICS ${game.found}/8  •  GUARDIANS ${game.defeated}/4\n$objective"
            handler.postDelayed(this, 350)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_FULLSCREEN or
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
            View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION)
        surface = GameSurface(this)
        val root = FrameLayout(this)
        root.addView(surface)
        hud = TextView(this).apply {
            text = "LOST ISLAND  •  HP 100%  •  RELICS 0/5  •  GUARDIANS 0/3\nExplore the island, fight guardians and escape."
            textSize = 13f
            setTextColor(0xffffffff.toInt())
            setPadding(22, 14, 22, 14)
            setBackgroundColor(0xcc10252a.toInt())
            gravity = Gravity.CENTER
        }
        root.addView(hud, FrameLayout.LayoutParams(-2, -2, Gravity.TOP or Gravity.CENTER_HORIZONTAL))
        controls = ControlsView(this) { x, z, jump, action, sprint, cameraTurn ->
            surface.queueEvent {
                surface.renderer.moveX = x
                surface.renderer.moveZ = z
                if (jump) surface.renderer.jump = true
                if (action) surface.renderer.action = true\n                surface.renderer.sprint = sprint\n                surface.renderer.cameraTurn = cameraTurn
            }
        }
        root.addView(controls)
        setContentView(root)
        handler.post(refreshHud)
    }

    override fun onPause() {
        handler.removeCallbacks(refreshHud)
        super.onPause()
        surface.onPause()
    }

    override fun onResume() {
        super.onResume()
        surface.onResume()
        handler.post(refreshHud)
    }

    override fun onDestroy() {
        handler.removeCallbacks(refreshHud)
        super.onDestroy()
    }
}

private class GameSurface(context: android.content.Context) : GLSurfaceView(context) {
    val renderer = IslandRenderer()
    init {
        setEGLContextClientVersion(2)
        setRenderer(renderer)
        renderMode = RENDERMODE_CONTINUOUSLY
        preserveEGLContextOnPause = true
    }
}

private class ControlsView(context: android.content.Context, private val input: (Float, Float, Boolean, Boolean, Boolean, Float) -> Unit) :
    View(context) {
    private var stick = false
    private var sx = 0f
    private var sy = 0f
    private var dx = 0f
    private var dy = 0f

    override fun onDraw(canvas: android.graphics.Canvas) {
        val p = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
        val gw = min(width.toFloat(), height * 16f / 9f)
        val left = (width - gw) / 2f
        val baseX = left + 105f
        val baseY = height - 110f
        p.color = 0x665fffff
        canvas.drawCircle(baseX, baseY, 64f, p)
        p.color = 0xbbffffff.toInt()
        canvas.drawCircle(baseX + dx * 38f, baseY + dy * 38f, 26f, p)
        p.color = 0x8879d6b3.toInt()
        canvas.drawCircle(left + gw - 100f, height - 105f, 47f, p)
        p.color = if (sprinting) 0xffe6a23c.toInt() else 0x8879d6b3.toInt()\n        canvas.drawCircle(left + gw - 285f, height - 105f, 39f, p)\n        p.color = 0x8879b8e8.toInt()\n        canvas.drawCircle(left + gw - 205f, height - 82f, 34f, p)
        p.color = android.graphics.Color.WHITE
        p.textSize = 13f
        p.textAlign = android.graphics.Paint.Align.CENTER
        canvas.drawText("ATTACK / USE", left + gw - 100f, height - 99f, p)
        canvas.drawText("SPRINT", left + gw - 285f, height - 99f, p)\n        canvas.drawText("JUMP", left + gw - 205f, height - 76f, p)\n        p.textSize = 11f\n        canvas.drawText("DRAG TO LOOK", left + gw * .60f, height - 24f, p)
    }

    override fun onTouchEvent(e: MotionEvent): Boolean {
        val gw = min(width.toFloat(), height * 16f / 9f)
        val left = (width - gw) / 2f
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                val x = e.x - left
                if (x in 0f..(gw * .45f)) {
                    stick = true
                    sx = left + 105f
                    sy = height - 110f
                    updateStick(e.x, e.y)
                } else if (x > gw - 155f) input(0f, 0f, false, true)
                else input(0f, 0f, true, false)
                invalidate()
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                if (stick) updateStick(e.x, e.y)\n                if (cameraDrag) { val turn = (e.x-lastCameraX)/45f; lastCameraX=e.x; input(0f,0f,false,false,sprinting,turn) }
                invalidate()
                return true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                stick = false
                dx = 0f
                dy = 0f
                input(0f, 0f, false, false, false, 0f)
                invalidate()
                return true
            }
        }
        return true
    }

    private fun updateStick(x: Float, y: Float) {
        dx = ((x - sx) / 58f).coerceIn(-1f, 1f)
        dy = ((y - sy) / 58f).coerceIn(-1f, 1f)
        input(dx, dy, false, false, sprinting, 0f)
    }
}
