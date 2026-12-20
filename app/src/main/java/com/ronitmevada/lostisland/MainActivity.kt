package com.ronitmevada.lostisland

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.opengl.GLSurfaceView
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import kotlin.math.min

class MainActivity : Activity() {
    private lateinit var root: FrameLayout
    private lateinit var surface: GameSurface
    private lateinit var hud: TextView
    private lateinit var controls: ControlsView
    private lateinit var menuLayer: LinearLayout
    private var gameFinishedOverlay = false
    private var selectedLevel = 1
    private var difficulty = 1
    private var graphicsQuality = 1
    private var upgradeDamage = 1
    private val prefs by lazy { getSharedPreferences("lost_island_profile", MODE_PRIVATE) }
    private val handler = Handler(Looper.getMainLooper())

    private val refreshHud = object : Runnable {
        override fun run() {
            if (!::surface.isInitialized) return
            val game = surface.renderer
            if (surface.visibility == View.VISIBLE) {
                hud.text = "HP ${game.health}%     STAMINA ${game.stamina}%     SCORE ${game.score}\n" +
                    "AMMO ${game.ammo}/${game.reserveAmmo}     RELICS ${game.found}/8     GUARDIANS ${game.defeated}/4"
                if ((game.gameOver || game.gameWon) && !gameFinishedOverlay) showEndScreen(game.gameWon)
            }
            handler.postDelayed(this, 250)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_FULLSCREEN or
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
            View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION)
        selectedLevel = prefs.getInt("level", 1)
        difficulty = prefs.getInt("difficulty", 1)
        graphicsQuality = prefs.getInt("quality", 1)
        upgradeDamage = prefs.getInt("damage", 1)
        root = FrameLayout(this)
        surface = GameSurface(this)
        surface.visibility = View.GONE
        hud = TextView(this).apply {
            textSize = 14f
            setTextColor(Color.WHITE)
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            gravity = Gravity.CENTER
            setPadding(18, 12, 18, 12)
            background = panel()
            visibility = View.GONE
        }
        controls = ControlsView(this) { x, z, jump, fire, sprint, turn ->
            surface.queueEvent {
                surface.renderer.moveX = x
                surface.renderer.moveZ = z
                if (jump) surface.renderer.jump = true
                if (fire) surface.renderer.action = true
                surface.renderer.sprint = sprint
                surface.renderer.cameraTurn = turn
            }
        }
        controls.visibility = View.GONE
        root.addView(surface, FrameLayout.LayoutParams(-1, -1))
        root.addView(hud, FrameLayout.LayoutParams(-2, -2, Gravity.TOP or Gravity.CENTER_HORIZONTAL))
        root.addView(controls, FrameLayout.LayoutParams(-1, -1))
        setContentView(root)
        showHome()
        handler.post(refreshHud)
    }

    private fun showHome() {
        showMenu("LOST ISLAND", "OPERATION: LAST LIGHT\nA cinematic survival shooter adventure", listOf(
            "PLAY CAMPAIGN" to { showStory() },
            "STORY / BRIEFING" to { showStory() },
            "LEVEL SELECT" to { showLevels() },
            "WEAPON UPGRADES" to { showUpgrades() },
            "LEADERBOARD" to { showLeaderboard() },
            "SETTINGS" to { showSettings() }
        ), "v0.3  •  OFFLINE SURVIVAL CAMPAIGN")
    }

    private fun showStory() {
        showMenu("THE LAST SIGNAL", "STORY BRIEFING",
            listOf(
                "BEGIN MISSION" to { showLevels() },
                "BACK TO BASE" to { showHome() }
            ),
            "A research expedition vanished beyond the island chain. Your rescue aircraft was forced down during a violent storm. The island's old defence network has awakened, and hostile guardians patrol the ruins.\n\nRecover the eight signal relics, eliminate the four guardians, search abandoned supply caches and activate the extraction gate. Your radio is damaged. Your ammunition is limited. The jungle is not safe.")
    }

    private fun showLevels() {
        showMenu("SELECT OPERATION", "Three missions. Increasing threat. One way out.",
            listOf(
                "01  •  THE OUTER SHORE  •  RECRUIT" to { selectedLevel = 1; startGame() },
                "02  •  THE FORGOTTEN RUINS  •  VETERAN" to { selectedLevel = 2; startGame() },
                "03  •  THE DEEP JUNGLE  •  ELITE" to { selectedLevel = 3; startGame() },
                "BACK" to { showHome() }
            ), "Mission progress and best score are stored on this device.")
    }

