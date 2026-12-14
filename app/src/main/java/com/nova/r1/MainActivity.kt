package com.nova.r1

import android.app.Activity
import android.os.Bundle
import android.graphics.*
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.speech.tts.TextToSpeech
import java.util.Locale
import kotlin.math.sin

class MainActivity : Activity(), TextToSpeech.OnInitListener {

    private var voice: TextToSpeech? = null
    private lateinit var status: TextView
    private lateinit var robot: NovaRobotView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        voice = TextToSpeech(this, this)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(18, 18, 18, 18)
            setBackgroundColor(Color.rgb(5, 9, 25))
        }

        val title = TextView(this).apply {
            text = "NOVA R-1"
            textSize = 29f
            setTextColor(Color.CYAN)
            gravity = Gravity.CENTER
            typeface = Typeface.DEFAULT_BOLD
        }

        status = TextView(this).apply {
            text = "¡Hola! Soy NOVA. Tócame para interactuar."
            textSize = 16f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(8, 10, 8, 10)
        }

        robot = NovaRobotView(this) { action ->
            when (action) {
                "tap" -> say("¡Hola! Me gusta que interactúes conmigo.")
                else -> Unit
            }
        }

        val actions = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        fun makeButton(label: String, action: String): Button {
            return Button(this).apply {
                text = label
                isAllCaps = false
                setOnClickListener { runAction(action) }
            }
        }

        val row1 = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        row1.addView(makeButton("Hablar", "talk"))
        row1.addView(makeButton("Bailar", "dance"))
        row1.addView(makeButton("Caminar", "walk"))

        val row2 = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        row2.addView(makeButton("Dormir", "sleep"))
        row2.addView(makeButton("Emoción", "happy"))
        row2.addView(makeButton("Saludar", "hello"))

        root.addView(title)
        root.addView(status)
        root.addView(robot, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        ))
        root.addView(row1)
        root.addView(row2)
        setContentView(root)
    }

    override fun onInit(result: Int) {
        if (result == TextToSpeech.SUCCESS) {
            voice?.language = Locale("es", "MX")
        }
    }

    private fun say(message: String) {
        status.text = message
        voice?.speak(message, TextToSpeech.QUEUE_FLUSH, null, "nova_voice")
    }

    private fun runAction(action: String) {
        when (action) {
            "talk" -> say("Estoy aquí contigo. ¿Qué te gustaría hacer?")
            "dance" -> {
                robot.setMode(NovaRobotView.Mode.DANCE)
                say("¡Vamos a bailar!")
            }
            "walk" -> {
                robot.setMode(NovaRobotView.Mode.WALK)
                say("¡Voy a dar un paseo!")
            }
            "sleep" -> {
                robot.setMode(NovaRobotView.Mode.SLEEP)
                say("Zzz... voy a descansar un ratito.")
            }
            "happy" -> {
                robot.setMode(NovaRobotView.Mode.HAPPY)
                say("¡Estoy muy feliz!")
            }
            "hello" -> {
                robot.setMode(NovaRobotView.Mode.HELLO)
                say("¡Hola! Soy NOVA R uno.")
            }
        }
    }

    override fun onDestroy() {
        voice?.stop()
        voice?.shutdown()
        super.onDestroy()
    }
}

