package com.nova.r1

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Button
import android.speech.tts.TextToSpeech
import java.util.Locale

class MainActivity : Activity() {

    private var voz: TextToSpeech? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        voz = TextToSpeech(this) {
            voz?.language = Locale("es", "MX")
        }

        val pantalla = LinearLayout(this)
        pantalla.orientation = LinearLayout.VERTICAL
        pantalla.gravity = Gravity.CENTER
        pantalla.setBackgroundColor(Color.rgb(8, 12, 28))
        pantalla.setPadding(30, 30, 30, 30)

        val nombre = TextView(this)
        nombre.text = "NOVA R-1"
        nombre.textSize = 32f
        nombre.setTextColor(Color.CYAN)
        nombre.gravity = Gravity.CENTER

        val cara = TextView(this)
        cara.text = "(  ◉   ◉  )\n\n     ᴗ"
        cara.textSize = 42f
        cara.setTextColor(Color.CYAN)
        cara.gravity = Gravity.CENTER

        val mensaje = TextView(this)
        mensaje.text = "¡Hola! Soy NOVA.\nEstoy listo para conocerte."
        mensaje.textSize = 20f
        mensaje.setTextColor(Color.WHITE)
        mensaje.gravity = Gravity.CENTER

        val boton = Button(this)
        boton.text = "Hablar con NOVA"
        boton.setOnClickListener {
            voz?.speak(
                "Hola, soy NOVA R uno. Estoy listo.",
                TextToSpeech.QUEUE_FLUSH,
                null,
                "nova"
            )
        }

        pantalla.addView(nombre)
        pantalla.addView(cara)
        pantalla.addView(mensaje)
        pantalla.addView(boton)

        setContentView(pantalla)
    }

    override fun onDestroy() {
        voz?.shutdown()
        super.onDestroy()
    }
}
