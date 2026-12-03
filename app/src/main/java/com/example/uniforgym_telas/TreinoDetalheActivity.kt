package com.example.uniforgym_telas

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.card.MaterialCardView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

class TreinoDetalheActivity : AppCompatActivity() {

    private val db by lazy {
        FirebaseFirestore.getInstance()
    }

    private val auth by lazy {
        FirebaseAuth.getInstance()
    }

    private lateinit var containerExercicios: LinearLayout
    private lateinit var nomeTreinoCabecalho: TextView
    private lateinit var tituloTreino: TextView
    private lateinit var descricaoTreino: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_treino_detalhe)

        setupBottomNavigation("treinos_detalhe")

        containerExercicios =
            findViewById(R.id.containerExercicios)

        nomeTreinoCabecalho =
            findViewById(R.id.nomeTreinoCabecalho)

        tituloTreino =
            findViewById(R.id.tituloTreino)

        descricaoTreino =
            findViewById(R.id.descricaoTreino)

        findViewById<View>(R.id.btnVoltar).setOnClickListener {
            finish()
        }

        val treinoId = intent.getStringExtra("treinoId")

        if (treinoId.isNullOrEmpty()) {
            Toast.makeText(
                this,
                "Não foi possível identificar o treino.",
                Toast.LENGTH_LONG
            ).show()
            finish()
            return
        }

        registrarUltimoTreino(treinoId)

        carregarDadosTreino(treinoId)
        carregarExercicios(treinoId)
    }

    // REGISTRAR O ÚLTIMO TREINO ABERTO PELO ALUNO

    private fun registrarUltimoTreino(treinoId: String) {

        val alunoId = auth.currentUser?.uid ?: return

        val dados = hashMapOf(
            "treinoId" to treinoId,
            "dataAbertura" to FieldValue.serverTimestamp()
        )

        db.collection("ultimo_treino_aluno")
            .document(alunoId)
            .set(dados)
            .addOnFailureListener { erro ->
                Toast.makeText(
                    this,
                    "Não foi possível registrar o último treino: ${erro.localizedMessage}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    // CARREGAR DADOS DO TREINO

    private fun carregarDadosTreino(treinoId: String) {

        db.collection("treinos")
            .document(treinoId)
            .get()
            .addOnSuccessListener { documento ->

                if (!documento.exists()) {
                    Toast.makeText(
                        this,
                        "Treino não encontrado.",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@addOnSuccessListener
                }

                val nome = documento.getString("nome") ?: "Treino"
                val descricao =
                    documento.getString("descricao") ?: "Sem descrição cadastrada"

                nomeTreinoCabecalho.text = nome
                tituloTreino.text = descricao
                descricaoTreino.text = "EXERCÍCIOS DO TREINO"
            }
            .addOnFailureListener { erro ->
                Toast.makeText(
                    this,
                    "Erro ao carregar treino: ${erro.localizedMessage}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    // CARREGAR EXERCÍCIOS DO TREINO

    private fun carregarExercicios(treinoId: String) {

        db.collection("exercicios")
            .whereEqualTo("treinoId", treinoId)
            .get()
            .addOnSuccessListener { documentos ->

                containerExercicios.removeAllViews()

                if (documentos.isEmpty) {
                    val mensagem = TextView(this).apply {
                        text = "Nenhum exercício cadastrado neste treino."
                        textSize = 14f
                        setTextColor(Color.LTGRAY)
                        gravity = Gravity.CENTER
                        setPadding(16.dp(), 24.dp(), 16.dp(), 24.dp())
                    }

                    containerExercicios.addView(mensagem)
                    return@addOnSuccessListener
                }

                for (documento in documentos) {

                    val nome = documento.getString("nome") ?: "Exercício"
                    val categoria =
                        documento.getString("categoria") ?: ""
                    val series =
                        documento.getLong("series")?.toInt() ?: 0
                    val repeticoes =
                        documento.getLong("repeticoes")?.toInt() ?: 0
                    val videoUrl =
                        documento.getString("videoUrl") ?: ""

                    criarCardExercicio(
                        nome,
                        categoria,
                        series,
                        repeticoes,
                        videoUrl
                    )
                }
            }
            .addOnFailureListener { erro ->
                Toast.makeText(
                    this,
                    "Erro ao carregar exercícios: ${erro.localizedMessage}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    // CRIAR CARD DE EXERCÍCIO

    private fun criarCardExercicio(
        nome: String,
        categoria: String,
        series: Int,
        repeticoes: Int,
        videoUrl: String
    ) {

        val card = MaterialCardView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = 16.dp()
            }

            radius = 20.dp().toFloat()
            cardElevation = 0f
            setCardBackgroundColor(Color.rgb(20, 24, 36))
            strokeColor = Color.rgb(35, 40, 58)
            strokeWidth = 1.dp()
        }

        val conteudo = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        // Espaço reservado para a imagem do exercício

        val areaImagem = TextView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                150.dp()
            )

            text = "Imagem não cadastrada"
            textSize = 14f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(154, 160, 180))
            setBackgroundColor(Color.rgb(30, 34, 51))
        }

        conteudo.addView(areaImagem)

        // Área com nome, categoria e informações

        val linhaInformacoes = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(16.dp(), 16.dp(), 16.dp(), 16.dp())
        }

        val colunaTexto = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            )
        }

        val textoNome = TextView(this).apply {
            text = nome
            textSize = 16f
            setTextColor(Color.WHITE)
            setTypeface(null, Typeface.BOLD)
        }

        colunaTexto.addView(textoNome)

        if (categoria.isNotEmpty()) {
            val textoCategoria = TextView(this).apply {
                text = categoria
                textSize = 12f
                setTextColor(Color.rgb(30, 136, 255))
                setPadding(0, 4.dp(), 0, 0)
            }

            colunaTexto.addView(textoCategoria)
        }

        val textoSeries = TextView(this).apply {
            text = "$series séries × $repeticoes repetições"
            textSize = 13f
            setTextColor(Color.rgb(154, 160, 180))
            setPadding(0, 4.dp(), 0, 0)
        }

        colunaTexto.addView(textoSeries)
        linhaInformacoes.addView(colunaTexto)

        // Ícone para abrir o vídeo

        val botaoVideo = TextView(this).apply {
            text = "▶"
            textSize = 24f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(30, 136, 255))
            layoutParams = LinearLayout.LayoutParams(
                48.dp(),
                48.dp()
            )
        }

        linhaInformacoes.addView(botaoVideo)

        conteudo.addView(linhaInformacoes)
        card.addView(conteudo)

        if (videoUrl.isNotBlank()) {
            botaoVideo.setOnClickListener {
                try {
                    val intent = Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse(videoUrl)
                    )
                    startActivity(intent)
                } catch (e: Exception) {
                    Toast.makeText(
                        this,
                        "Não foi possível abrir o vídeo.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        } else {
            botaoVideo.alpha = 0.4f
        }

        containerExercicios.addView(card)
    }

    private fun Int.dp(): Int {
        return (this * resources.displayMetrics.density).toInt()
    }
}
