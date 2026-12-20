package com.ronitmevada.lostisland

import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.*

class IslandRenderer : GLSurfaceView.Renderer {
    @Volatile var moveX = 0f
    @Volatile var moveZ = 0f
    @Volatile var jump = false
    @Volatile var action = false
    @Volatile var found = 0
    @Volatile var health = 100
    @Volatile var defeated = 0
    @Volatile var gameWon = false
    @Volatile var gameOver = false
    @Volatile var sprint = false
    @Volatile var cameraTurn = 0f
    @Volatile var stamina = 100
    @Volatile var coins = 0
    @Volatile var ammo = 30
    @Volatile var reserveAmmo = 120
    @Volatile var score = 0
    @Volatile var weaponDamage = 1
    @Volatile var difficulty = 1
    @Volatile var currentLevel = 1
    @Volatile var graphicsQuality = 1
    private var reloadTimer = 0f
    private var shotCooldown = 0f

    private var playerX = 0f
    private var playerZ = 4f
    private var cameraAngle = 0f
    private var jumpY = 0f
    private var jumpVelocity = 0f
    private var time = 0f
    private var attackCooldown = 0f
    private var hurtCooldown = 0f
    private var portalUnlocked = false
    private var program = 0
    private var position = 0
    private var color = 0
    private var mvpHandle = 0
    private val projection = FloatArray(16)
    private val view = FloatArray(16)
    private val model = FloatArray(16)
    private val vp = FloatArray(16)
    private val mvp = FloatArray(16)
    private lateinit var cube: FloatBuffer
    private lateinit var sphereMesh: FloatBuffer
    private var sphereVertexCount = 0
    private val relics = arrayOf(floatArrayOf(-7f,-7f), floatArrayOf(7f,-9f), floatArrayOf(10f,3f), floatArrayOf(-10f,5f), floatArrayOf(1f,12f), floatArrayOf(-3f,6f), floatArrayOf(6f,-2f), floatArrayOf(-11f,-2f))
    private val taken = BooleanArray(relics.size)
    private val enemyX = floatArrayOf(-9f, 9f, 0f, 12f)
    private val enemyZ = floatArrayOf(1f, 8f, -10f, -7f)
    private val enemyHp = intArrayOf(3, 3, 4, 3)
    private val enemyAttack = FloatArray(enemyHp.size)
    private val healingOrbs = arrayOf(floatArrayOf(-12f,-10f), floatArrayOf(11f,10f), floatArrayOf(0f,7f))
    private val orbTaken = BooleanArray(healingOrbs.size)
    private val treasure = arrayOf(floatArrayOf(-5f,-13f), floatArrayOf(13f,2f), floatArrayOf(-13f,7f))
    private val chestTaken = BooleanArray(treasure.size)
    private var vx = 0
    private var vy = 0
    private var vw = 1
    private var vh = 1

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glClearColor(0.025f, 0.09f, 0.13f, 1f)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        GLES20.glEnable(GLES20.GL_CULL_FACE)
        GLES20.glCullFace(GLES20.GL_BACK)
        val vs = "attribute vec4 aPosition; uniform mat4 uMvp; varying vec3 vPos; void main(){vPos=aPosition.xyz;gl_Position=uMvp*aPosition;}"
        val fs = "precision mediump float; uniform vec4 uColor; varying vec3 vPos; void main(){float light=0.78+0.22*max(0.0,normalize(vec3(-0.45,0.85,0.35)).y);float shade=light*(0.94+0.06*sin(vPos.y*5.0));gl_FragColor=vec4(uColor.rgb*shade,uColor.a);}"
        val v = compile(GLES20.GL_VERTEX_SHADER, vs)
        val f = compile(GLES20.GL_FRAGMENT_SHADER, fs)
        program = GLES20.glCreateProgram()
        GLES20.glAttachShader(program, v)
        GLES20.glAttachShader(program, f)
        GLES20.glLinkProgram(program)
        position = GLES20.glGetAttribLocation(program, "aPosition")
        color = GLES20.glGetUniformLocation(program, "uColor")
        mvpHandle = GLES20.glGetUniformLocation(program, "uMvp")
        val data = vertices()
        cube = ByteBuffer.allocateDirect(data.size * 4).order(ByteOrder.nativeOrder()).asFloatBuffer()
        cube.put(data).position(0)
        val sphereData = sphereVertices(14, 10)
        sphereVertexCount = sphereData.size / 3
        sphereMesh = ByteBuffer.allocateDirect(sphereData.size * 4).order(ByteOrder.nativeOrder()).asFloatBuffer()
        sphereMesh.put(sphereData).position(0)
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        val aspect = 16f / 9f
        if (width.toFloat() / height > aspect) {
            vh = height; vw = (height * aspect).toInt(); vx = (width - vw) / 2; vy = 0
        } else {
            vw = width; vh = (width / aspect).toInt(); vx = 0; vy = (height - vh) / 2
        }
        Matrix.perspectiveM(projection, 0, 62f, aspect, .1f, 150f)
    }

    override fun onDrawFrame(gl: GL10?) {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)
        GLES20.glViewport(vx, vy, vw, vh)
        val dt = .016f
        time += dt
        if (!gameWon && !gameOver) updateGame(dt)
        cameraAngle += cameraTurn * .045f
        cameraTurn = 0f
        val camX = playerX - sin(cameraAngle) * 10.5f
        val camZ = playerZ + cos(cameraAngle) * 10.5f
        Matrix.setLookAtM(view, 0, camX, 6.7f + jumpY*.2f, camZ, playerX, .65f+jumpY*.15f, playerZ, 0f, 1f, 0f)
        Matrix.multiplyMM(vp, 0, projection, 0, view, 0)
        GLES20.glUseProgram(program)
        GLES20.glEnableVertexAttribArray(position)
        cube.position(0)
        GLES20.glVertexAttribPointer(position, 3, GLES20.GL_FLOAT, false, 12, cube)

        // Ocean, layered shoreline and island terrain.
        box(0f,-1.5f,0f,100f,.5f,100f,.025f,.19f,.27f)
        box(0f,-.65f,0f,88f,.8f,88f,.65f,.48f,.29f)
        box(0f,-.18f,0f,80f,.25f,80f,.18f,.34f,.22f)
        box(0f,-.02f,0f,72f,.12f,72f,.25f,.43f,.24f)
        // Sand paths and stone stepping sections.
        for (i in -7..7) box(i*1.05f,.055f, i*1.65f,1.05f,.08f,1.35f,.66f,.55f,.37f)
        for (i in 0..9) {
            val waveZ = -17f + i*3.7f
            box(-17.4f,.02f,waveZ,.35f,.045f,2.4f,.83f,.75f,.52f)
            box(17.4f,.02f,waveZ,.35f,.045f,2.4f,.83f,.75f,.52f)
        }
        // Distant forest belt expands the playable world beyond the central ruins.
        val forestCount = when (graphicsQuality) { 0 -> 24; 2 -> 84; else -> 54 }
        for (i in 0 until forestCount) {
            val a = i * 2.399f
            val radius = 22f + (i % 5) * 2.8f
            val tx = cos(a) * radius
            val tz = sin(a) * radius
            box(tx,1.05f,tz,.42f,2.1f,.42f,.25f,.13f,.065f)
            sphere(tx,2.35f,tz,1.35f,1.55f,1.35f,.055f,.22f,.105f)
            sphere(tx+.35f,3.0f,tz-.18f,.9f,1.0f,.9f,.08f,.30f,.13f)
        }
        // Jungle canopy and trunks.
        val trees = arrayOf(floatArrayOf(-12f,-11f),floatArrayOf(-8f,-14f),floatArrayOf(12f,-12f),floatArrayOf(15f,-5f),floatArrayOf(-14f,1f),floatArrayOf(-13f,11f),floatArrayOf(13f,13f),floatArrayOf(7f,15f),floatArrayOf(-4f,15f),floatArrayOf(16f,5f),floatArrayOf(-16f,-5f),floatArrayOf(4f,-15f),floatArrayOf(-10f,8f),floatArrayOf(10f,-2f),floatArrayOf(4f,9f))
        for (i in trees.indices) {
            val t = trees[i]
            val h = 1.6f + (i%3)*.35f
            box(t[0],h*.55f,t[1],.38f,h,.38f,.29f,.15f,.075f)
            sphere(t[0],h+0.35f,t[1],1.0f,1.05f,1.0f,.075f,.27f,.12f)
            sphere(t[0]+.32f,h+.82f,t[1]-.18f,.68f,.72f,.68f,.12f,.37f,.16f)
            sphere(t[0]-.32f,h+.45f,t[1]+.22f,.58f,.62f,.58f,.09f,.32f,.14f)
        }
        // Ancient temple, pillars and glowing entrance.
        box(0f,.7f,-13f,7.4f,1.2f,2.5f,.43f,.39f,.31f)
        for (x in floatArrayOf(-2.7f,-.9f,.9f,2.7f)) {
            box(x,2.15f,-13f,.52f,3.1f,.58f,.58f,.52f,.4f)
            box(x,3.75f,-13f,.72f,.2f,.78f,.68f,.59f,.4f)
        }
        box(0f,3.85f,-13f,7.8f,.45f,1.8f,.48f,.43f,.33f)
        box(0f,1.3f,-11.68f,1.1f,1.5f,.08f,.08f,.55f,.64f)
        // Rocks, ferns and relic pedestals.
        val rocks = arrayOf(floatArrayOf(-7f,2f),floatArrayOf(8f,7f),floatArrayOf(-5f,10f),floatArrayOf(10f,-4f),floatArrayOf(-10f,-7f),floatArrayOf(5f,5f),floatArrayOf(-3f,-11f))
        for (i in rocks.indices) {
            val r = rocks[i]
            sphere(r[0],.42f,r[1],.72f+(i%2)*.18f,.48f,.62f,.34f,.36f,.34f)
            sphere(r[0]+.45f,.35f,r[1]+.25f,.34f,.34f,.36f,.29f,.32f,.29f)
        }
        for (i in relics.indices) if (!taken[i]) {
            val bob = .18f * sin(time*2.6f+i)
            val glow = .78f + .22f*sin(time*4f+i)
            box(relics[i][0],.35f,relics[i][1],.8f,.35f,.8f,.35f,.31f,.22f)
            sphere(relics[i][0],.8f+bob,relics[i][1],.24f,.48f,.24f,glow,.68f,.12f)
            sphere(relics[i][0],1.2f+bob,relics[i][1],.12f,.2f,.12f,1f,.93f,.52f)
        }
        // Healing orbs restore health when collected.
        for (i in healingOrbs.indices) if (!orbTaken[i]) {
            val bob = .16f * sin(time*3f+i)
            sphere(healingOrbs[i][0],.45f+bob,healingOrbs[i][1],.28f,.28f,.28f,.12f,.95f,.42f)
            box(healingOrbs[i][0],.45f+bob,healingOrbs[i][1],.72f,.08f,.08f,.85f,1f,.75f)
        }
        // Treasure chests reward exploration with coins.
        for (i in treasure.indices) if (!chestTaken[i]) {
            box(treasure[i][0],.38f,treasure[i][1],.95f,.68f,.72f,.38f,.16f,.055f)
            box(treasure[i][0],.75f,treasure[i][1],1f,.14f,.76f,.72f,.48f,.12f)
            box(treasure[i][0],.65f,treasure[i][1]-.39f,.16f,.24f,.08f,.95f,.78f,.25f)
        }
        // Hostile island guardians.
        for (i in enemyHp.indices) if (enemyHp[i] > 0) {
            val bob = .06f*sin(time*5f+i)
            box(enemyX[i],.58f+bob,enemyZ[i],.78f,1.05f,.65f,.35f,.16f,.12f)
            sphere(enemyX[i],1.35f+bob,enemyZ[i],.34f,.34f,.34f,.20f,.09f,.075f)
            box(enemyX[i]-.16f,1.43f+bob,enemyZ[i]-.29f,.09f,.09f,.06f,1f,.35f,.08f)
            box(enemyX[i]+.16f,1.43f+bob,enemyZ[i]-.29f,.09f,.09f,.06f,1f,.35f,.08f)
            box(enemyX[i]-.48f,.55f+bob,enemyZ[i],.2f,.65f,.24f,.28f,.12f,.09f)
            box(enemyX[i]+.48f,.55f+bob,enemyZ[i],.2f,.65f,.24f,.28f,.12f,.09f)
        }
        // Exit portal activates after all relics are collected.
        if (portalUnlocked) {
            val pulse = .85f + .15f*sin(time*4f)
            box(0f,1.55f,15f,2.8f,3.2f,.3f,.12f,.65f*pulse,.82f*pulse)
            box(0f,1.55f,15.18f,1.8f,2.35f,.12f,.04f,.12f,.22f)
            box(0f,3.25f,15f,3.2f,.25f,.5f,.25f,.78f,.9f)
        } else {
            box(0f,.5f,15f,2.4f,1f,.7f,.32f,.31f,.27f)
        }
        // Player model with animated legs and a weapon.
        val stride = if (abs(moveX)+abs(moveZ)>.15f) sin(time*12f)*.12f else 0f
        box(playerX,.75f+jumpY,playerZ,.62f,.95f,.43f,.10f,.29f,.72f)
        box(playerX,1.43f+jumpY,playerZ,.48f,.48f,.48f,.78f,.57f,.4f)
        box(playerX-.39f,.72f+jumpY+stride,playerZ,.2f,.7f,.22f,.08f,.2f,.56f)
        box(playerX+.39f,.72f+jumpY-stride,playerZ,.2f,.7f,.22f,.08f,.2f,.56f)
        box(playerX-.16f,.18f+jumpY+stride,playerZ,.22f,.4f,.24f,.13f,.13f,.16f)
        box(playerX+.16f,.18f+jumpY-stride,playerZ,.22f,.4f,.24f,.13f,.13f,.16f)
        box(playerX+.42f,1f+jumpY,playerZ-.18f,.12f,.62f,.12f,.64f,.66f,.69f)
        box(playerX+.58f,.95f+jumpY,playerZ-.55f,.18f,.18f,.92f,.12f,.14f,.16f)
        box(playerX+.58f,.84f+jumpY,playerZ-.62f,.22f,.12f,.28f,.08f,.09f,.10f)
        GLES20.glDisableVertexAttribArray(position)
    }

    private fun updateGame(dt: Float) {
        attackCooldown = max(0f, attackCooldown-dt)
        shotCooldown = max(0f, shotCooldown-dt)
        hurtCooldown = max(0f, hurtCooldown-dt)
        if (reloadTimer > 0f) {
            reloadTimer -= dt
            if (reloadTimer <= 0f) { val load = min(30-ammo, reserveAmmo); ammo += load; reserveAmmo -= load }
        }
        val running = sprint && stamina > 0 && (abs(moveX)+abs(moveZ) > .08f)
        val speed = if (running) .16f else .105f
        playerX = (playerX + moveX * speed).coerceIn(-40f,40f)
        playerZ = (playerZ - moveZ * speed).coerceIn(-40f,40f)
        stamina = if (running) (stamina-1).coerceAtLeast(0) else (stamina+1).coerceAtMost(100)
        if (jump && jumpY <= .01f) jumpVelocity = .24f
        jump = false
        jumpY += jumpVelocity
        jumpVelocity -= .012f
        if (jumpY < 0f) { jumpY = 0f; jumpVelocity = 0f }

        if (action) {
            var hitEnemy = false
            if (shotCooldown <= 0f && reloadTimer <= 0f) {
                if (ammo > 0) {
                    ammo--
                    shotCooldown = .22f
                    for (i in enemyHp.indices) if (enemyHp[i] > 0) {
                        val dx = enemyX[i]-playerX
                        val dz = enemyZ[i]-playerZ
                        val distance2 = dx*dx+dz*dz
                        val distance = sqrt(distance2)
                        val facingX = sin(cameraAngle)
                        val facingZ = -cos(cameraAngle)
                        val dot = if (distance > .001f) (dx*facingX + dz*facingZ)/distance else 1f
                        if (distance2 < 400f && dot > .12f) {
                            enemyHp[i] = (enemyHp[i]-weaponDamage).coerceAtLeast(0)
                            hitEnemy = true
                            score += 100
                            if (enemyHp[i] <= 0) { defeated++; score += 350; coins += 10 }
                            break
                        }
                    }
                } else if (reserveAmmo > 0) reloadTimer = 1.5f
            }
            if (!hitEnemy) {
                for (i in relics.indices) if (!taken[i]) {
                    val dx = playerX-relics[i][0]
                    val dz = playerZ-relics[i][1]
                    if (dx*dx+dz*dz < 5f) { taken[i]=true; found++ }
                }
                for (i in healingOrbs.indices) if (!orbTaken[i]) {
                    val dx = playerX-healingOrbs[i][0]; val dz = playerZ-healingOrbs[i][1]
                    if (dx*dx+dz*dz < 4f) { orbTaken[i]=true; health=(health+25).coerceAtMost(100) }
                }
                for (i in treasure.indices) if (!chestTaken[i]) {
                    val dx = playerX-treasure[i][0]; val dz = playerZ-treasure[i][1]
                    if (dx*dx+dz*dz < 4f) { chestTaken[i]=true; coins += 25 }
                }
                if (found == relics.size && defeated == enemyHp.size) portalUnlocked = true
                if (portalUnlocked && playerZ > 12f && abs(playerX)<2.2f) gameWon = true
            }
            action = false
        }

        for (i in enemyHp.indices) if (enemyHp[i] > 0) {
            val dx = playerX-enemyX[i]
            val dz = playerZ-enemyZ[i]
            val distance = sqrt(dx*dx+dz*dz)
            if (distance > 1.45f && distance < 13f) {
                enemyX[i] += dx/distance*.025f
                enemyZ[i] += dz/distance*.025f
            }
            enemyAttack[i] = max(0f,enemyAttack[i]-dt)
            if (distance < 1.45f && enemyAttack[i] <= 0f && hurtCooldown <= 0f) {
                val damage = when (difficulty) { 0 -> 4; 2 -> 13; else -> 8 }
                health = (health-damage).coerceAtLeast(0)
                enemyAttack[i] = 1.1f
                hurtCooldown = .5f
                if (health <= 0) gameOver = true
            }
        }
    }


    fun resetGame(level: Int, savedDamage: Int, selectedDifficulty: Int) {
        currentLevel = level.coerceIn(1, 3)
        difficulty = selectedDifficulty.coerceIn(0, 2)
        weaponDamage = savedDamage.coerceIn(1, 4)
        playerX = 0f; playerZ = 4f; cameraAngle = 0f; jumpY = 0f; jumpVelocity = 0f
        found = 0; defeated = 0; health = 100; stamina = 100; coins = 0
        ammo = 30; reserveAmmo = 120; score = 0
        gameWon = false; gameOver = false; portalUnlocked = false
        attackCooldown = 0f; shotCooldown = 0f; hurtCooldown = 0f; reloadTimer = 0f
        for (i in taken.indices) taken[i] = false
        for (i in orbTaken.indices) orbTaken[i] = false
        for (i in chestTaken.indices) chestTaken[i] = false
        val scale = 1f + (currentLevel - 1) * .25f
        for (i in enemyHp.indices) {
            enemyHp[i] = (3 * scale).toInt().coerceAtLeast(2)
            enemyAttack[i] = 0f
        }
    }

    private fun sphere(x: Float, y: Float, z: Float, sx: Float, sy: Float, sz: Float, r: Float, g: Float, b: Float) {
        Matrix.setIdentityM(model, 0)
        Matrix.translateM(model, 0, x, y, z)
        Matrix.scaleM(model, 0, sx, sy, sz)
        Matrix.multiplyMM(mvp, 0, vp, 0, model, 0)
        GLES20.glUniformMatrix4fv(mvpHandle, 1, false, mvp, 0)
        GLES20.glUniform4f(color, r, g, b, 1f)
        sphereMesh.position(0)
        GLES20.glVertexAttribPointer(position, 3, GLES20.GL_FLOAT, false, 12, sphereMesh)
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, sphereVertexCount)
        cube.position(0)
        GLES20.glVertexAttribPointer(position, 3, GLES20.GL_FLOAT, false, 12, cube)
    }

    private fun sphereVertices(longitudes: Int, latitudes: Int): FloatArray {
        val data = ArrayList<Float>()
        fun point(lat: Int, lon: Int): FloatArray {
            val a = Math.PI * lat / latitudes
            val b = 2.0 * Math.PI * lon / longitudes
            return floatArrayOf(
                (sin(a) * cos(b)).toFloat(),
                cos(a).toFloat(),
                (sin(a) * sin(b)).toFloat()
            )
        }
        fun add(p: FloatArray) { data.add(p[0]); data.add(p[1]); data.add(p[2]) }
        for (lat in 0 until latitudes) for (lon in 0 until longitudes) {
            val p1 = point(lat, lon)
            val p2 = point(lat + 1, lon)
            val p3 = point(lat + 1, lon + 1)
            val p4 = point(lat, lon + 1)
            add(p1); add(p3); add(p2)
            add(p1); add(p4); add(p3)
        }
        return data.toFloatArray()
    }

    private fun box(x:Float,y:Float,z:Float,sx:Float,sy:Float,sz:Float,r:Float,g:Float,b:Float) {
        Matrix.setIdentityM(model,0)
        Matrix.translateM(model,0,x,y,z)
        Matrix.scaleM(model,0,sx,sy,sz)
        Matrix.multiplyMM(mvp,0,vp,0,model,0)
        GLES20.glUniformMatrix4fv(mvpHandle,1,false,mvp,0)
        GLES20.glUniform4f(color,r,g,b,1f)
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES,0,36)
    }

    private fun compile(type:Int, source:String):Int {
        val shader=GLES20.glCreateShader(type)
        GLES20.glShaderSource(shader,source)
        GLES20.glCompileShader(shader)
        return shader
    }

    private fun vertices()=floatArrayOf(
        -.5f,-.5f,.5f,.5f,-.5f,.5f,.5f,.5f,.5f, -.5f,-.5f,.5f,.5f,.5f,.5f,-.5f,.5f,.5f,
        .5f,-.5f,-.5f,-.5f,-.5f,-.5f,-.5f,.5f,-.5f, .5f,-.5f,-.5f,-.5f,.5f,-.5f,.5f,.5f,-.5f,
        -.5f,-.5f,-.5f,-.5f,-.5f,.5f,-.5f,.5f,.5f, -.5f,-.5f,-.5f,-.5f,.5f,.5f,-.5f,.5f,-.5f,
        .5f,-.5f,.5f,.5f,-.5f,-.5f,.5f,.5f,-.5f, .5f,-.5f,.5f,.5f,.5f,-.5f,.5f,.5f,.5f,
        -.5f,.5f,.5f,.5f,.5f,.5f,.5f,.5f,-.5f, -.5f,.5f,.5f,.5f,.5f,-.5f,-.5f,.5f,-.5f,
        -.5f,-.5f,-.5f,.5f,-.5f,-.5f,.5f,-.5f,.5f, -.5f,-.5f,-.5f,.5f,-.5f,.5f,-.5f,-.5f,.5f
    )
}
