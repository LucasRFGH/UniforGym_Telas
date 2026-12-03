package com.example.uniforgym_telas

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity

class CriarPublicacaoActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_criar_publicacao)

        val btnVoltar = findViewById<View>(R.id.btnVoltar)
        btnVoltar?.setOnClickListener { finish() }

        val etDescricao = findViewById<EditText>(R.id.etDescricao)
        val btnPublicar = findViewById<View>(R.id.btnPublicar)

        btnPublicar?.setOnClickListener {
            val descricao = etDescricao?.text?.toString()?.trim().orEmpty()
            if (descricao.isEmpty()) {
                Toast.makeText(this, "Aviso: Digite uma descrição para a publicação!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Publicação criada com sucesso!", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }
}