    private fun showSettings() {
        val difficultyName = listOf("EASY", "NORMAL", "HARD")[difficulty]
        val qualityName = listOf("PERFORMANCE", "HIGH", "ULTRA")[graphicsQuality]
        showMenu("FIELD SETTINGS", "Tune the mission for your device",
            listOf(
                "DIFFICULTY: $difficultyName  •  CHANGE" to {
                    difficulty = (difficulty + 1) % 3
                    prefs.edit().putInt("difficulty", difficulty).apply()
                    showSettings()
                },
                "GRAPHICS: $qualityName  •  CHANGE" to {
                    graphicsQuality = (graphicsQuality + 1) % 3
                    prefs.edit().putInt("quality", graphicsQuality).apply()
                    surface.queueEvent { surface.renderer.graphicsQuality = graphicsQuality }
                    showSettings()
                },
                "BACK TO BASE" to { showHome() }
            ), "Difficulty changes incoming damage and enemy durability. Graphics presets adjust world detail and rendering workload. Use Performance on older phones.")
    }

    private fun showUpgrades() {
        val damage = prefs.getInt("damage", 1)
        val credits = prefs.getInt("credits", 0)
        val cost = damage * 250
        showMenu("ARMOURY", "FIELD CREDITS: $credits\nRIFLE DAMAGE LEVEL: $damage / 4",
            listOf(
                if (damage < 4) "UPGRADE RIFLE  •  $cost CREDITS" to {
                    val current = prefs.getInt("credits", 0)
                    if (current >= cost) {
                        prefs.edit().putInt("credits", current - cost).putInt("damage", damage + 1).apply()
                        upgradeDamage = damage + 1
                        Toast.makeText(this, "Rifle upgraded", Toast.LENGTH_SHORT).show()
                    } else Toast.makeText(this, "Not enough field credits. Complete missions to earn credits.", Toast.LENGTH_LONG).show()
                    showUpgrades()
                } else "RIFLE FULLY UPGRADED" to { showUpgrades() },
                "BACK TO BASE" to { showHome() }
            ), "Permanent upgrade: increase damage dealt per shot. Earn credits by completing missions and defeating guardians. Upgrades are saved locally.")
    }

    private fun showLeaderboard() {
        val best = prefs.getInt("best_score", 0)
        val last = prefs.getInt("last_score", 0)
        val missions = prefs.getInt("missions", 0)
        showMenu("FIELD RECORDS", "LOCAL LEADERBOARD\n\nBEST SCORE     $best\nLAST MISSION     $last\nMISSIONS COMPLETED     $missions\nRIFLE LEVEL     ${prefs.getInt("damage", 1)} / 4",
            listOf("BACK TO BASE" to { showHome() }), "Scores are stored locally on this device. Online multiplayer rankings are not connected.")
    }

    private fun startGame() {
        gameFinishedOverlay = false
        surface.queueEvent {
            surface.renderer.graphicsQuality = graphicsQuality
            surface.renderer.resetGame(selectedLevel, upgradeDamage, difficulty)
        }
        surface.visibility = View.VISIBLE
        hud.visibility = View.VISIBLE
        controls.visibility = View.VISIBLE
        clearMenu()
    }

    private fun showEndScreen(won: Boolean) {
        gameFinishedOverlay = true
        val score = surface.renderer.score + if (won) 1000 else 0
        val best = maxOf(prefs.getInt("best_score", 0), score)
        val creditsEarned = if (won) 300 + surface.renderer.defeated * 50 else surface.renderer.defeated * 20
        prefs.edit()
            .putInt("best_score", best)
            .putInt("last_score", score)
            .putInt("credits", prefs.getInt("credits", 0) + creditsEarned)
            .putInt("missions", prefs.getInt("missions", 0) + if (won) 1 else 0)
            .apply()
        val title = if (won) "MISSION COMPLETE" else "MISSION FAILED"
        val description = if (won) "Extraction successful.\nSCORE: $score\nCREDITS EARNED: $creditsEarned" else "You were lost in the jungle.\nSCORE: $score\nGUARDIANS DEFEATED: ${surface.renderer.defeated}\nCREDITS EARNED: $creditsEarned"
        showMenu(title, description, listOf(
            "REDEPLOY" to { startGame() },
            "RETURN TO MAIN MENU" to {
                surface.visibility = View.GONE
                hud.visibility = View.GONE
                controls.visibility = View.GONE
                gameFinishedOverlay = false
                showHome()
            }
        ), if (won) "THE ISLAND WILL REMEMBER." else "REGROUP. UPGRADE. TRY AGAIN.")
    }

