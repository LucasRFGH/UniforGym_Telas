package com.example.uniforgym_telas

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity

class ComentarioActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_comentario)

        val etComentario = findViewById<EditText>(R.id.etComentario)
        val btnEnviar = findViewById<ImageButton>(R.id.btnEnviar)
        val viewHandle = findViewById<View>(R.id.viewHandle)

        viewHandle?.setOnClickListener { finish() }

        btnEnviar?.setOnClickListener {
            val comentario = etComentario?.text?.toString()?.trim().orEmpty()
            if (comentario.isNotEmpty()) {
                Toast.makeText(this, "Comentário enviado!", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this, "Digite um comentário primeiro", Toast.LENGTH_SHORT).show()
            }
        }
    }
}