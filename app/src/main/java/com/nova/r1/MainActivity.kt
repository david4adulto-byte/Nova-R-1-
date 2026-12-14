package com.nova.r1

import android.app.Activity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.graphics.*
import android.view.Gravity
import android.view.View
import android.view.MotionEvent
import android.widget.*
import android.graphics.drawable.GradientDrawable
import android.speech.tts.TextToSpeech
import java.util.Locale
import kotlin.math.sin
import kotlin.random.Random

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private var tts: TextToSpeech? = null
    private lateinit var robot: NovaRobotView
    private lateinit var statusText: TextView
    private lateinit var speechText: TextView
    private val handler = Handler(Looper.getMainLooper())
    private var voiceReady = false
    private var awake = true

    private val spontaneousMessages = listOf(
        "¡Hola! ¿Qué vamos a hacer hoy?",
        "Estoy explorando un poquito por aquí.",
        "¡Me gusta acompañarte mientras dibujas!",
        "¿Qué tal va tu dibujo?",
        "¡Tengo energía para bailar!",
        "Aquí sigo, atento a lo que necesites.",
        "¡Mira mis movimientos!"
    )

    private val spontaneousTask = object : Runnable {
        override fun run() {
            if (!awake) return
            if (Random.nextInt(100) < 58) {
                val message = spontaneousMessages.random()
                speechText.text = message
                statusText.text = "NOVA tiene algo que decir"
                speakOnly(message)
            }
            handler.postDelayed(this, Random.nextLong(22000L, 36000L))
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(8, 9, 20)
        window.navigationBarColor = Color.rgb(8, 9, 20)
        window.decorView.systemUiVisibility = 0
        tts = TextToSpeech(this, this)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(12), dp(18), dp(12))
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(8, 9, 20), Color.rgb(18, 13, 39), Color.rgb(8, 10, 23))
            )
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val brand = TextView(this).apply {
            text = "NOVA  R-1"
            textSize = 22f
            setTextColor(Color.WHITE)
            typeface = Typeface.create("sans-serif-black", Typeface.BOLD)
            letterSpacing = 0.10f
        }
        val online = TextView(this).apply {
            text = "  ● EN LÍNEA"
            textSize = 10f
            setTextColor(Color.rgb(91, 239, 208))
            letterSpacing = 0.08f
        }
        header.addView(brand)
        header.addView(online)
        root.addView(header, LinearLayout.LayoutParams(-1, dp(42)))

        val subtitle = TextView(this).apply {
            text = "TU COMPAÑERO DIGITAL"
            textSize = 10f
            letterSpacing = 0.18f
            setTextColor(Color.rgb(145, 139, 180))
        }
        root.addView(subtitle, LinearLayout.LayoutParams(-1, dp(22)))

        val hero = FrameLayout(this).apply {
            background = rounded(Color.rgb(17, 17, 37), 28, Color.rgb(68, 53, 112), 1)
            clipToPadding = false
            clipChildren = false
        }
        robot = NovaRobotView(this) { reactToTouch() }
        hero.addView(robot, FrameLayout.LayoutParams(-1, -1))
        val tag = TextView(this).apply {
            text = "NOVA"
            textSize = 10f
            letterSpacing = 0.22f
            setTextColor(Color.rgb(180, 166, 255))
            setPadding(dp(12), dp(7), dp(12), dp(7))
            background = rounded(Color.rgb(35, 29, 68), 30, Color.rgb(105, 83, 190), 1)
        }
        val tagParams = FrameLayout.LayoutParams(-2, -2, Gravity.TOP or Gravity.CENTER_HORIZONTAL)
        tagParams.topMargin = dp(12)
        hero.addView(tag, tagParams)
        root.addView(hero, LinearLayout.LayoutParams(-1, 0, 1f).apply {
            topMargin = dp(12)
            bottomMargin = dp(12)
        })

        val statusCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(12), dp(16), dp(12))
            background = rounded(Color.rgb(21, 20, 43), 20, Color.rgb(55, 48, 91), 1)
        }
        statusText = TextView(this).apply {
            text = "NOVA está despierto"
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
        }
        speechText = TextView(this).apply {
            text = "Tócame para ver cómo reacciono."
            textSize = 12f
            setTextColor(Color.rgb(167, 162, 194))
            setPadding(0, dp(4), 0, 0)
        }
        statusCard.addView(statusText)
        statusCard.addView(speechText)
        root.addView(statusCard, LinearLayout.LayoutParams(-1, -2).apply {
            bottomMargin = dp(12)
        })

        val row1 = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        row1.addView(actionButton("✦  HABLAR", true) {
            say("¡Hola! Soy NOVA. Me alegra estar aquí contigo.", NovaRobotView.Mode.HAPPY)
        }, weightParams())
        row1.addView(actionButton("CAMINAR", false) {
            say("Voy a dar una vuelta.", NovaRobotView.Mode.WALK)
        }, weightParams())
        root.addView(row1, LinearLayout.LayoutParams(-1, dp(50)).apply {
            bottomMargin = dp(8)
        })

        val row2 = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        row2.addView(actionButton("BAILAR", false) {
            say("¡Música, por favor! ¡A bailar!", NovaRobotView.Mode.DANCE)
        }, weightParams())
        row2.addView(actionButton("SALUDAR", false) {
            say("¡Qué gusto verte!", NovaRobotView.Mode.HELLO)
        }, weightParams())
        row2.addView(actionButton("DORMIR", false) {
            say("Me tomaré una pequeña siesta.", NovaRobotView.Mode.SLEEP)
        }, weightParams())
        root.addView(row2, LinearLayout.LayoutParams(-1, dp(50)))

        val footer = TextView(this).apply {
            text = "NOVA R-1  •  PERSONALIDAD Y REACCIONES"
            textSize = 9f
            letterSpacing = 0.12f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(104, 99, 139))
            setPadding(0, dp(10), 0, 0)
        }
        root.addView(footer, LinearLayout.LayoutParams(-1, dp(24)))
        setContentView(root)
    }

    private fun reactToTouch() {
        val reactions = listOf(
            Triple("¡Eso me hizo cosquillas!", "NOVA está contento", NovaRobotView.Mode.HAPPY),
            Triple("¡Oh! No me lo esperaba.", "NOVA está sorprendido", NovaRobotView.Mode.SURPRISED),
            Triple("¿Qué sucede? ¡Te escucho!", "NOVA tiene curiosidad", NovaRobotView.Mode.CURIOUS),
            Triple("¡Hola! Aquí estoy.", "NOVA te saluda", NovaRobotView.Mode.HELLO)
        )
        val reaction = reactions.random()
        statusText.text = reaction.second
        speechText.text = reaction.first
        speakOnly(reaction.first)
    }

    private fun say(message: String, mode: NovaRobotView.Mode) {
        statusText.text = when (mode) {
            NovaRobotView.Mode.WALK -> "NOVA está caminando"
            NovaRobotView.Mode.DANCE -> "¡NOVA está bailando!"
            NovaRobotView.Mode.HELLO -> "NOVA te saluda"
            NovaRobotView.Mode.SLEEP -> "Modo descanso"
            else -> "NOVA te habla"
        }
        speechText.text = message
        robot.setMode(mode)
        speakOnly(message)
    }

    private fun speakOnly(message: String) {
        if (voiceReady) tts?.speak(message, TextToSpeech.QUEUE_FLUSH, null, "nova_${System.currentTimeMillis()}")
    }

    private fun actionButton(label: String, primary: Boolean, action: () -> Unit): TextView {
        return TextView(this).apply {
            text = label
            gravity = Gravity.CENTER
            textSize = 10f
            letterSpacing = 0.04f
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            setTextColor(Color.WHITE)
            background = if (primary)
                rounded(Color.rgb(103, 75, 220), 16, Color.rgb(158, 133, 255), 1)
            else
                rounded(Color.rgb(31, 29, 57), 16, Color.rgb(75, 67, 116), 1)
            setOnClickListener { action() }
        }
    }

    private fun weightParams() = LinearLayout.LayoutParams(0, -1, 1f).apply {
        marginEnd = dp(7)
    }

    private fun rounded(fill: Int, radius: Int, stroke: Int, strokeWidth: Int): GradientDrawable =
        GradientDrawable().apply {
            setColor(fill)
            cornerRadius = dp(radius).toFloat()
            setStroke(dp(strokeWidth), stroke)
        }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts?.setLanguage(Locale("es", "MX"))
            voiceReady = result != TextToSpeech.LANG_MISSING_DATA &&
                result != TextToSpeech.LANG_NOT_SUPPORTED
            if (!voiceReady) statusTextOrNull("La voz en español no está disponible en este teléfono.")
        }
    }

    override fun onResume() {
        super.onResume()
        awake = true
        handler.removeCallbacks(spontaneousTask)
        handler.postDelayed(spontaneousTask, 18000L)
    }

    override fun onPause() {
        awake = false
        handler.removeCallbacks(spontaneousTask)
        super.onPause()
    }

    private fun statusTextOrNull(message: String) {
        if (::speechText.isInitialized) speechText.text = message
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}

