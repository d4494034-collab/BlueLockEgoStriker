package com.example.bluelock

import android.app.Activity
import android.content.Context
import android.os.Bundle
import android.view.View
import android.view.MotionEvent
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Color
import android.graphics.RectF
import android.graphics.Typeface
import kotlin.math.*

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
            View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
        setContentView(EgoGameView(this))
    }
}

private data class PlayerCard(val name: String, val role: String, val speed: Float, val power: Float, val color: Int, val skill: String)

private class EgoGameView(context: Context) : View(context) {
    private val cards = listOf(
        PlayerCard("ISAGI", "VISION", 4.5f, 8.0f, Color.rgb(40,145,235), "DIRECT SHOT"),
        PlayerCard("RIN", "PRECISION", 4.0f, 9.8f, Color.rgb(35,190,150), "CURVE SHOT"),
        PlayerCard("SHIDOU", "INSTINCT", 4.7f, 10f, Color.rgb(220,65,115), "DRAGON DRIVE"),
        PlayerCard("NAGI", "TRAPPING", 3.9f, 9.2f, Color.LTGRAY, "TRAP CONTROL"),
        PlayerCard("BACHIRA", "DRIBBLE", 5.2f, 8.0f, Color.rgb(245,190,40), "MONSTER DRIBBLE"),
        PlayerCard("BAROU", "KING", 4.0f, 10f, Color.rgb(190,45,45), "KING SHOT"),
        PlayerCard("CHIGIRI", "SPEED", 6.0f, 8.1f, Color.rgb(235,95,145), "RED PANTHER"),
        PlayerCard("SAE", "PLAYMAKER", 4.6f, 9.1f, Color.rgb(170,95,210), "MAGIC PASS"),
        PlayerCard("KUNIGAMI", "POWER", 3.8f, 9.9f, Color.rgb(235,125,45), "LEFT CANNON"),
        PlayerCard("REO", "COPY", 4.5f, 8.5f, Color.rgb(145,95,210), "COPY PLAY"),
        PlayerCard("KARASU", "TACTICIAN", 4.4f, 8.2f, Color.rgb(65,75,110), "FEATHER TOUCH"),
        PlayerCard("YUKIMIYA", "1V1", 4.9f, 8.7f, Color.rgb(65,160,190), "GYRO SHOT"),
        PlayerCard("GAGAMARU", "WILD", 4.4f, 8.8f, Color.rgb(80,170,100), "WILD SAVE"),
        PlayerCard("HIORI", "PASS", 4.6f, 8.0f, Color.rgb(80,145,220), "THREAD PASS"),
        PlayerCard("KURONA", "LINK-UP", 5.1f, 7.8f, Color.rgb(75,115,175), "SPIN LINK"),
        PlayerCard("AIKU", "DEFENDER", 4.0f, 8.3f, Color.rgb(55,130,100), "IRON WALL")
    )
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private var selected = 0
    private var playing = false
    private var ended = false
    private var score = 0
    private var rivalScore = 0
    private var seconds = 90f
    private var px = 260f
    private var py = 250f
    private var bx = 300f
    private var by = 250f
    private var vx = 0f
    private var vy = 0f
    private var ex = 650f
    private var ey = 250f
    private var message = "¡DESPIERTA TU EGO!"
    private var messageTime = 2f
    private var last = System.nanoTime()
    private var joyX = 0f
    private var joyY = 0f
    private var joyActive = false
    private var w = 900f
    private var h = 500f
    private var sx = 1f
    private var sy = 1f
    private val shootRect = RectF(755f, 375f, 865f, 475f)
    private val skillRect = RectF(620f, 390f, 730f, 475f)

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        sx = width / 900f; sy = height / 500f
        canvas.save()
        canvas.scale(sx, sy)
        if (!playing) drawMenu(canvas) else {
            tick()
            drawMatch(canvas)
        }
        canvas.restore()
        postInvalidateDelayed(16)
    }

    private fun text(c: Canvas, s: String, x: Float, y: Float, size: Float, color: Int) {
        p.color = color; p.textSize = size; p.typeface = Typeface.create("sans-serif-condensed", Typeface.BOLD)
        p.textAlign = Paint.Align.CENTER; p.style = Paint.Style.FILL
        c.drawText(s, x, y, p)
    }
    private fun rect(c: Canvas, r: RectF, color: Int, radius: Float = 12f) {
        p.color = color; p.style = Paint.Style.FILL; c.drawRoundRect(r, radius, radius, p)
    }
    private fun drawMenu(c: Canvas) {
        c.drawColor(Color.rgb(5, 10, 29))
        p.color = Color.rgb(13, 35, 78); c.drawCircle(450f, 135f, 180f, p)
        p.color = Color.rgb(0, 110, 175); c.drawCircle(450f, 135f, 125f, p)
        text(c, "BLUE LOCK", 450f, 85f, 56f, Color.WHITE)
        text(c, "EGO STRIKER", 450f, 123f, 25f, Color.rgb(100,220,255))
        text(c, "ELIGE A TU DELANTERO", 450f, 175f, 19f, Color.WHITE)
        cards.forEachIndexed { i, card ->
            val col = i % 4; val row = i / 4
            val x = 125f + col * 215f; val y = 220f + row * 55f
            rect(c, RectF(x-88f,y-21f,x+88f,y+21f), if (i == selected) Color.rgb(0,145,210) else Color.rgb(28,42,70), 10f)
            p.color = card.color; c.drawCircle(x-65f,y,11f,p)
            text(c, card.name, x+8f, y+6f, 17f, Color.WHITE)
        }
        text(c, "TOCA UN JUGADOR PARA SELECCIONARLO", 450f, 407f, 16f, Color.LTGRAY)
        rect(c, RectF(330f,430f,570f,482f), Color.rgb(0,175,135), 16f)
        text(c, "JUGAR PARTIDO", 450f, 463f, 23f, Color.WHITE)
        text(c, "◀   ▶", 450f, 490f, 12f, Color.LTGRAY)
    }
    private fun tick() {
        val now = System.nanoTime()
        val dt = ((now - last) / 1e9).toFloat().coerceIn(0f, .04f)
        last = now
        if (!ended) seconds -= dt
        if (seconds <= 0f) { seconds = 0f; ended = true; message = "FIN DEL PARTIDO" }
        if (messageTime > 0f) messageTime -= dt
        if (!ended) {
            px = (px + joyX * cards[selected].speed * 48f * dt).coerceIn(70f, 830f)
            py = (py + joyY * cards[selected].speed * 48f * dt).coerceIn(85f, 415f)
            val dx = bx - px; val dy = by - py
            if (hypot(dx,dy) < 34f && hypot(vx,vy) < 80f) { bx = px + 25f; by = py + 4f }
            ex += if (bx > ex) 34f*dt else -34f*dt
            ey += (by-ey).coerceIn(-30f*dt,30f*dt)
            ex = ex.coerceIn(550f, 820f); ey = ey.coerceIn(110f,390f)
            bx += vx*dt; by += vy*dt
            vx *= .985f; vy *= .985f
            if (bx > 850f && by in 185f..315f) { score++; resetBall("¡GOOOOL! EGO TOTAL") }
            else if (bx < 50f && by in 185f..315f) { rivalScore++; resetBall("EL RIVAL MARCA") }
            if (bx < 45f || bx > 855f) vx = -vx*.6f
            if (by < 55f || by > 445f) vy = -vy*.6f
        }
    }
    private fun resetBall(msg: String) {
        bx = 450f; by = 250f; vx = 0f; vy = 0f; px = 350f; py = 250f
        message = msg; messageTime = 2.3f
    }
    private fun drawMatch(c: Canvas) {
        c.drawColor(Color.rgb(5,12,27))
        rect(c, RectF(35f,35f,865f,465f), Color.rgb(25,115,72), 12f)
        for (i in 0..9) {
            p.color = if (i%2==0) Color.argb(25,255,255,255) else Color.argb(10,0,0,0)
            c.drawRect(40f+i*82f,40f,122f+i*82f,460f,p)
        }
        p.color = Color.WHITE; p.style = Paint.Style.STROKE; p.strokeWidth = 3f
        c.drawRect(45f,45f,855f,455f,p); c.drawLine(450f,45f,450f,455f,p)
        c.drawCircle(450f,250f,65f,p); c.drawRect(45f,170f,145f,330f,p); c.drawRect(755f,170f,855f,330f,p)
        c.drawRect(5f,190f,45f,310f,p); c.drawRect(855f,190f,895f,310f,p)
        p.style = Paint.Style.FILL
        // Opponent avatar
        drawPlayer(c, ex, ey, Color.rgb(220,65,75), "RIVAL")
        // User avatar and ball
        drawPlayer(c, px, py, cards[selected].color, cards[selected].name)
        p.color = Color.WHITE; c.drawCircle(bx,by,12f,p); p.color = Color.BLACK; c.drawCircle(bx,by,12f,p)
        p.color = Color.WHITE; c.drawCircle(bx-4,by-4,3f,p)
        rect(c, RectF(20f,10f,880f,48f), Color.argb(210,5,12,30), 8f)
        text(c, "${cards[selected].name}  |  ${cards[selected].skill}", 220f, 35f, 18f, Color.WHITE)
        text(c, "$score  -  $rivalScore", 450f, 36f, 23f, Color.rgb(255,220,80))
        text(c, "${seconds.toInt()/60}:${(seconds.toInt()%60).toString().padStart(2,'0')}", 700f, 35f, 20f, Color.WHITE)
        // joystick
        p.color = Color.argb(90,255,255,255); c.drawCircle(120f,385f,65f,p)
        p.color = Color.argb(180,220,240,255); c.drawCircle(120f+joyX*30f,385f+joyY*30f,27f,p)
        rect(c, skillRect, Color.rgb(30,90,180), 18f); text(c,"EGO",675f,440f,21f,Color.WHITE)
        rect(c, shootRect, Color.rgb(190,45,65), 18f); text(c,"TIRO",810f,435f,24f,Color.WHITE)
        if (messageTime > 0f || ended) {
            rect(c, RectF(270f,65f,630f,110f), Color.argb(210,4,12,28), 12f)
            text(c, message, 450f, 95f, 24f, Color.rgb(255,225,90))
        }
        if (ended) {
            rect(c, RectF(260f,160f,640f,350f), Color.argb(235,5,10,28), 20f)
            text(c,"PARTIDO TERMINADO",450f,210f,30f,Color.WHITE)
            text(c,"MARCADOR  $score - $rivalScore",450f,255f,25f,Color.rgb(255,220,80))
            rect(c,RectF(350f,285f,550f,335f),Color.rgb(0,165,130),12f)
            text(c,"VOLVER AL MENU",450f,317f,18f,Color.WHITE)
        }
    }
    private fun drawPlayer(c: Canvas, x: Float, y: Float, color: Int, label: String) {
        p.color = Color.argb(70,0,0,0); c.drawOval(RectF(x-19,y+17,x+19,y+25),p)
        p.color = color; c.drawRoundRect(RectF(x-15,y-13,x+15,y+20),8f,8f,p)
        p.color = Color.rgb(245,205,170); c.drawCircle(x,y-22,12f,p)
        p.color = Color.rgb(30,25,40); c.drawArc(RectF(x-12,y-34,x+12,y-10),180f,180f,false,p)
        text(c,label,x,y+43,10f,Color.WHITE)
    }
    override fun onTouchEvent(e: MotionEvent): Boolean {
        val x = e.x / sx; val y = e.y / sy
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> {
                if (!playing) {
                    if (y in 195f..390f) {
                        val col = ((x-37f)/215f).toInt().coerceIn(0,3)
                        val row = ((y-198f)/55f).toInt().coerceIn(0,3)
                        selected = (row*4+col).coerceIn(0,cards.lastIndex)
                    } else if (y >= 420f) startGame()
                    invalidate(); return true
                }
                if (ended) {
                    if (y in 270f..360f) { playing=false; ended=false; invalidate() }
                    return true
                }
                if (x < 230f && y > 280f) {
                    joyActive = true; updateJoy(x,y)
                } else if (x > 745f && y > 350f) shoot()
                else if (x > 600f && y > 350f) special()
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                if (playing && joyActive) updateJoy(x,y)
                return true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP, MotionEvent.ACTION_CANCEL -> {
                joyActive=false; joyX=0f; joyY=0f; return true
            }
        }
        return true
    }
    private fun updateJoy(x: Float, y: Float) {
        joyX = ((x-120f)/55f).coerceIn(-1f,1f)
        joyY = ((y-385f)/55f).coerceIn(-1f,1f)
    }
    private fun shoot() {
        val dx = 850f-bx; val dy = 250f-by
        val len = hypot(dx,dy).coerceAtLeast(1f)
        val power = 420f + cards[selected].power*45f
        vx = dx/len*power; vy = dy/len*power
        if (hypot(bx-px,by-py)>85f) { vx *= .7f; vy *= .7f }
        message = cards[selected].skill; messageTime=1.5f
    }
    private fun special() {
        val dx = bx-px; val dy = by-py
        if (hypot(dx,dy)<150f) {
            bx=px+28f; by=py
            vx=520f+cards[selected].power*35f; vy=(250f-py)*1.2f
            message = "¡${cards[selected].skill}!"
        } else {
            px = (px+joyX*65f).coerceIn(70f,830f)
            py = (py+joyY*65f).coerceIn(85f,415f)
            message = "¡EGO DESPIERTO!"
        }
        messageTime=1.8f
    }
    private fun startGame() {
        playing=true; ended=false; score=0; rivalScore=0; seconds=90f
        px=260f; py=250f; bx=300f; by=250f; vx=0f; vy=0f; ex=650f; ey=250f
        message="¡DEMUESTRA TU EGO!"; messageTime=2f; last=System.nanoTime()
    }
}
