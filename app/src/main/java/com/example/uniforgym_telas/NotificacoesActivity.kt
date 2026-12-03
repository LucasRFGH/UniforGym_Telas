package com.example.uniforgym_telas

import android.os.Bundle
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore

class NotificacoesActivity : AppCompatActivity() {

    private lateinit var listaNotificacoes: LinearLayout
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_notificacoes)

        listaNotificacoes = findViewById(R.id.listaNotificacoes)
        setupBottomNavigation("notificacao")
    }

    override fun onResume() {
        super.onResume()
        carregarNotificacoes()
    }

    private fun carregarNotificacoes() {
        db.collection("notificacoes")
            .orderBy("dataEnvio", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener { resultado ->
                listaNotificacoes.removeAllViews()

                val notificacoes = resultado.documents.filter { documento ->
                    val destinatario = documento.getString("destinatario")
                    destinatario == "todos" || destinatario == "aluno"
                }

                if (notificacoes.isEmpty()) {
                    NotificacaoUi.mostrarMensagem(
                        this,
                        listaNotificacoes,
                        "Nenhuma notificação no momento."
                    )
                    return@addOnSuccessListener
                }

                notificacoes.forEach { documento ->
                    val titulo = documento.getString("titulo") ?: "Sem título"
                    val mensagem = documento.getString("mensagem") ?: ""
                    val dataEnvio = documento.getTimestamp("dataEnvio")

                    NotificacaoUi.adicionarCard(
                        this,
                        listaNotificacoes,
                        titulo,
                        mensagem,
                        dataEnvio
                    )
                }
            }
            .addOnFailureListener {
                Toast.makeText(
                    this,
                    "Não foi possível carregar as notificações.",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }
}