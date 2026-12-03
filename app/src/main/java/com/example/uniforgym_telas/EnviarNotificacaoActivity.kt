
package com.example.uniforgym_telas

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.chip.Chip
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

class EnviarNotificacaoActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private lateinit var etTitle: EditText
    private lateinit var etMessage: EditText
    private lateinit var btnSalvar: Button

    private lateinit var chipTodos: Chip
    private lateinit var chipAlunos: Chip
    private lateinit var chipProfessores: Chip
    private lateinit var chipAdministradores: Chip

    // Público selecionado. "todos" é o padrão.
    private var destinatarioSelecionado = "todos"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.enviar_notificacao)

        val btnVoltar = findViewById<Button>(R.id.button3)

        etTitle = findViewById(R.id.etTitle)
        etMessage = findViewById(R.id.etMessage)
        btnSalvar = findViewById(R.id.button5)

        chipTodos = findViewById(R.id.chip)
        chipAlunos = findViewById(R.id.chip2)
        chipProfessores = findViewById(R.id.chip3)
        chipAdministradores = findViewById(R.id.chip4)

        val textoTodos = findViewById<TextView>(R.id.textView10)
        val textoAlunos = findViewById<TextView>(R.id.textView11)
        val textoProfessores = findViewById<TextView>(R.id.textView12)
        val textoAdministradores = findViewById<TextView>(R.id.textView13)

        btnVoltar.setOnClickListener {
            finish()
        }

        // Permite selecionar uma única opção.
        chipTodos.setOnClickListener { selecionarDestinatario("todos") }
        chipAlunos.setOnClickListener { selecionarDestinatario("aluno") }
        chipProfessores.setOnClickListener { selecionarDestinatario("professor") }
        chipAdministradores.setOnClickListener {
            selecionarDestinatario("administrador")
        }

        // Os textos também podem ser clicados.
        textoTodos.setOnClickListener { selecionarDestinatario("todos") }
        textoAlunos.setOnClickListener { selecionarDestinatario("aluno") }
        textoProfessores.setOnClickListener { selecionarDestinatario("professor") }
        textoAdministradores.setOnClickListener {
            selecionarDestinatario("administrador")
        }

        // Seleção inicial.
        selecionarDestinatario("todos")

        btnSalvar.setOnClickListener {
            salvarNotificacao()
        }
    }

    private fun selecionarDestinatario(destinatario: String) {
        destinatarioSelecionado = destinatario

        chipTodos.isChecked = destinatario == "todos"
        chipAlunos.isChecked = destinatario == "aluno"
        chipProfessores.isChecked = destinatario == "professor"
        chipAdministradores.isChecked = destinatario == "administrador"
    }

    private fun salvarNotificacao() {
        val titulo = etTitle.text.toString().trim()
        val mensagem = etMessage.text.toString().trim()

        if (titulo.isEmpty() || mensagem.isEmpty()) {
            Toast.makeText(
                this,
                "Preencha o título e a mensagem!",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val professorId = auth.currentUser?.uid

        if (professorId == null) {
            Toast.makeText(
                this,
                "Faça login novamente para continuar.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        btnSalvar.isEnabled = false

        val notificacao = hashMapOf(
            "titulo" to titulo,
            "mensagem" to mensagem,
            "professorId" to professorId,
            "destinatario" to destinatarioSelecionado,
            "dataEnvio" to FieldValue.serverTimestamp()
        )

        db.collection("notificacoes")
            .add(notificacao)
            .addOnSuccessListener {
                Toast.makeText(
                    this,
                    "Notificação salva com sucesso!",
                    Toast.LENGTH_SHORT
                ).show()

                finish()
            }
            .addOnFailureListener { erro ->
                btnSalvar.isEnabled = true

                Toast.makeText(
                    this,
                    "Erro ao salvar: ${erro.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }
}