class NovaRobotView(
    context: android.content.Context,
    private val onRobotTouch: () -> Unit
) : View(context) {
    enum class Mode { IDLE, WALK, DANCE, HELLO, SLEEP, HAPPY, SURPRISED, CURIOUS, ANGRY }

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val glow = Paint(Paint.ANTI_ALIAS_FLAG)
    private var mode = Mode.IDLE
    private var modeStart = System.currentTimeMillis()
    private var manualUntil = 0L
    private var lastFrame = 0L
    private var positionX = 0f
    private var direction = 1f
    private var autonomousStart = System.currentTimeMillis()

    init {
        isClickable = true
        setLayerType(View.LAYER_TYPE_SOFTWARE, null)
    }

    fun setMode(next: Mode) {
        mode = next
        modeStart = System.currentTimeMillis()
        manualUntil = modeStart + 6500L
        invalidate()
    }

    private fun changeMode(next: Mode, now: Long) {
        if (mode != next) {
            mode = next
            modeStart = now
        }
    }

    private fun updateAutonomousMode(now: Long) {
        if (now < manualUntil) return
        val cycle = ((now - autonomousStart) / 1000L % 30L).toInt()
        val next = when (cycle) {
            in 0..7 -> Mode.WALK
            in 8..10 -> Mode.IDLE
            in 11..13 -> Mode.HELLO
            in 14..19 -> Mode.WALK
            in 20..22 -> Mode.DANCE
            in 23..25 -> Mode.CURIOUS
            else -> Mode.IDLE
        }
        changeMode(next, now)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return

        val now = System.currentTimeMillis()
        val dt = if (lastFrame == 0L) 0.032f else ((now - lastFrame) / 1000f).coerceIn(0f, 0.05f)
        lastFrame = now
        updateAutonomousMode(now)

        val t = (now - modeStart) / 1000f
        val cx = w / 2f
        val scale = (w / 360f).coerceAtMost(h / 500f).coerceAtLeast(0.55f)
        val limit = (w / 2f - 122f * scale).coerceAtLeast(0f)

        if (mode == Mode.WALK) {
            positionX += direction * 72f * dt
            if (positionX > limit) { positionX = limit; direction = -1f }
            if (positionX < -limit) { positionX = -limit; direction = 1f }
        }

        canvas.save()
        canvas.translate(cx + positionX, h * 0.53f)
        canvas.scale(scale, scale)

        glow.shader = RadialGradient(0f, -15f, 190f,
            intArrayOf(0x553F35B9, 0x223B2A91, 0x003B2A91), null, Shader.TileMode.CLAMP)
        canvas.drawCircle(0f, -20f, 190f, glow)
        glow.shader = null
        p.color = 0x553C2B91
        canvas.drawOval(RectF(-100f, 190f, 100f, 218f), p)
        p.color = 0x333F9FFF
        p.style = Paint.Style.STROKE
        p.strokeWidth = 2f
        canvas.drawOval(RectF(-82f, 196f, 82f, 210f), p)
        p.style = Paint.Style.FILL

        val bob = when (mode) {
            Mode.SLEEP -> sin(t * 1.2f) * 2f
            Mode.DANCE -> sin(t * 8f) * 12f
            Mode.WALK -> sin(t * 9f) * 11f
            Mode.HELLO, Mode.SURPRISED -> sin(t * 5f) * 5f
            else -> sin(t * 2.2f) * 4f
        }
        val tilt = when (mode) {
            Mode.DANCE -> sin(t * 4.5f) * 8f
            Mode.CURIOUS -> -7f
            Mode.ANGRY -> 5f
            else -> 0f
        }
        canvas.translate(0f, bob)
        canvas.rotate(tilt)

        // Antena
        p.shader = LinearGradient(-5f, -180f, 8f, -145f,
            Color.rgb(128, 111, 255), Color.rgb(55, 208, 255), Shader.TileMode.CLAMP)
        canvas.drawRoundRect(RectF(-4f, -178f, 4f, -148f), 4f, 4f, p)
        p.shader = null
        glow.color = 0x885F9CFF.toInt()
        canvas.drawCircle(0f, -182f, 12f, glow)
        p.color = Color.rgb(113, 223, 255)
        canvas.drawCircle(0f, -182f, 5f, p)

        // Auriculares
        p.shader = LinearGradient(-95f, -125f, 95f, 100f,
            intArrayOf(Color.rgb(250, 252, 255), Color.rgb(155, 165, 193), Color.rgb(65, 73, 103)),
            floatArrayOf(0f, 0.48f, 1f), Shader.TileMode.CLAMP)
        canvas.drawRoundRect(RectF(-112f, -100f, -75f, -8f), 18f, 18f, p)
        canvas.drawRoundRect(RectF(75f, -100f, 112f, -8f), 18f, 18f, p)
        p.shader = null
        p.color = Color.rgb(74, 83, 121)
        canvas.drawRoundRect(RectF(-105f, -88f, -81f, -20f), 12f, 12f, p)
        canvas.drawRoundRect(RectF(81f, -88f, 105f, -20f), 12f, 12f, p)
        p.color = Color.rgb(118, 104, 255)
        canvas.drawCircle(-93f, -55f, 5f, p)
        canvas.drawCircle(93f, -55f, 5f, p)

        // Cuerpo
        p.shader = LinearGradient(-70f, 35f, 70f, 180f,
            intArrayOf(Color.rgb(247, 249, 255), Color.rgb(174, 184, 211), Color.rgb(76, 87, 121)),
            null, Shader.TileMode.CLAMP)
        canvas.drawRoundRect(RectF(-66f, 28f, 66f, 174f), 38f, 38f, p)
        p.shader = null
        p.color = Color.rgb(37, 43, 69)
        canvas.drawRoundRect(RectF(-37f, 60f, 37f, 126f), 17f, 17f, p)
        p.color = Color.rgb(90, 226, 255)
        canvas.drawCircle(0f, 91f, 8f, p)
        p.color = 0x885AE2FF.toInt()
        canvas.drawCircle(0f, 91f, 15f, p)
        p.color = Color.rgb(218, 226, 255)
        canvas.drawRoundRect(RectF(-22f, 143f, 22f, 149f), 3f, 3f, p)

        // Brazos con movimiento
        val swing = when (mode) {
            Mode.DANCE -> sin(t * 8f) * 38f
            Mode.WALK -> sin(t * 9f) * 30f
            else -> 0f
        }
        p.shader = LinearGradient(-90f, 0f, 90f, 120f,
            intArrayOf(Color.rgb(242, 246, 255), Color.rgb(111, 124, 164)), null, Shader.TileMode.CLAMP)
        canvas.save()
        canvas.rotate(-swing, -62f, 48f)
        canvas.drawRoundRect(RectF(-91f, 36f, -59f, 118f), 16f, 16f, p)
        canvas.drawCircle(-75f, 119f, 17f, p)
        canvas.restore()
        canvas.save()
        canvas.rotate(swing, 62f, 48f)
        canvas.drawRoundRect(RectF(59f, 36f, 91f, 118f), 16f, 16f, p)
        canvas.drawCircle(75f, 119f, 17f, p)
        canvas.restore()
        p.shader = null

        // Piernas
        val step = when (mode) {
            Mode.WALK -> sin(t * 9f) * 28f
            Mode.DANCE -> sin(t * 10f) * 24f
            else -> 0f
        }
        p.shader = LinearGradient(-40f, 145f, 40f, 215f,
            intArrayOf(Color.rgb(222, 229, 247), Color.rgb(87, 99, 139)), null, Shader.TileMode.CLAMP)
        canvas.save()
        canvas.rotate(step, -30f, 165f)
        canvas.drawRoundRect(RectF(-48f, 154f, -14f, 205f), 14f, 14f, p)
        canvas.drawRoundRect(RectF(-57f, 192f, -8f, 218f), 13f, 13f, p)
        canvas.restore()
        canvas.save()
        canvas.rotate(-step, 30f, 165f)
        canvas.drawRoundRect(RectF(14f, 154f, 48f, 205f), 14f, 14f, p)
        canvas.drawRoundRect(RectF(8f, 192f, 57f, 218f), 13f, 13f, p)
        canvas.restore()
        p.shader = null

        // Cabeza y visor
        p.shader = LinearGradient(-100f, -155f, 95f, 45f,
            intArrayOf(Color.rgb(255, 255, 255), Color.rgb(205, 214, 235), Color.rgb(104, 119, 157)),
            floatArrayOf(0f, 0.45f, 1f), Shader.TileMode.CLAMP)
        canvas.drawRoundRect(RectF(-102f, -158f, 102f, 48f), 55f, 55f, p)
        p.shader = null
        p.color = Color.rgb(45, 51, 77)
        canvas.drawRoundRect(RectF(-91f, -147f, 91f, 36f), 47f, 47f, p)
        p.shader = LinearGradient(-75f, -135f, 75f, 35f,
            intArrayOf(Color.rgb(10, 16, 37), Color.rgb(5, 8, 23), Color.rgb(17, 18, 49)),
            null, Shader.TileMode.CLAMP)
        canvas.drawRoundRect(RectF(-83f, -139f, 83f, 28f), 40f, 40f, p)
        p.shader = null
        p.color = 0x33FFFFFF
        p.strokeWidth = 2f
        p.style = Paint.Style.STROKE
        canvas.drawArc(RectF(-68f, -130f, 55f, -65f), 195f, 105f, false, p)
        p.style = Paint.Style.FILL

        // Ojos y expresiones
        val blink = now % 4300L < 150L
        val sleeping = mode == Mode.SLEEP || blink
        val eyeY = -57f
        val eyeH = when (mode) {
            Mode.HAPPY -> 30f
            Mode.SURPRISED -> 34f
            Mode.ANGRY -> 13f
            else -> 25f
        }
        glow.color = 0xAA31CFFF.toInt()
        if (!sleeping) {
            canvas.drawOval(RectF(-58f, eyeY - eyeH - 8f, -8f, eyeY + eyeH + 8f), glow)
            canvas.drawOval(RectF(8f, eyeY - eyeH - 8f, 58f, eyeY + eyeH + 8f), glow)
        }
        if (sleeping) {
            p.color = Color.rgb(79, 204, 255)
            p.strokeWidth = 4f
            p.style = Paint.Style.STROKE
            canvas.drawArc(RectF(-54f, eyeY - 3f, -10f, eyeY + 10f), 0f, 180f, false, p)
            canvas.drawArc(RectF(10f, eyeY - 3f, 54f, eyeY + 10f), 0f, 180f, false, p)
            p.style = Paint.Style.FILL
        } else {
            p.shader = LinearGradient(0f, eyeY - 25f, 0f, eyeY + 25f,
                intArrayOf(Color.rgb(168, 251, 255), Color.rgb(43, 184, 255), Color.rgb(91, 99, 255)),
                null, Shader.TileMode.CLAMP)
            canvas.drawRoundRect(RectF(-51f, eyeY - eyeH, -14f, eyeY + eyeH), 18f, 18f, p)
            canvas.drawRoundRect(RectF(14f, eyeY - eyeH, 51f, eyeY + eyeH), 18f, 18f, p)
            p.shader = null
            p.color = Color.WHITE
            canvas.drawCircle(-35f, eyeY - 9f, 5f, p)
            canvas.drawCircle(30f, eyeY - 9f, 5f, p)
        }

        // Cejas expresivas
        p.color = Color.rgb(75, 210, 255)
        p.strokeWidth = 4f
        p.style = Paint.Style.STROKE
        if (mode == Mode.ANGRY) {
            canvas.drawLine(-54f, -96f, -15f, -86f, p)
            canvas.drawLine(54f, -96f, 15f, -86f, p)
        } else if (mode == Mode.CURIOUS) {
            canvas.drawLine(-52f, -91f, -17f, -95f, p)
            canvas.drawLine(17f, -95f, 52f, -91f, p)
        }
        p.style = Paint.Style.FILL

        // Boca
        p.color = Color.rgb(69, 211, 255)
        p.strokeWidth = 3f
        p.style = Paint.Style.STROKE
        val mouth = Path()
        when (mode) {
            Mode.HAPPY, Mode.HELLO -> {
                mouth.moveTo(-17f, -20f); mouth.quadTo(0f, -5f, 17f, -20f)
            }
            Mode.SURPRISED -> {
                canvas.drawCircle(0f, -17f, 8f, p)
            }
            Mode.ANGRY -> {
                mouth.moveTo(-15f, -12f); mouth.quadTo(0f, -23f, 15f, -12f)
            }
            Mode.SLEEP -> {
                mouth.moveTo(-7f, -18f); mouth.lineTo(7f, -18f)
            }
            else -> {
                mouth.moveTo(-11f, -18f); mouth.quadTo(0f, -14f, 11f, -18f)
            }
        }
        if (mode != Mode.SURPRISED) canvas.drawPath(mouth, p)
        p.style = Paint.Style.FILL

        // Saludo
        if (mode == Mode.HELLO) {
            val wave = sin(t * 11f) * 24f
            canvas.save()
            canvas.rotate(wave, 94f, -44f)
            p.shader = LinearGradient(88f, -105f, 119f, -28f,
                intArrayOf(Color.rgb(250, 252, 255), Color.rgb(111, 124, 164)),
                null, Shader.TileMode.CLAMP)
            canvas.drawRoundRect(RectF(88f, -105f, 116f, -39f), 13f, 13f, p)
            canvas.drawCircle(102f, -111f, 15f, p)
            canvas.drawCircle(102f, -126f, 7f, p)
            canvas.restore()
            p.shader = null
        }
        if (mode == Mode.SLEEP) {
            p.color = Color.rgb(176, 167, 255)
            p.textSize = 22f
            p.typeface = Typeface.DEFAULT_BOLD
            canvas.drawText("Z", 62f, -112f - sin(t * 2f) * 5f, p)
            canvas.drawText("z", 80f, -137f - sin(t * 2f) * 5f, p)
        }
        canvas.restore()
        postInvalidateDelayed(32)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_UP) {
            setMode(if (Random.nextBoolean()) Mode.SURPRISED else Mode.HAPPY)
            onRobotTouch()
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
