package com.nova.r1

import android.app.Activity
import android.os.Bundle
import android.graphics.*
import android.view.Gravity
import android.view.View
import android.view.MotionEvent
import android.widget.*
import android.graphics.drawable.GradientDrawable
import android.speech.tts.TextToSpeech
import java.util.Locale
import kotlin.math.sin
import kotlin.math.cos

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private var tts: TextToSpeech? = null
    private lateinit var robot: NovaRobotView
    private lateinit var statusText: TextView
    private lateinit var speechText: TextView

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
        robot = NovaRobotView(this)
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
            text = "Toca un control para interactuar conmigo."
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
        row1.addView(actionButton("✦  HABLAR", true) { say("¡Hola! Soy NOVA. Estoy aquí contigo.") }, weightParams())
        row1.addView(actionButton("CAMINAR", false) { setMode("Caminando", "Voy a dar una vuelta.", NovaRobotView.Mode.WALK) }, weightParams())
        root.addView(row1, LinearLayout.LayoutParams(-1, dp(50)).apply { bottomMargin = dp(8) })

        val row2 = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        row2.addView(actionButton("BAILAR", false) { setMode("¡A bailar!", "Mira mis movimientos.", NovaRobotView.Mode.DANCE) }, weightParams())
        row2.addView(actionButton("SALUDAR", false) { setMode("Te saludo", "¡Qué gusto verte!", NovaRobotView.Mode.HELLO) }, weightParams())
        row2.addView(actionButton("DORMIR", false) { setMode("Modo descanso", "Zzz... descansaré un momento.", NovaRobotView.Mode.SLEEP) }, weightParams())
        root.addView(row2, LinearLayout.LayoutParams(-1, dp(50)))

        val footer = TextView(this).apply {
            text = "PROTOTIPO INTERACTIVO  •  VERSIÓN 2"
            textSize = 9f
            letterSpacing = 0.12f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(104, 99, 139))
            setPadding(0, dp(10), 0, 0)
        }
        root.addView(footer, LinearLayout.LayoutParams(-1, dp(24)))

        setContentView(root)
    }

    private fun setMode(title: String, message: String, mode: NovaRobotView.Mode) {
        statusText.text = title
        speechText.text = message
        robot.setMode(mode)
    }

    private fun say(message: String) {
        setMode("NOVA te escucha", message, NovaRobotView.Mode.HAPPY)
        tts?.speak(message, TextToSpeech.QUEUE_FLUSH, null, "nova_greeting")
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
        if (status == TextToSpeech.SUCCESS) tts?.language = Locale("es", "MX")
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}

class NovaRobotView(context: android.content.Context) : View(context) {
    enum class Mode { IDLE, WALK, DANCE, HELLO, SLEEP, HAPPY }
    private var mode = Mode.IDLE
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val glow = Paint(Paint.ANTI_ALIAS_FLAG)
    private val facePath = Path()
    private var start = System.currentTimeMillis()
    private var blinkUntil = 0L

    init {
        isClickable = true
        setLayerType(View.LAYER_TYPE_SOFTWARE, null)
    }

    fun setMode(next: Mode) {
        mode = next
        start = System.currentTimeMillis()
        invalidate()
    }

    private fun paint(color: Int, style: Paint.Style = Paint.Style.FILL, width: Float = 1f): Paint {
        return Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            this.style = style
            strokeWidth = width
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0 || h <= 0) return
        val t = (System.currentTimeMillis() - start) / 1000f
        val cx = w / 2f
        val scale = (w / 360f).coerceAtMost(h / 500f).coerceAtLeast(0.55f)
        canvas.save()
        canvas.translate(cx, h * 0.53f)
        canvas.scale(scale, scale)

