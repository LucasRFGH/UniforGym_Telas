
package com.example.uniforgym_telas

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore

class EditarExercicioProfActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()

    private lateinit var campoNome: EditText
    private lateinit var campoCategoria: EditText
    private lateinit var campoSeries: EditText
    private lateinit var campoRepeticoes: EditText
    private lateinit var campoLinkVideo: EditText

    private var treinoId: String = ""
    private var exercicioId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_editar_exercicio_prof)

        treinoId = intent.getStringExtra("treinoId").orEmpty()

        campoNome = findViewById(R.id.campoSelecionarExercicio)
        campoCategoria = findViewById(R.id.campoCategoria)
        campoSeries = findViewById(R.id.campoSeries)
        campoRepeticoes = findViewById(R.id.campoRepeticoes)
        campoLinkVideo = findViewById(R.id.campoLinkVideo)

        val btnVoltar = findViewById<View>(R.id.btnVoltar)
        val btnSalvar = findViewById<View>(R.id.btnSalvar)

        btnVoltar.setOnClickListener {
            finish()
        }

        // O campo de nome funciona como seletor de exercícios.
        campoNome.isFocusable = false
        campoNome.isClickable = true
        campoNome.setOnClickListener {
            carregarExercicios()
        }

        if (treinoId.isEmpty()) {
            Toast.makeText(this, "Treino não identificado.", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        carregarExercicios()

        btnSalvar.setOnClickListener {
            salvarExercicio()
        }
    }

    private fun carregarExercicios() {
        db.collection("exercicios")
            .whereEqualTo("treinoId", treinoId)
            .get()
            .addOnSuccessListener { documentos ->

                if (documentos.isEmpty) {
                    Toast.makeText(
                        this,
                        "Nenhum exercício encontrado neste treino.",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@addOnSuccessListener
                }

                val exercicios = documentos.documents

                val nomes = exercicios.map { documento ->
                    documento.getString("nome") ?: "Exercício sem nome"
                }

                AlertDialog.Builder(this)
                    .setTitle("Selecione um exercício")
                    .setItems(nomes.toTypedArray()) { _, posicao ->

                        val documento = exercicios[posicao]

                        exercicioId = documento.id

                        campoNome.setText(
                            documento.getString("nome") ?: ""
                        )

                        campoCategoria.setText(
                            documento.getString("categoria") ?: ""
                        )

                        campoSeries.setText(
                            documento.getLong("series")?.toString() ?: ""
                        )

                        campoRepeticoes.setText(
                            documento.getLong("repeticoes")?.toString() ?: ""
                        )

                        campoLinkVideo.setText(
                            documento.getString("videoUrl") ?: ""
                        )
                    }
                    .setNegativeButton("Cancelar", null)
                    .show()
            }
            .addOnFailureListener {
                Toast.makeText(
                    this,
                    "Erro ao carregar exercícios.",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }

    private fun salvarExercicio() {

        val id = exercicioId

        if (id == null) {
            Toast.makeText(
                this,
                "Selecione um exercício primeiro.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val categoria = campoCategoria.text.toString().trim()
        val series = campoSeries.text.toString().trim().toLongOrNull()
        val repeticoes = campoRepeticoes.text.toString().trim().toLongOrNull()
        val videoUrl = campoLinkVideo.text.toString().trim()

        if (series == null || repeticoes == null ||
            series <= 0 || repeticoes <= 0
        ) {
            Toast.makeText(
                this,
                "Informe valores válidos para séries e repetições.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val dadosAtualizados = mapOf(
            "categoria" to categoria,
            "series" to series,
            "repeticoes" to repeticoes,
            "videoUrl" to videoUrl
        )

        db.collection("exercicios")
            .document(id)
            .update(dadosAtualizados)
            .addOnSuccessListener {
                Toast.makeText(
                    this,
                    "Exercício atualizado com sucesso!",
                    Toast.LENGTH_SHORT
                ).show()
                finish()
            }
            .addOnFailureListener {
                Toast.makeText(
                    this,
                    "Erro ao atualizar exercício.",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }
}
