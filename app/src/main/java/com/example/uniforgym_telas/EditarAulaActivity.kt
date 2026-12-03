
package com.example.uniforgym_telas

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Calendar

class EditarAulaActivity : AppCompatActivity() {

    private val bancoAulas = FirebaseFirestore.getInstance()
        .collection("aulas")

    private var aulaId = ""
    private var dataSelecionada = ""

    private lateinit var etNome: EditText
    private lateinit var etInstrutor: EditText
    private lateinit var tvData: TextView
    private lateinit var etLocal: EditText
    private lateinit var etInicio: EditText
    private lateinit var etFim: EditText
    private lateinit var btnSalvar: View

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_editar_aula)

        val btnVoltar = findViewById<View>(R.id.btnVoltar)

        etNome = findViewById(R.id.campoNome)
        etInstrutor = findViewById(R.id.campoInstrutor)
        tvData = findViewById(R.id.campoData)
        etLocal = findViewById(R.id.campoLocal)
        etInicio = findViewById(R.id.campoInicio)
        etFim = findViewById(R.id.campoFim)
        btnSalvar = findViewById(R.id.btnSalvar)

        btnVoltar.setOnClickListener {
            finish()
        }

        // Recupera o ID enviado pela tela anterior
        aulaId = intent.getStringExtra("aulaId").orEmpty()

        if (aulaId.isEmpty()) {
            Toast.makeText(
                this,
                "Não foi possível identificar a aula.",
                Toast.LENGTH_SHORT
            ).show()
            finish()
            return
        }

        carregarAula()

        // Selecionar outra data
        tvData.setOnClickListener {
            abrirSeletorData()
        }

        btnSalvar.setOnClickListener {
            salvarAlteracoes()
        }
    }

    private fun carregarAula() {

        btnSalvar.isEnabled = false

        bancoAulas.document(aulaId)
            .get()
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

                etNome.setText(documento.getString("nome") ?: "")
                etInstrutor.setText(documento.getString("instrutor") ?: "")
                etLocal.setText(documento.getString("local") ?: "")
                etInicio.setText(documento.getString("horarioInicio") ?: "")
                etFim.setText(documento.getString("horarioFim") ?: "")

                dataSelecionada = documento.getString("data") ?: ""

                if (dataSelecionada.isNotEmpty()) {
                    val partes = dataSelecionada.split("-")

                    if (partes.size == 3) {
                        tvData.text =
                            "${partes[2]}/${partes[1]}/${partes[0]}"
                    }
                }

                btnSalvar.isEnabled = true
            }
            .addOnFailureListener { erro ->

                Toast.makeText(
                    this,
                    "Erro ao carregar aula: ${erro.message}",
                    Toast.LENGTH_LONG
                ).show()

                finish()
            }
    }

    private fun abrirSeletorData() {

        val cal = Calendar.getInstance()

        if (dataSelecionada.isNotEmpty()) {
            val partes = dataSelecionada.split("-")

            if (partes.size == 3) {
                cal.set(
                    partes[0].toInt(),
                    partes[1].toInt() - 1,
                    partes[2].toInt()
                )
            }
        }

        DatePickerDialog(
            this,
            { _, ano, mes, dia ->

                dataSelecionada = String.format(
                    "%04d-%02d-%02d",
                    ano,
                    mes + 1,
                    dia
                )

                tvData.text = String.format(
                    "%02d/%02d/%04d",
                    dia,
                    mes + 1,
                    ano
                )
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun salvarAlteracoes() {

        val nome = etNome.text.toString().trim()
        val instrutor = etInstrutor.text.toString().trim()
        val local = etLocal.text.toString().trim()
        val inicio = etInicio.text.toString().trim()
        val fim = etFim.text.toString().trim()

        if (nome.isEmpty() || instrutor.isEmpty() ||
            dataSelecionada.isEmpty() || local.isEmpty() ||
            inicio.isEmpty() || fim.isEmpty()
        ) {
            Toast.makeText(
                this,
                "Preencha todos os campos!",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        btnSalvar.isEnabled = false

        val atualizacoes = hashMapOf<String, Any>(
            "nome" to nome,
            "instrutor" to instrutor,
            "data" to dataSelecionada,
            "local" to local,
            "horarioInicio" to inicio,
            "horarioFim" to fim
        )

        bancoAulas.document(aulaId)
            .update(atualizacoes)
            .addOnSuccessListener {

                Toast.makeText(
                    this,
                    "Aula atualizada com sucesso!",
                    Toast.LENGTH_SHORT
                ).show()

                finish()
            }
            .addOnFailureListener { erro ->

                btnSalvar.isEnabled = true

                Toast.makeText(
                    this,
                    "Erro ao atualizar aula: ${erro.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }
}
