
package com.example.uniforgym_telas

import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

class AulasDetalhesActivity : AppCompatActivity() {

    private val bancoAulas = FirebaseFirestore.getInstance()
        .collection("aulas")

    private lateinit var aulaId: String
    private lateinit var btnInscrever: TextView

    private var modoProfessor = false
    private var inscrito = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_aulas_detalhes)

        val btnVoltar = findViewById<View>(R.id.btnVoltar)
        btnInscrever = findViewById(R.id.btnInscrever)

        btnVoltar.setOnClickListener {
            finish()
        }

        modoProfessor = intent.getBooleanExtra("modoProfessor", false)

        if (modoProfessor) {
            btnInscrever.visibility = View.GONE
        } else {
            btnInscrever.visibility = View.VISIBLE
        }

        aulaId = intent.getStringExtra("aulaId") ?: ""

        if (aulaId.isEmpty()) {
            Toast.makeText(
                this,
                "Aula não encontrada.",
                Toast.LENGTH_SHORT
            ).show()
            finish()
            return
        }

        btnInscrever.setOnClickListener {
            alterarInscricao()
        }

        carregarAula()
    }

    private fun carregarAula() {

        bancoAulas.document(aulaId).get()
            .addOnSuccessListener { documento ->

                if (!documento.exists()) {
                    Toast.makeText(
                        this,
                        "Aula não encontrada.",
                        Toast.LENGTH_SHORT
                    ).show()
                    finish()
                    return@addOnSuccessListener
                }

                val nome = documento.getString("nome") ?: ""
                val instrutor = documento.getString("instrutor") ?: ""
                val data = documento.getString("data") ?: ""
                val inicio = documento.getString("horarioInicio") ?: ""
                val fim = documento.getString("horarioFim") ?: ""
                val local = documento.getString("local") ?: ""

                val capacidade = documento.getLong("capacidade") ?: 50L
                val inscritos = documento.getLong("quantidadeInscritos") ?: 0L

                findViewById<TextView>(R.id.tvAulaTitulo).text = nome
                findViewById<TextView>(R.id.tvInstrutor).text = instrutor
                findViewById<TextView>(R.id.valDia).text = formatarData(data)
                findViewById<TextView>(R.id.valHora).text = "$inicio - $fim"
                findViewById<TextView>(R.id.valLocal).text = local
                findViewById<TextView>(R.id.valCapacidade).text =
                    "$inscritos/$capacidade inscritos"

                if (!modoProfessor) {
                    verificarInscricao()
                }
            }
            .addOnFailureListener { erro ->
                Toast.makeText(
                    this,
                    "Erro ao carregar aula: ${erro.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    // Verifica se o aluno já está inscrito
    private fun verificarInscricao() {

        val alunoId = FirebaseAuth.getInstance().currentUser?.uid

        if (alunoId == null) {
            Toast.makeText(
                this,
                "Faça login para se inscrever.",
                Toast.LENGTH_SHORT
            ).show()
            btnInscrever.isEnabled = false
            return
        }

        bancoAulas.document(aulaId)
            .collection("inscricoes")
            .document(alunoId)
            .get()
            .addOnSuccessListener { documento ->

                inscrito = documento.exists()
                atualizarBotaoInscricao()
            }
    }

    // Inscreve ou cancela a inscrição
    private fun alterarInscricao() {

        val alunoId = FirebaseAuth.getInstance().currentUser?.uid

        if (alunoId == null) {
            Toast.makeText(
                this,
                "Faça login para continuar.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        btnInscrever.isEnabled = false

        val aulaRef = bancoAulas.document(aulaId)
        val inscricaoRef = aulaRef
            .collection("inscricoes")
            .document(alunoId)

        FirebaseFirestore.getInstance().runTransaction { transacao ->

            // Todas as leituras precisam acontecer antes das gravações
            val aula = transacao.get(aulaRef)
            val inscricao = transacao.get(inscricaoRef)

            if (!aula.exists()) {
                throw Exception("Esta aula não existe mais.")
            }

            val capacidade = aula.getLong("capacidade") ?: 50L
            val quantidade = aula.getLong("quantidadeInscritos") ?: 0L

            if (inscricao.exists()) {

                // Cancela a inscrição
                transacao.delete(inscricaoRef)

                transacao.update(
                    aulaRef,
                    "quantidadeInscritos",
                    (quantidade - 1).coerceAtLeast(0)
                )

                "cancelada"

            } else {

                // Verifica se ainda existem vagas
                if (quantidade >= capacidade) {
                    "lotada"
                } else {

                    val dadosInscricao = hashMapOf(
                        "alunoId" to alunoId,
                        "dataInscricao" to FieldValue.serverTimestamp()
                    )

                    transacao.set(inscricaoRef, dadosInscricao)

                    transacao.update(
                        aulaRef,
                        "quantidadeInscritos",
                        quantidade + 1
                    )

                    "inscrita"
                }
            }

        }.addOnSuccessListener { resultado ->

            when (resultado) {

                "inscrita" -> {
                    inscrito = true
                    Toast.makeText(
                        this,
                        "Inscrição realizada com sucesso!",
                        Toast.LENGTH_SHORT
                    ).show()
                }

                "cancelada" -> {
                    inscrito = false
                    Toast.makeText(
                        this,
                        "Inscrição cancelada.",
                        Toast.LENGTH_SHORT
                    ).show()
                }

                "lotada" -> {
                    Toast.makeText(
                        this,
                        "Esta aula não possui mais vagas.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            atualizarBotaoInscricao()
            carregarAula()

        }.addOnFailureListener { erro ->

            Toast.makeText(
                this,
                "Erro ao alterar inscrição: ${erro.message}",
                Toast.LENGTH_LONG
            ).show()

            btnInscrever.isEnabled = true
        }
    }

    private fun atualizarBotaoInscricao() {

        if (inscrito) {
            btnInscrever.text = "Cancelar inscrição"
        } else {
            btnInscrever.text = "Inscrever-se"
        }

        btnInscrever.isEnabled = true
    }

    private fun formatarData(data: String): String {
        return try {
            val partes = data.split("-")

            if (partes.size == 3) {
                "${partes[2]}/${partes[1]}/${partes[0]}"
            } else {
                data
            }

        } catch (e: Exception) {
            data
        }
    }
}
