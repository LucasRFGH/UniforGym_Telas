package com.example.uniforgym_telas

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.card.MaterialCardView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.DocumentSnapshot
import com.google.android.gms.tasks.Tasks

class MeusTreinosActivity : AppCompatActivity() {

    private val db by lazy {
        FirebaseFirestore.getInstance()
    }

    private val auth by lazy {
        FirebaseAuth.getInstance()
    }

    private lateinit var containerFichas: LinearLayout
    private lateinit var containerTreinos: LinearLayout
    private val listaFichas = mutableListOf<Ficha>()

    private var fichaSelecionadaId: String? = null

    data class Ficha(
        val id: String,
        val nome: String,
        val treinoIds: List<String>
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_meus_treinos)

        setupBottomNavigation("treinos")

        containerFichas = findViewById(R.id.containerFichas)
        containerTreinos = findViewById(R.id.containerTreinos)

        findViewById<View>(R.id.btnAdicionar).setOnClickListener {
            abrirTreinosDisponiveis()
        }

        findViewById<View>(R.id.tvCriar).setOnClickListener {
            abrirDialogoCriacao()
        }
    }

    override fun onResume() {
        super.onResume()

        if (::containerFichas.isInitialized) {
            carregarFichas()
        }
    }

    // CARREGAR FICHAS DO ALUNO

    private fun carregarFichas() {

        val alunoId = auth.currentUser?.uid

        if (alunoId == null) {
            mostrarMensagemFichas("Faça login novamente.")
            return
        }

        mostrarMensagemFichas("Carregando fichas...")

        db.collection("ficha_treino")
            .whereEqualTo("alunoId", alunoId)
            .get()
            .addOnSuccessListener { resultado ->

                listaFichas.clear()

                for (documento in resultado.documents) {

                    val nome = documento.getString("nome")
                        ?: "Ficha sem nome"

                    val treinoIds = (documento.get("treinos") as? List<*>)
                        ?.filterIsInstance<String>()
                        ?: emptyList()

                    listaFichas.add(
                        Ficha(
                            id = documento.id,
                            nome = nome,
                            treinoIds = treinoIds
                        )
                    )
                }

                exibirFichas()
            }
            .addOnFailureListener { erro ->
                mostrarMensagemFichas("Erro ao carregar fichas.")

                Toast.makeText(
                    this,
                    erro.localizedMessage,
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    // EXIBIR FICHAS NA PARTE SUPERIOR

    private fun exibirFichas() {

        containerFichas.removeAllViews()

        if (listaFichas.isEmpty()) {
            fichaSelecionadaId = null

            mostrarMensagemFichas(
                "Crie sua primeira ficha para começar."
            )

            mostrarMensagemTreinos("Crie uma ficha para visualizar seus treinos.")
            return
        }

        val fichaAnterior = fichaSelecionadaId

        val fichaInicial = listaFichas.firstOrNull {
            it.id == fichaAnterior
        } ?: listaFichas.first()

        fichaSelecionadaId = fichaInicial.id

        for (ficha in listaFichas) {
            criarBotaoFicha(ficha)
        }

        atualizarVisualFichas()
        carregarTreinosDaFicha(fichaInicial)
    }

    private fun criarBotaoFicha(ficha: Ficha) {

        val selecionada = ficha.id == fichaSelecionadaId

        val card = MaterialCardView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                dp(42)
            ).apply {
                marginEnd = dp(8)
            }

            radius = dp(10).toFloat()
            cardElevation = 0f
            isClickable = true
            isFocusable = true

            setCardBackgroundColor(
                if (selecionada) Color.parseColor("#1E88FF")
                else Color.parseColor("#141824")
            )

            strokeWidth = dp(1)
            strokeColor = Color.parseColor(
                if (selecionada) "#1E88FF" else "#23283A"
            )
        }

        val texto = TextView(this).apply {
            text = ficha.nome
            gravity = Gravity.CENTER
            setPadding(dp(18), 0, dp(18), 0)
            textSize = 13f
            setTypeface(null, Typeface.BOLD)

            setTextColor(
                if (selecionada) Color.WHITE
                else Color.parseColor("#C9CDDB")
            )
        }

        card.addView(texto)

        card.setOnClickListener {
            fichaSelecionadaId = ficha.id
            atualizarVisualFichas()
            carregarTreinosDaFicha(ficha)
        }

        containerFichas.addView(card)
    }

    private fun atualizarVisualFichas() {

        containerFichas.removeAllViews()

        for (ficha in listaFichas) {
            criarBotaoFicha(ficha)
        }
    }

    // CARREGAR TREINOS VINCULADOS À FICHA

    private fun carregarTreinosDaFicha(ficha: Ficha) {


        if (ficha.treinoIds.isEmpty()) {
            mostrarMensagemTreinos(
                "Esta ficha ainda não possui treinos.\nToque no botão + para adicionar."
            )
            return
        }

        mostrarMensagemTreinos("Carregando treinos...")

        val tarefas = ficha.treinoIds.map { treinoId ->
            db.collection("treinos")
                .document(treinoId)
                .get()
        }

        Tasks.whenAllSuccess<DocumentSnapshot>(tarefas)
            .addOnSuccessListener { documentos ->

                if (fichaSelecionadaId != ficha.id) {
                    return@addOnSuccessListener
                }

                containerTreinos.removeAllViews()

                var quantidade = 0

                for (documento in documentos) {

                    if (!documento.exists()) continue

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

                    quantidade++
                }

                if (quantidade == 0) {
                    mostrarMensagemTreinos(
                        "Nenhum treino disponível nesta ficha."
                    )
                }
            }
            .addOnFailureListener { erro ->

                mostrarMensagemTreinos(
                    "Não foi possível carregar os treinos."
                )

                Toast.makeText(
                    this,
                    erro.localizedMessage,
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    // CRIAR CARD DE TREINO COM BOTÃO PLAY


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
            textSize = 17f
            setTextColor(Color.WHITE)
            setTypeface(null, Typeface.BOLD)
        }

        val tvDescricao = TextView(this).apply {
            text = if (descricao.isBlank()) {
                "Treino de exercícios"
            } else {
                descricao
            }

            textSize = 13f
            setTextColor(Color.parseColor("#9AA0B4"))
            setPadding(0, dp(4), 0, 0)
        }

        val btnPlay = ImageView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                dp(38),
                dp(38)
            )

            setImageResource(R.drawable.ic_play_circle)
            setColorFilter(Color.parseColor("#1E88FF"))
            contentDescription = "Abrir treino"
        }

        textos.addView(tvNome)
        textos.addView(tvDescricao)

        conteudo.addView(textos)
        conteudo.addView(btnPlay)

        card.addView(conteudo)

        // Ação para abrir os detalhes do treino
        val abrirDetalhes = {
            val intent = Intent(
                this@MeusTreinosActivity,
                TreinoDetalheActivity::class.java
            )

            intent.putExtra("treinoId", treinoId)
            startActivity(intent)
        }

        // Clique no botão Play
        btnPlay.setOnClickListener {
            abrirDetalhes()
        }

        // Clique em qualquer parte do card
        card.setOnClickListener {
            abrirDetalhes()
        }

        containerTreinos.addView(card)
    }


    // ABRIR TREINOS DISPONÍVEIS

    private fun abrirTreinosDisponiveis() {

        val fichaId = fichaSelecionadaId

        if (fichaId == null) {
            Toast.makeText(
                this,
                "Selecione uma ficha primeiro.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val intent = Intent(
            this,
            ExerciciosDisponiveisActivity::class.java
        )

        intent.putExtra("fichaId", fichaId)
        startActivity(intent)
    }

    // CRIAR NOVA FICHA

    private fun abrirDialogoCriacao() {

        val input = EditText(this).apply {
            hint = "Nome da ficha"
            setTextColor(Color.WHITE)
            setHintTextColor(Color.parseColor("#9AA0B4"))
            setPadding(50, 40, 50, 40)
        }

        AlertDialog.Builder(this)
            .setTitle("Criar Nova Ficha")
            .setMessage("Digite o nome da ficha:")
            .setView(input)
            .setPositiveButton("Criar") { _, _ ->

                val nome = input.text.toString().trim()

                if (nome.isNotEmpty()) {
                    salvarFichaNoFirestore(nome)
                } else {
                    Toast.makeText(
                        this,
                        "Digite um nome!",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun salvarFichaNoFirestore(nome: String) {

        val alunoId = auth.currentUser?.uid

        if (alunoId == null) {
            Toast.makeText(
                this,
                "Faça login novamente.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val ficha = hashMapOf(
            "nome" to nome,
            "alunoId" to alunoId,
            "treinos" to emptyList<String>(),
            "dataCriacao" to FieldValue.serverTimestamp()
        )

        db.collection("ficha_treino")
            .add(ficha)
            .addOnSuccessListener { documento ->

                Toast.makeText(
                    this,
                    "Ficha criada com sucesso!",
                    Toast.LENGTH_SHORT
                ).show()

                fichaSelecionadaId = documento.id
                carregarFichas()
            }
            .addOnFailureListener { erro ->

                Toast.makeText(
                    this,
                    "Erro: ${erro.localizedMessage}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    // MENSAGENS DA TELA

    private fun mostrarMensagemFichas(mensagem: String) {

        containerFichas.removeAllViews()

        val texto = TextView(this).apply {
            text = mensagem
            gravity = Gravity.CENTER
            setPadding(dp(10), dp(10), dp(10), dp(10))
            setTextColor(Color.parseColor("#9AA0B4"))
            textSize = 13f
        }

        containerFichas.addView(texto)
    }

    private fun mostrarMensagemTreinos(mensagem: String) {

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
