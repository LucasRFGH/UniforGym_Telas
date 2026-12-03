package com.example.uniforgym_telas

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity

class ConversasActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_conversas)
        setupBottomNavigation("conversas")

        val cardChatIndividual = findViewById<View>(R.id.ConstraintLayout1)
        cardChatIndividual?.setOnClickListener {
            val intent = Intent(this, ChatIndividualActivity::class.java)
            startActivity(intent)
        }

        val btnBotEma = findViewById<View>(R.id.ibEma)
        btnBotEma?.setOnClickListener {
            val intent = Intent(this, ChatBotActivity::class.java)
            startActivity(intent)
        }
    }
}