        // Soft ambient halo and floor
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
            Mode.HELLO -> sin(t * 5f) * 5f
            else -> sin(t * 2.2f) * 4f
        }
        val travel = if (mode == Mode.WALK) sin(t * 1.8f) * 34f else 0f
        val danceTilt = if (mode == Mode.DANCE) sin(t * 4.5f) * 8f else 0f
        canvas.translate(travel, bob)
        canvas.rotate(danceTilt)

        // Antenna
        p.shader = LinearGradient(-5f, -180f, 8f, -145f, Color.rgb(128, 111, 255), Color.rgb(55, 208, 255), Shader.TileMode.CLAMP)
        canvas.drawRoundRect(RectF(-4f, -178f, 4f, -148f), 4f, 4f, p)
        p.shader = null
        glow.color = 0x885F9CFF.toInt()
        canvas.drawCircle(0f, -182f, 12f, glow)
        p.color = Color.rgb(113, 223, 255)
        canvas.drawCircle(0f, -182f, 5f, p)

        // Side ear pieces
        val shell = LinearGradient(-95f, -125f, 95f, 100f,
            intArrayOf(Color.rgb(250, 252, 255), Color.rgb(155, 165, 193), Color.rgb(65, 73, 103)),
            floatArrayOf(0f, 0.48f, 1f), Shader.TileMode.CLAMP)
        p.shader = shell
        canvas.drawRoundRect(RectF(-112f, -100f, -75f, -8f), 18f, 18f, p)
        canvas.drawRoundRect(RectF(75f, -100f, 112f, -8f), 18f, 18f, p)
        p.shader = null
        p.color = Color.rgb(74, 83, 121)
        canvas.drawRoundRect(RectF(-105f, -88f, -81f, -20f), 12f, 12f, p)
        canvas.drawRoundRect(RectF(81f, -88f, 105f, -20f), 12f, 12f, p)
        p.color = Color.rgb(118, 104, 255)
        canvas.drawCircle(-93f, -55f, 5f, p)
        canvas.drawCircle(93f, -55f, 5f, p)

        // Body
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

        // Arms, moving during dance and hello
        val armSwing = when (mode) {
            Mode.DANCE -> sin(t * 8f) * 38f
            Mode.WALK -> sin(t * 9f) * 30f
            else -> 0f
        }
        val helloLift = 0f
        p.shader = LinearGradient(-90f, 0f, 90f, 120f,
            intArrayOf(Color.rgb(242, 246, 255), Color.rgb(111, 124, 164)), null, Shader.TileMode.CLAMP)
        canvas.save()
        canvas.rotate(-armSwing + helloLift, -62f, 48f)
        canvas.drawRoundRect(RectF(-91f, 36f, -59f, 118f), 16f, 16f, p)
        canvas.drawCircle(-75f, 119f, 17f, p)
        canvas.restore()
        canvas.save()
        canvas.rotate(armSwing, 62f, 48f)
        canvas.drawRoundRect(RectF(59f, 36f, 91f, 118f), 16f, 16f, p)
        canvas.drawCircle(75f, 119f, 17f, p)
        canvas.restore()
        p.shader = null

        // Legs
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

        // Head shell with glossy gradient
        p.shader = LinearGradient(-100f, -155f, 95f, 45f,
            intArrayOf(Color.rgb(255, 255, 255), Color.rgb(205, 214, 235), Color.rgb(104, 119, 157)),
            floatArrayOf(0f, 0.45f, 1f), Shader.TileMode.CLAMP)
        canvas.drawRoundRect(RectF(-102f, -158f, 102f, 48f), 55f, 55f, p)
        p.shader = null
        p.color = Color.rgb(45, 51, 77)
        canvas.drawRoundRect(RectF(-91f, -147f, 91f, 36f), 47f, 47f, p)

        // Glossy dark face glass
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

        // Eyes
        val sleeping = mode == Mode.SLEEP
        val blink = System.currentTimeMillis() % 4300L < 150L
        val eyeH = if (sleeping || blink) 3f else 25f + if (mode == Mode.HAPPY) 5f else 0f
        val eyeY = -57f
        glow.color = 0xAA31CFFF.toInt()
        if (!sleeping && !blink) {
            canvas.drawOval(RectF(-58f, eyeY - eyeH - 8f, -8f, eyeY + eyeH + 8f), glow)
            canvas.drawOval(RectF(8f, eyeY - eyeH - 8f, 58f, eyeY + eyeH + 8f), glow)
        }
        p.shader = LinearGradient(0f, eyeY - 25f, 0f, eyeY + 25f,
            intArrayOf(Color.rgb(168, 251, 255), Color.rgb(43, 184, 255), Color.rgb(91, 99, 255)),
            null, Shader.TileMode.CLAMP)
        if (sleeping || blink) {
            p.shader = null
            p.color = Color.rgb(79, 204, 255)
            p.strokeWidth = 4f
            p.style = Paint.Style.STROKE
            canvas.drawArc(RectF(-54f, eyeY - 3f, -10f, eyeY + 10f), 0f, 180f, false, p)
            canvas.drawArc(RectF(10f, eyeY - 3f, 54f, eyeY + 10f), 0f, 180f, false, p)
            p.style = Paint.Style.FILL
        } else {
            canvas.drawRoundRect(RectF(-51f, eyeY - eyeH, -14f, eyeY + eyeH), 18f, 18f, p)
            canvas.drawRoundRect(RectF(14f, eyeY - eyeH, 51f, eyeY + eyeH), 18f, 18f, p)
            p.shader = null
            p.color = Color.WHITE
            canvas.drawCircle(-35f, eyeY - 9f, 5f, p)
            canvas.drawCircle(30f, eyeY - 9f, 5f, p)
        }
        p.shader = null

        // Mouth expression
        p.color = Color.rgb(69, 211, 255)
        p.strokeWidth = 3f
        p.style = Paint.Style.STROKE
        val mouth = Path()
        if (mode == Mode.HAPPY || mode == Mode.HELLO) {
            mouth.moveTo(-17f, -20f); mouth.quadTo(0f, -5f, 17f, -20f)
        } else if (mode == Mode.SLEEP) {
            mouth.moveTo(-7f, -18f); mouth.lineTo(7f, -18f)
        } else {
            mouth.moveTo(-11f, -18f); mouth.quadTo(0f, -14f, 11f, -18f)
        }
        canvas.drawPath(mouth, p)
        p.style = Paint.Style.FILL

        // Tiny face highlights
        p.color = 0x44FFFFFF
        canvas.drawCircle(-65f, -112f, 4f, p)
        canvas.drawCircle(62f, -96f, 2f, p)

        // Raised waving arm, drawn in front so it remains visible.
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
            setMode(Mode.HAPPY)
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
