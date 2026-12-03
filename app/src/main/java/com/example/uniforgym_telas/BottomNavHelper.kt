package com.example.uniforgym_telas

import android.content.Intent
import android.view.View
import androidx.appcompat.app.AppCompatActivity

fun AppCompatActivity.setupProfileClick() {
    val ivProfile = findViewById<View>(R.id.ivProfile)
    ivProfile?.setOnClickListener {
        if (this !is PerfilActivity) {
            val intent = Intent(this, PerfilActivity::class.java)
            startActivity(intent)
        }
    }
}

fun AppCompatActivity.setupBottomNavigation(currentTab: String) {
    setupProfileClick()

    val isDetailScreen = currentTab.endsWith("_detalhe")

    // 1. Início (tela_inicial)
    val navInicio = findViewById<View>(R.id.navInicio)
    navInicio?.setOnClickListener {
        if (currentTab != "inicio") {
            val intent = Intent(this, TelaInicialActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
            startActivity(intent)
            if (isDetailScreen) finish()
        }
    }

    // 2. Aulas (aulas)
    val navAulas = findViewById<View>(R.id.navAulas) ?: findViewById<View>(R.id.imageAulas)
    navAulas?.setOnClickListener {
        if (currentTab != "aulas") {
            val intent = Intent(this, AulasActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
            startActivity(intent)
            if (isDetailScreen) finish()
        }
    }

    // 3. Treinos (meus_treinos)
    val navTreinos = findViewById<View>(R.id.navTreinos) ?: findViewById<View>(R.id.imageTreinos)
    navTreinos?.setOnClickListener {
        if (currentTab != "treinos") {
            val intent = Intent(this, MeusTreinosActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
            startActivity(intent)
            if (isDetailScreen) finish()
        }
    }

    // 4. Notificação (notificacao)
    val navNotificacao = findViewById<View>(R.id.navNotificacao) ?: findViewById<View>(R.id.imageNotificacao)
    navNotificacao?.setOnClickListener {
        if (currentTab != "notificacao") {
            val intent = Intent(this, NotificacoesActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
            startActivity(intent)
            if (isDetailScreen) finish()
        }
    }

    // 5. Conversas (conversas)
    val navConversas = findViewById<View>(R.id.navConversas) ?: findViewById<View>(R.id.imageConversas)
    navConversas?.setOnClickListener {
        if (currentTab != "conversas") {
            val intent = Intent(this, ConversasActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
            startActivity(intent)
            if (isDetailScreen) finish()
        }
    }
}