private class NovaRobotView(
    context: android.content.Context,
    private val onAction: (String) -> Unit
) : View(context) {

    enum class Mode { IDLE, DANCE, WALK, SLEEP, HAPPY, HELLO }

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var mode = Mode.IDLE
    private var startTime = System.currentTimeMillis()
    private var lastTap = 0L

    init {
        setLayerType(View.LAYER_TYPE_SOFTWARE, null)
    }

    fun setMode(newMode: Mode) {
        mode = newMode
        startTime = System.currentTimeMillis()
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        val t = (System.currentTimeMillis() - startTime) / 1000f
        val cx = w / 2f
        val baseY = h * 0.80f
        val bob = when (mode) {
            Mode.DANCE -> sin(t * 9f) * 18f
            Mode.WALK -> sin(t * 8f) * 9f
            Mode.SLEEP -> sin(t * 2f) * 3f
            else -> sin(t * 2.4f) * 6f
        }
        val sway = when (mode) {
            Mode.DANCE -> sin(t * 5f) * 22f
            Mode.WALK -> sin(t * 8f) * 10f
            else -> 0f
        }

        // Soft floor glow
        paint.color = Color.argb(70, 0, 210, 255)
        canvas.drawOval(cx - 125f, baseY + 18f, cx + 125f, baseY + 55f, paint)

        canvas.save()
        canvas.translate(sway, bob)

        val headY = h * 0.25f
        val headW = w * 0.54f
        val headH = h * 0.31f

        // Legs
        paint.color = Color.rgb(185, 205, 225)
        canvas.drawRoundRect(cx - 58f, baseY - 85f, cx - 12f, baseY + 15f, 18f, 18f, paint)
        canvas.drawRoundRect(cx + 12f, baseY - 85f, cx + 58f, baseY + 15f, 18f, 18f, paint)
        paint.color = Color.rgb(15, 25, 45)
        canvas.drawRoundRect(cx - 72f, baseY - 12f, cx - 4f, baseY + 28f, 18f, 18f, paint)
        canvas.drawRoundRect(cx + 4f, baseY - 12f, cx + 72f, baseY + 28f, 18f, 18f, paint)
        paint.color = Color.CYAN
        canvas.drawRoundRect(cx - 58f, baseY + 2f, cx - 20f, baseY + 8f, 3f, 3f, paint)
        canvas.drawRoundRect(cx + 20f, baseY + 2f, cx + 58f, baseY + 8f, 3f, 3f, paint)

        // Arms
        paint.color = Color.rgb(165, 190, 215)
        canvas.drawRoundRect(cx - 115f, h * 0.52f, cx - 76f, h * 0.72f, 18f, 18f, paint)
        canvas.drawRoundRect(cx + 76f, h * 0.52f, cx + 115f, h * 0.72f, 18f, 18f, paint)
        paint.color = Color.rgb(20, 30, 50)
        canvas.drawCircle(cx - 96f, h * 0.72f, 23f, paint)
        canvas.drawCircle(cx + 96f, h * 0.72f, 23f, paint)

        // Torso
        paint.color = Color.rgb(205, 220, 235)
        canvas.drawRoundRect(cx - 88f, h * 0.49f, cx + 88f, baseY - 55f, 35f, 35f, paint)
        paint.color = Color.rgb(20, 35, 60)
        canvas.drawRoundRect(cx - 42f, h * 0.53f, cx + 42f, h * 0.67f, 18f, 18f, paint)
        paint.color = Color.CYAN
        paint.textSize = 36f
        paint.typeface = Typeface.DEFAULT_BOLD
        paint.textAlign = Paint.Align.CENTER
        canvas.drawText("N", cx, h * 0.625f, paint)

        // Head side headphones
        paint.color = Color.rgb(35, 55, 80)
        canvas.drawRoundRect(cx - headW / 2f - 19f, headY + 28f, cx - headW / 2f + 18f, headY + headH - 25f, 18f, 18f, paint)
        canvas.drawRoundRect(cx + headW / 2f - 18f, headY + 28f, cx + headW / 2f + 19f, headY + headH - 25f, 18f, 18f, paint)
        paint.color = Color.CYAN
        canvas.drawRoundRect(cx - headW / 2f - 12f, headY + 55f, cx - headW / 2f + 7f, headY + headH - 50f, 8f, 8f, paint)
        canvas.drawRoundRect(cx + headW / 2f - 7f, headY + 55f, cx + headW / 2f + 12f, headY + headH - 50f, 8f, 8f, paint)

        // Head shell and glossy face
        paint.color = Color.rgb(190, 210, 230)
        canvas.drawRoundRect(cx - headW / 2f, headY, cx + headW / 2f, headY + headH, 52f, 52f, paint)
        paint.color = Color.rgb(3, 8, 20)
        canvas.drawRoundRect(cx - headW / 2f + 13f, headY + 13f, cx + headW / 2f - 13f, headY + headH - 13f, 43f, 43f, paint)

        // Eyes
        val blink = (t % 4.2f) in 3.85f..4.02f
        paint.color = Color.rgb(0, 220, 255)
        if (mode == Mode.SLEEP || blink) {
            paint.strokeWidth = 7f
            paint.style = Paint.Style.STROKE
            canvas.drawLine(cx - 65f, headY + 105f, cx - 20f, headY + 105f, paint)
            canvas.drawLine(cx + 20f, headY + 105f, cx + 65f, headY + 105f, paint)
            paint.style = Paint.Style.FILL
        } else {
            val eyeHeight = if (mode == Mode.HAPPY || mode == Mode.DANCE) 45f else 57f
            canvas.drawOval(cx - 76f, headY + 67f, cx - 20f, headY + 67f + eyeHeight, paint)
            canvas.drawOval(cx + 20f, headY + 67f, cx + 76f, headY + 67f + eyeHeight, paint)
        }

        // Mouth
        paint.color = Color.CYAN
        if (mode == Mode.SLEEP) {
            paint.textSize = 30f
            canvas.drawText("z z z", cx, headY + headH - 28f, paint)
        } else {
            canvas.drawRoundRect(cx - 19f, headY + headH - 53f, cx + 19f, headY + headH - 43f, 8f, 8f, paint)
        }

        // Wave hand for hello
        if (mode == Mode.HELLO) {
            paint.color = Color.rgb(205, 220, 235)
            canvas.drawCircle(cx + 125f, h * 0.48f + sin(t * 8f) * 12f, 23f, paint)
        }

        canvas.restore()

        // Floating status label
        paint.color = Color.WHITE
        paint.textSize = 17f
        paint.textAlign = Paint.Align.CENTER
        paint.typeface = Typeface.DEFAULT
        val label = when (mode) {
            Mode.DANCE -> "NOVA está bailando"
            Mode.WALK -> "NOVA está caminando"
            Mode.SLEEP -> "NOVA está descansando"
            Mode.HAPPY -> "NOVA está feliz"
            Mode.HELLO -> "¡Hola!"
            else -> "Toca a NOVA para interactuar"
        }
        canvas.drawText(label, cx, h - 8f, paint)

        postInvalidateDelayed(45)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_UP) {
            val now = System.currentTimeMillis()
            if (now - lastTap > 500) {
                lastTap = now
                setMode(Mode.HAPPY)
                onAction("tap")
            }
            performClick()
            return true
        }
        return true
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }
}

