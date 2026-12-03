package com.example.uniforgym_telas

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

class NotificacaoProfessorActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notificacoes)
        setupBottomNavigation("notificacao")
    }
}