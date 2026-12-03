
package com.example.uniforgym_telas

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Calendar

class AdicionarAulaActivity : AppCompatActivity() {

    private val bancoAulas = FirebaseFirestore.getInstance()
        .collection("aulas")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_adicionar_aula)

        val btnVoltar = findViewById<View>(R.id.btnVoltar)
        val etNome = findViewById<EditText>(R.id.campoNome)
        val etInstrutor = findViewById<EditText>(R.id.campoInstrutor)
        val tvData = findViewById<TextView>(R.id.campoData)
        val etLocal = findViewById<EditText>(R.id.campoLocal)
        val etInicio = findViewById<EditText>(R.id.campoInicio)
        val etFim = findViewById<EditText>(R.id.campoFim)
        val btnSalvar = findViewById<View>(R.id.btnSalvar)

        var dataSelecionada = ""

        btnVoltar.setOnClickListener {
            finish()
        }

        // Seleção da data
        tvData.setOnClickListener {
            val cal = Calendar.getInstance()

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

        // Salvar aula no Firestore
        btnSalvar.setOnClickListener {

            val nome = etNome.text.toString().trim()
            val instrutor = etInstrutor.text.toString().trim()
            val local = etLocal.text.toString().trim()
            val inicio = etInicio.text.toString().trim()
            val fim = etFim.text.toString().trim()

            // Validação dos campos
            if (nome.isEmpty() || instrutor.isEmpty() ||
                dataSelecionada.isEmpty() || local.isEmpty() ||
                inicio.isEmpty() || fim.isEmpty()
            ) {
                Toast.makeText(
                    this,
                    "Preencha todos os campos!",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            btnSalvar.isEnabled = false

            // ID automático do documento
            val id = bancoAulas.document().id

            // Dados da aula
            val aula = hashMapOf(
                "id" to id,
                "nome" to nome,
                "instrutor" to instrutor,
                "data" to dataSelecionada,
                "local" to local,
                "horarioInicio" to inicio,
                "horarioFim" to fim,
                "capacidade" to 50,
                "quantidadeInscritos" to 0,
                "professorId" to FirebaseAuth.getInstance()
                    .currentUser?.uid
            )

            bancoAulas.document(id)
                .set(aula)
                .addOnSuccessListener {

                    Toast.makeText(
                        this,
                        "Aula \"$nome\" adicionada com sucesso!",
                        Toast.LENGTH_SHORT
                    ).show()

                    finish()
                }
                .addOnFailureListener { erro ->

                    btnSalvar.isEnabled = true

                    Toast.makeText(
                        this,
                        "Erro ao salvar aula: ${erro.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
        }
    }
}
