package com.ronitmevada.lostisland

import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.sin

class IslandRenderer : GLSurfaceView.Renderer {
    @Volatile var moveX = 0f
    @Volatile var moveZ = 0f
    @Volatile var jump = false
    @Volatile var action = false
    @Volatile var found = 0
    private var playerX = 0f
    private var playerZ = 0f
    private var jumpY = 0f
    private var jumpVelocity = 0f
    private var time = 0f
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
    private val relics = arrayOf(floatArrayOf(-7f,-7f), floatArrayOf(7f,-9f), floatArrayOf(10f,3f), floatArrayOf(-10f,5f), floatArrayOf(1f,12f))
    private val taken = BooleanArray(5)
    private var vx = 0
    private var vy = 0
    private var vw = 1
    private var vh = 1

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glClearColor(0.03f, 0.12f, 0.17f, 1f)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        val vs = "attribute vec4 aPosition; uniform mat4 uMvp; void main(){gl_Position=uMvp*aPosition;}"
        val fs = "precision mediump float; uniform vec4 uColor; void main(){gl_FragColor=uColor;}"
        val v = compile(GLES20.GL_VERTEX_SHADER, vs)
        val f = compile(GLES20.GL_FRAGMENT_SHADER, fs)
        program = GLES20.glCreateProgram()
        GLES20.glAttachShader(program, v)
        GLES20.glAttachShader(program, f)
        GLES20.glLinkProgram(program)
        position = GLES20.glGetAttribLocation(program, "aPosition")
        color = GLES20.glGetUniformLocation(program, "uColor")
        mvpHandle = GLES20.glGetUniformLocation(program, "uMvp")
        cube = ByteBuffer.allocateDirect(vertices().size * 4).order(ByteOrder.nativeOrder()).asFloatBuffer()
        cube.put(vertices()).position(0)
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        val aspect = 16f / 9f
        if (width.toFloat() / height > aspect) {
            vh = height; vw = (height * aspect).toInt(); vx = (width - vw) / 2; vy = 0
        } else {
            vw = width; vh = (width / aspect).toInt(); vx = 0; vy = (height - vh) / 2
        }
        Matrix.perspectiveM(projection, 0, 58f, aspect, .1f, 120f)
    }

    override fun onDrawFrame(gl: GL10?) {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)
        GLES20.glViewport(vx, vy, vw, vh)
        time += .016f
        playerX = (playerX + moveX * .12f).coerceIn(-16f, 16f)
        playerZ = (playerZ - moveZ * .12f).coerceIn(-16f, 16f)
        if (jump && jumpY <= .01f) jumpVelocity = .24f
        jump = false
        jumpY += jumpVelocity
        jumpVelocity -= .012f
        if (jumpY < 0f) { jumpY = 0f; jumpVelocity = 0f }
        if (action) {
            for (i in relics.indices) if (!taken[i]) {
                val dx = playerX - relics[i][0]
                val dz = playerZ - relics[i][1]
                if (dx*dx + dz*dz < 5f) { taken[i] = true; found++ }
            }
            action = false
        }
        Matrix.setLookAtM(view, 0, playerX, 5.4f, playerZ + 8.8f, playerX, .5f, playerZ - 1.5f, 0f, 1f, 0f)
        Matrix.multiplyMM(vp, 0, projection, 0, view, 0)
        GLES20.glUseProgram(program)
        GLES20.glEnableVertexAttribArray(position)
        cube.position(0)
        GLES20.glVertexAttribPointer(position, 3, GLES20.GL_FLOAT, false, 12, cube)

        box(0f,-1f,0f,54f,.3f,54f, .08f,.37f,.55f)
        box(0f,-.35f,0f,39f,.5f,39f, .72f,.61f,.38f)
        box(0f,-.02f,0f,31f,.15f,31f, .23f,.43f,.22f)
        for (i in -5..5) box(i*1.1f,.08f,i*2f,1.1f,.09f,1.4f,.48f,.44f,.34f)
        val trees = arrayOf(floatArrayOf(-12f,-11f),floatArrayOf(-8f,-14f),floatArrayOf(12f,-12f),floatArrayOf(15f,-5f),floatArrayOf(-14f,1f),floatArrayOf(-13f,11f),floatArrayOf(13f,13f),floatArrayOf(7f,15f),floatArrayOf(-4f,15f),floatArrayOf(16f,5f),floatArrayOf(-16f,-5f),floatArrayOf(4f,-15f))
        for (t in trees) {
            box(t[0],1f,t[1],.5f,2f,.5f,.32f,.18f,.09f)
            box(t[0],2.35f,t[1],1.6f,1.4f,1.6f,.10f,.34f,.15f)
            box(t[0]+.3f,2.7f,t[1]-.2f,1f,1f,1f,.16f,.43f,.18f)
        }
        box(0f,.7f,-13f,6.8f,1.2f,2f,.52f,.48f,.39f)
        for (x in floatArrayOf(-2.5f,-.85f,.85f,2.5f)) box(x,2.1f,-13f,.5f,3f,.5f,.65f,.59f,.46f)
        box(0f,3.75f,-13f,7.2f,.4f,1.5f,.57f,.52f,.4f)
        val rocks = arrayOf(floatArrayOf(-7f,2f),floatArrayOf(8f,7f),floatArrayOf(-5f,10f),floatArrayOf(10f,-4f),floatArrayOf(-10f,-7f))
        for (r in rocks) box(r[0],.45f,r[1],1.2f,.8f,1f,.37f,.39f,.37f)
        for (i in relics.indices) if (!taken[i]) {
            val bob = .15f * sin(time*2f+i)
            box(relics[i][0],.65f+bob,relics[i][1],.42f,.7f,.42f,1f,.73f,.12f)
            box(relics[i][0],1.05f+bob,relics[i][1],.14f,.3f,.14f,1f,.92f,.48f)
        }
        box(playerX,.75f+jumpY,playerZ,.6f,.9f,.42f,.13f,.29f,.72f)
        box(playerX,1.4f+jumpY,playerZ,.45f,.45f,.45f,.76f,.54f,.37f)
        box(playerX-.38f,.72f+jumpY,playerZ,.2f,.7f,.22f,.1f,.21f,.55f)
        box(playerX+.38f,.72f+jumpY,playerZ,.2f,.7f,.22f,.1f,.21f,.55f)
        box(playerX-.16f,.18f+jumpY,playerZ,.2f,.4f,.23f,.15f,.15f,.17f)
        box(playerX+.16f,.18f+jumpY,playerZ,.2f,.4f,.23f,.15f,.15f,.17f)
        GLES20.glDisableVertexAttribArray(position)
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
        val shader = GLES20.glCreateShader(type)
        GLES20.glShaderSource(shader,source)
        GLES20.glCompileShader(shader)
        return shader
    }

    private fun vertices() = floatArrayOf(
        -.5f,-.5f,.5f, .5f,-.5f,.5f, .5f,.5f,.5f, -.5f,-.5f,.5f, .5f,.5f,.5f, -.5f,.5f,.5f,
        .5f,-.5f,-.5f, -.5f,-.5f,-.5f, -.5f,.5f,-.5f, .5f,-.5f,-.5f, -.5f,.5f,-.5f, .5f,.5f,-.5f,
        -.5f,-.5f,-.5f, -.5f,-.5f,.5f, -.5f,.5f,.5f, -.5f,-.5f,-.5f, -.5f,.5f,.5f, -.5f,.5f,-.5f,
        .5f,-.5f,.5f, .5f,-.5f,-.5f, .5f,.5f,-.5f, .5f,-.5f,.5f, .5f,.5f,-.5f, .5f,.5f,.5f,
        -.5f,.5f,.5f, .5f,.5f,.5f, .5f,.5f,-.5f, -.5f,.5f,.5f, .5f,.5f,-.5f, -.5f,.5f,-.5f,
        -.5f,-.5f,-.5f, .5f,-.5f,-.5f, .5f,-.5f,.5f, -.5f,-.5f,-.5f, .5f,-.5f,.5f, -.5f,-.5f,.5f
    )
}
