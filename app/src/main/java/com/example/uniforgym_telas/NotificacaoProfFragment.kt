package com.example.uniforgym_telas

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class NotificacaoProfFragment : Fragment() {

    private var listaNotificacoes: LinearLayout? = null
    private val db = FirebaseFirestore.getInstance()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(
            R.layout.notificacao_professor,
            container,
            false
        )

        view.findViewById<View>(R.id.barraNavegacao)?.visibility = View.GONE

        view.findViewById<View>(R.id.ivProfile)?.setOnClickListener {
            startActivity(Intent(requireContext(), PerfilActivity::class.java))
        }

        view.findViewById<View>(R.id.fabAddNotification)?.setOnClickListener {
            startActivity(Intent(requireContext(), EnviarNotificacaoActivity::class.java))
        }

        listaNotificacoes = view.findViewById(R.id.listaNotificacoes)

        return view
    }

    override fun onResume() {
        super.onResume()
        carregarNotificacoes()
    }

    override fun onDestroyView() {
        listaNotificacoes = null
        super.onDestroyView()
    }

    private fun carregarNotificacoes() {
        val lista = listaNotificacoes ?: return

        db.collection("notificacoes")
            .orderBy("dataEnvio", Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener { resultado ->
                val listaAtual = listaNotificacoes ?: return@addOnSuccessListener
                listaAtual.removeAllViews()

                val notificacoes = resultado.documents.filter { documento ->
                    val destinatario = documento.getString("destinatario")
                    destinatario == "todos" || destinatario == "professor"
                }

                val contexto = context ?: return@addOnSuccessListener

                if (notificacoes.isEmpty()) {
                    NotificacaoUi.mostrarMensagem(
                        contexto,
                        listaAtual,
                        "Nenhuma notificação no momento."
                    )
                    return@addOnSuccessListener
                }

                notificacoes.forEach { documento ->
                    NotificacaoUi.adicionarCard(
                        contexto,
                        listaAtual,
                        documento.getString("titulo") ?: "Sem título",
                        documento.getString("mensagem") ?: "",
                        documento.getTimestamp("dataEnvio")
                    )
                }
            }
            .addOnFailureListener {
                context?.let { contexto ->
                    Toast.makeText(
                        contexto,
                        "Não foi possível carregar as notificações.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
    }
}