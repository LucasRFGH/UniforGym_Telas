
package com.example.uniforgym_telas

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

class AdicionarExercicioProfActivity : AppCompatActivity() {

    private val db by lazy {
        FirebaseFirestore.getInstance()
    }

    private val auth by lazy {
        FirebaseAuth.getInstance()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_adicionar_exercicio_prof)

        val btnVoltar = findViewById<View>(R.id.btnVoltar)

        btnVoltar.setOnClickListener {
            finish()
        }

        val etNome = findViewById<EditText>(R.id.campoNomeExercicio)
        val etCategoria = findViewById<EditText>(R.id.campoCategoria)
        val etSeries = findViewById<EditText>(R.id.campoSeries)
        val etRepeticoes = findViewById<EditText>(R.id.campoRepeticoes)
        val etVideo = findViewById<EditText>(R.id.campoLinkVideo)

        val btnSalvar = findViewById<View>(R.id.btnSalvar)

        btnSalvar.setOnClickListener {

            val nome = etNome.text.toString().trim()
            val categoria = etCategoria.text.toString().trim()
            val seriesTexto = etSeries.text.toString().trim()
            val repeticoesTexto = etRepeticoes.text.toString().trim()
            val videoUrl = etVideo.text.toString().trim()

            // Verifica os campos obrigatórios
            if (nome.isEmpty() || categoria.isEmpty() ||
                seriesTexto.isEmpty() || repeticoesTexto.isEmpty()
            ) {
                Toast.makeText(
                    this,
                    "Preencha todos os campos obrigatórios!",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            val series = seriesTexto.toIntOrNull()
            val repeticoes = repeticoesTexto.toIntOrNull()

            if (series == null || repeticoes == null ||
                series <= 0 || repeticoes <= 0
            ) {
                Toast.makeText(
                    this,
                    "Informe valores válidos para séries e repetições.",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            salvarExercicio(
                nome,
                categoria,
                series,
                repeticoes,
                videoUrl
            )
        }
    }

    private fun salvarExercicio(
        nome: String,
        categoria: String,
        series: Int,
        repeticoes: Int,
        videoUrl: String
    ) {

        val professorId = auth.currentUser?.uid

        if (professorId == null) {
            Toast.makeText(
                this,
                "Usuário não autenticado.",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        // Recebe o ID do treino que terá esse exercício
        val treinoId = intent.getStringExtra("treinoId")

        if (treinoId.isNullOrEmpty()) {
            Toast.makeText(
                this,
                "Não foi possível identificar o treino.",
                Toast.LENGTH_LONG
            ).show()

            return
        }

        val exercicio = hashMapOf(
            "nome" to nome,
            "categoria" to categoria,
            "series" to series,
            "repeticoes" to repeticoes,
            "videoUrl" to videoUrl,
            "treinoId" to treinoId,
            "professorId" to professorId,
            "dataCriacao" to FieldValue.serverTimestamp()
        )

        db.collection("exercicios")
            .add(exercicio)
            .addOnSuccessListener {

                Toast.makeText(
                    this,
                    "Exercício adicionado com sucesso!",
                    Toast.LENGTH_SHORT
                ).show()

                finish()
            }
            .addOnFailureListener { erro ->

                Toast.makeText(
                    this,
                    "Erro ao salvar exercício: ${erro.localizedMessage}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }
}
