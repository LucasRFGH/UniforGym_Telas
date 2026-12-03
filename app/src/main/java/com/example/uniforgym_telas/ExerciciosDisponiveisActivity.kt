package com.example.uniforgym_telas

import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.card.MaterialCardView
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

class ExerciciosDisponiveisActivity : AppCompatActivity() {

    private val db by lazy {
        FirebaseFirestore.getInstance()
    }

    private lateinit var containerTreinos: LinearLayout
    private var fichaId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_exercicios_disponiveis)

        setupBottomNavigation("treinos_detalhe")

        containerTreinos = findViewById(R.id.containerTreinos)

        findViewById<View>(R.id.btnVoltar).setOnClickListener {
            finish()
        }

        fichaId = intent.getStringExtra("fichaId")

        if (fichaId == null) {
            Toast.makeText(
                this,
                "Nenhuma ficha foi selecionada.",
                Toast.LENGTH_LONG
            ).show()

            finish()
            return
        }
    }

    override fun onResume() {
        super.onResume()

        if (::containerTreinos.isInitialized && fichaId != null) {
            carregarTreinos()
        }
    }

    // CARREGAR TREINOS CRIADOS PELO PROFESSOR

    private fun carregarTreinos() {
        mostrarMensagem("Carregando treinos...")

        db.collection("treinos")
            .get()
            .addOnSuccessListener { resultado ->
                containerTreinos.removeAllViews()

                if (resultado.isEmpty) {
                    mostrarMensagem("Nenhum treino disponível no momento.")
                    return@addOnSuccessListener
                }

                var quantidadeTreinos = 0

                for (documento in resultado.documents) {
                    // Treinos desativados não aparecem para o aluno.
                    val ativo = documento.getBoolean("ativo") ?: true

                    if (!ativo) continue

                    val nome = documento.getString("nome")
                        ?: "Treino sem nome"

                    val descricao = documento.getString("descricao")
                        ?: ""

                    criarCardTreino(
                        documento.id,
                        nome,
                        descricao
                    )

                    quantidadeTreinos++
                }

                if (quantidadeTreinos == 0) {
                    mostrarMensagem("Nenhum treino disponível no momento.")
                }
            }
            .addOnFailureListener { erro ->
                mostrarMensagem("Erro ao carregar os treinos.")

                Toast.makeText(
                    this,
                    "Erro: ${erro.localizedMessage}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    // CRIAR CARD DE TREINO

    private fun criarCardTreino(
        treinoId: String,
        nome: String,
        descricao: String
    ) {
        val card = MaterialCardView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dp(12)
            }

            radius = dp(16).toFloat()
            cardElevation = 0f
            strokeWidth = dp(1)
            strokeColor = Color.parseColor("#23283A")
            setCardBackgroundColor(Color.parseColor("#141824"))

            isClickable = true
            isFocusable = true
            contentDescription = "Adicionar $nome à ficha"
        }

        val conteudo = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(18))
        }

        val textos = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            )
        }

        val tvNome = TextView(this).apply {
            text = nome
            setTextColor(Color.WHITE)
            textSize = 17f
            setTypeface(null, Typeface.BOLD)
        }

        val tvDescricao = TextView(this).apply {
            text = if (descricao.isBlank()) {
                "Sem descrição"
            } else {
                descricao
            }

            setTextColor(Color.parseColor("#9AA0B4"))
            textSize = 13f
            setPadding(0, dp(4), 0, 0)
        }

        val indicador = TextView(this).apply {
            text = "+"
            textSize = 28f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#1E88FF"))
            layoutParams = LinearLayout.LayoutParams(
                dp(45),
                dp(45)
            )
        }

        textos.addView(tvNome)
        textos.addView(tvDescricao)

        conteudo.addView(textos)
        conteudo.addView(indicador)

        card.addView(conteudo)

        // Ao tocar no card, adiciona o treino à ficha selecionada.
        card.setOnClickListener {
            adicionarTreinoNaFicha(treinoId)
        }

        containerTreinos.addView(card)
    }

    // ADICIONAR TREINO À FICHA SELECIONADA

    private fun adicionarTreinoNaFicha(treinoId: String) {
        val idFicha = fichaId

        if (idFicha == null) {
            Toast.makeText(
                this,
                "Nenhuma ficha foi selecionada.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        db.collection("ficha_treino")
            .document(idFicha)
            .update(
                "treinos",
                FieldValue.arrayUnion(treinoId)
            )
            .addOnSuccessListener {
                Toast.makeText(
                    this,
                    "Treino adicionado à ficha!",
                    Toast.LENGTH_SHORT
                ).show()
            }
            .addOnFailureListener { erro ->
                Toast.makeText(
                    this,
                    "Não foi possível adicionar o treino: ${erro.localizedMessage}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    // EXIBIR MENSAGEM NA TELA

    private fun mostrarMensagem(mensagem: String) {
        containerTreinos.removeAllViews()

        val texto = TextView(this).apply {
            text = mensagem
            gravity = Gravity.CENTER
            setPadding(dp(16), dp(24), dp(16), dp(24))
            setTextColor(Color.parseColor("#9AA0B4"))
            textSize = 14f
        }

        containerTreinos.addView(texto)
    }

    private fun dp(valor: Int): Int {
        return (valor * resources.displayMetrics.density).toInt()
    }
}