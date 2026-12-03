package com.example.uniforgym_telas

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment

class TelaInicialProfActivity : AppCompatActivity() {

    private var activeTab: String = "inicio"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_tela_inicial_prof)

        // Fragmento padrão inicial (Início Prof)
        if (savedInstanceState == null) {
            loadFragment(InicioProfFragment())
        }

        // Cliques na Barra de Navegação do Professor
        findViewById<View>(R.id.navInicioProf)?.setOnClickListener {
            if (activeTab != "inicio") {
                activeTab = "inicio"
                updateTabStyles()
                loadFragment(InicioProfFragment())
            }
        }

        findViewById<View>(R.id.navAulasProf)?.setOnClickListener {
            if (activeTab != "aulas") {
                activeTab = "aulas"
                updateTabStyles()
                loadFragment(AulasProfFragment())
            }
        }

        findViewById<View>(R.id.navTreinosProf)?.setOnClickListener {
            if (activeTab != "treinos") {
                activeTab = "treinos"
                updateTabStyles()
                loadFragment(MeusTreinosProfFragment())
            }
        }

        findViewById<View>(R.id.navNotificacaoProf)?.setOnClickListener {
            if (activeTab != "notificacao") {
                activeTab = "notificacao"
                updateTabStyles()
                loadFragment(NotificacaoProfFragment())
            }
        }

        findViewById<View>(R.id.navConversasProf)?.setOnClickListener {
            if (activeTab != "conversas") {
                activeTab = "conversas"
                updateTabStyles()
                loadFragment(ConversasProfFragment())
            }
        }
    }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainerProf, fragment)
            .commit()
    }

    private fun updateTabStyles() {
        val blue = Color.parseColor("#0099FF")
        val gray = Color.parseColor("#9AA0AE")

        // Início
        findViewById<TextView>(R.id.tvIconInicio)?.setTextColor(if (activeTab == "inicio") blue else gray)
        findViewById<TextView>(R.id.tvTextInicio)?.setTextColor(if (activeTab == "inicio") blue else gray)

        // Aulas
        findViewById<ImageView>(R.id.ivIconAulas)?.setColorFilter(if (activeTab == "aulas") blue else gray)
        findViewById<TextView>(R.id.tvTextAulas)?.setTextColor(if (activeTab == "aulas") blue else gray)

        // Treinos
        findViewById<ImageView>(R.id.ivIconTreinos)?.setColorFilter(if (activeTab == "treinos") blue else gray)
        findViewById<TextView>(R.id.tvTextTreinos)?.setTextColor(if (activeTab == "treinos") blue else gray)

        // Notificação
        findViewById<ImageView>(R.id.ivIconNotificacao)?.setColorFilter(if (activeTab == "notificacao") blue else gray)
        findViewById<TextView>(R.id.tvTextNotificacao)?.setTextColor(if (activeTab == "notificacao") blue else gray)

        // Conversas
        findViewById<ImageView>(R.id.ivIconConversas)?.setColorFilter(if (activeTab == "conversas") blue else gray)
        findViewById<TextView>(R.id.tvTextConversas)?.setTextColor(if (activeTab == "conversas") blue else gray)
    }
}