    private fun showMenu(title: String, subtitle: String, actions: List<Pair<String, () -> Unit>>, footer: String) {
        surface.visibility = View.GONE
        hud.visibility = View.GONE
        controls.visibility = View.GONE
        clearMenu()
        menuLayer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(26, 28, 26, 24)
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(5, 18, 25), Color.rgb(14, 39, 47), Color.rgb(20, 29, 31)))
        }
        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(12, 20, 12, 20)
        }
        val eyebrow = label("SURVIVAL PROTOCOL  /  ISLAND SECTOR 07", 11, Color.rgb(126, 198, 177), true)
        content.addView(eyebrow)
        val heading = label(title, 34, Color.WHITE, true)
        heading.gravity = Gravity.CENTER
        content.addView(heading)
        val line = label(subtitle, 16, Color.rgb(211, 224, 222), false)
        line.gravity = Gravity.CENTER
        line.setPadding(8, 16, 8, 26)
        content.addView(line)
        actions.forEachIndexed { index, pair ->
            val button = Button(this).apply {
                text = pair.first
                isAllCaps = false
                textSize = 15f
                typeface = Typeface.create("sans-serif", Typeface.BOLD)
                setTextColor(Color.WHITE)
                background = GradientDrawable().apply {
                    cornerRadius = 12f
                    setColor(if (index == 0) Color.rgb(24, 111, 102) else Color.rgb(38, 59, 64))
                    setStroke(1, Color.rgb(88, 139, 131))
                }
                setPadding(16, 12, 16, 12)
                setOnClickListener { pair.second() }
            }
            val lp = LinearLayout.LayoutParams(-1, 58)
            lp.setMargins(4, 6, 4, 6)
            content.addView(button, lp)
        }
        val foot = label(footer, 12, Color.rgb(139, 165, 162), false)
        foot.gravity = Gravity.CENTER
        foot.setPadding(8, 20, 8, 4)
        content.addView(foot)
        scroll.addView(content)
        menuLayer.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(menuLayer, FrameLayout.LayoutParams(-1, -1))
    }

    private fun label(text: String, size: Int, color: Int, bold: Boolean): TextView =
        TextView(this).apply {
            this.text = text
            textSize = size.toFloat()
            setTextColor(color)
            typeface = Typeface.create("sans-serif", if (bold) Typeface.BOLD else Typeface.NORMAL)
            gravity = Gravity.CENTER
        }

    private fun panel() = GradientDrawable().apply {
        cornerRadius = 14f
        setColor(0xcc10252a.toInt())
        setStroke(1, 0xff66817d.toInt())
    }

    private fun clearMenu() {
        if (::menuLayer.isInitialized) root.removeView(menuLayer)
    }

    override fun onPause() {
        handler.removeCallbacks(refreshHud)
        super.onPause()
        if (::surface.isInitialized) surface.onPause()
    }

    override fun onResume() {
        super.onResume()
        if (::surface.isInitialized) surface.onResume()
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

private class ControlsView(
    context: android.content.Context,
    private val input: (Float, Float, Boolean, Boolean, Boolean, Float) -> Unit
) : View(context) {
    private var stick = false
    private var cameraDrag = false
    private var sprinting = false
    private var sx = 0f
    private var sy = 0f
    private var dx = 0f
    private var dy = 0f
    private var lastCameraX = 0f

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
        canvas.drawCircle(left + gw - 100f, height - 105f, 48f, p)
        p.color = if (sprinting) 0xffe6a23c.toInt() else 0x8879d6b3.toInt()
        canvas.drawCircle(left + gw - 285f, height - 105f, 39f, p)
        p.color = 0x8879b8e8.toInt()
        canvas.drawCircle(left + gw - 205f, height - 82f, 34f, p)
        p.color = Color.WHITE
        p.textSize = 13f
        p.textAlign = android.graphics.Paint.Align.CENTER
        canvas.drawText("FIRE", left + gw - 100f, height - 99f, p)
        canvas.drawText("SPRINT", left + gw - 285f, height - 99f, p)
        canvas.drawText("JUMP", left + gw - 205f, height - 76f, p)
        p.textSize = 11f
        canvas.drawText("DRAG TO AIM", left + gw * .60f, height - 24f, p)
    }

    override fun onTouchEvent(e: MotionEvent): Boolean {
        val gw = min(width.toFloat(), height * 16f / 9f)
        val left = (width - gw) / 2f
        val x = e.x - left
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                when {
                    x in 0f..(gw * .45f) -> {
                        stick = true
                        sx = left + 105f
                        sy = height - 110f
                        updateStick(e.x, e.y)
                    }
                    x > gw - 155f -> input(0f, 0f, false, true, sprinting, 0f)
                    x in (gw - 330f)..(gw - 235f) -> {
                        sprinting = !sprinting
                        input(0f, 0f, false, false, sprinting, 0f)
                    }
                    x in (gw - 235f)..(gw - 175f) -> input(0f, 0f, true, false, sprinting, 0f)
                    x > gw * .48f -> {
                        cameraDrag = true
                        lastCameraX = e.x
                    }
                    else -> input(0f, 0f, true, false, sprinting, 0f)
                }
                invalidate()
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                if (stick) updateStick(e.x, e.y)
                if (cameraDrag) {
                    val turn = (e.x - lastCameraX) / 45f
                    lastCameraX = e.x
                    input(0f, 0f, false, false, sprinting, turn)
                }
                invalidate()
                return true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                stick = false
                cameraDrag = false
                dx = 0f
                dy = 0f
                input(0f, 0f, false, false, sprinting, 0f)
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
