package com.example.uniforgym_telas

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity

class ConfiguracoesActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_configuracoes)

        // Card Alterar Senha -> AlterarSenhaActivity
        val cardAlterarSenha = findViewById<View>(R.id.cardAlterarSenha)
        cardAlterarSenha?.setOnClickListener {
            val intent = Intent(this, AlterarSenhaActivity::class.java)
            startActivity(intent)
        }

        // Card Sair -> LoginActivity (Limpa o histórico de telas)
        val cardSair = findViewById<View>(R.id.cardSair)
        cardSair?.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }

        // Botão Voltar -> Fecha a tela e retorna ao Perfil
        val btnVoltar = findViewById<View>(R.id.btnVoltar)
        btnVoltar?.setOnClickListener {
            finish()
        }
    }
}