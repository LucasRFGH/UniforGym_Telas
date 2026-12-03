package com.example.uniforgym_telas

import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity

class ChatIndividualActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_chat_individual)
        setupBottomNavigation("conversas_detalhe")

        val btnVoltar = findViewById<View>(R.id.btnVoltar)
        btnVoltar?.setOnClickListener {
            finish()
        }
    }
}