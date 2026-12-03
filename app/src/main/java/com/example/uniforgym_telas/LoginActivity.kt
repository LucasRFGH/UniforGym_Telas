
package com.example.uniforgym_telas

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class LoginActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)

        // Inicializar Firebase
        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        // Componentes do XML
        val etLogin = findViewById<EditText>(R.id.editTextLogin)
        val etSenha = findViewById<EditText>(R.id.editTextSenha)

        val btnEntrar = findViewById<Button>(R.id.btnEntrar)

        val tvCriarConta = findViewById<TextView>(R.id.textView)
        val tvRecuperarSenha = findViewById<TextView>(R.id.textView2)

        // Botão Entrar
        btnEntrar.setOnClickListener {

            val identificador = etLogin.text.toString().trim()
            val senha = etSenha.text.toString()

            if (identificador.isEmpty() || senha.isEmpty()) {
                mostrarMensagem("Preencha todos os campos!")
            } else {
                btnEntrar.isEnabled = false

                if (Patterns.EMAIL_ADDRESS.matcher(identificador).matches()) {
                    realizarLogin(identificador, senha, btnEntrar)
                } else {
                    db.collection("usuarios")
                        .whereEqualTo("nome", identificador)
                        .limit(1)
                        .get()
                        .addOnSuccessListener { documentos ->

                            if (!documentos.isEmpty) {

                                val email = documentos.documents[0]
                                    .getString("email")

                                if (!email.isNullOrEmpty()) {
                                    realizarLogin(email, senha, btnEntrar)
                                } else {
                                    btnEntrar.isEnabled = true
                                    mostrarMensagem("E-mail não encontrado.")
                                }

                            } else {
                                btnEntrar.isEnabled = true
                                mostrarMensagem("Usuário não encontrado.")
                            }
                        }
                        .addOnFailureListener {
                            btnEntrar.isEnabled = true
                            mostrarMensagem("Erro ao consultar usuário.")
                        }
                }
            }
        }

        // Ir para cadastro
        tvCriarConta.setOnClickListener {
            val intent = Intent(this, CadastroActivity::class.java)
            startActivity(intent)
        }

        // Recuperar senha
        tvRecuperarSenha.setOnClickListener {

            val email = etLogin.text.toString().trim()

            if (email.isEmpty()) {
                etLogin.error = "Informe seu e-mail!"
            } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                etLogin.error = "Digite um e-mail válido!"
            } else {
                auth.sendPasswordResetEmail(email)
                    .addOnCompleteListener { task ->

                        if (task.isSuccessful) {
                            mostrarMensagem("E-mail de recuperação enviado!")
                        } else {
                            mostrarMensagem(
                                "Não foi possível enviar o e-mail de recuperação."
                            )
                        }
                    }
            }
        }
    }

    // Realizar autenticação no Firebase
    private fun realizarLogin(
        email: String,
        senha: String,
        btnEntrar: Button
    ) {

        auth.signInWithEmailAndPassword(email, senha)
            .addOnCompleteListener(this) { task ->

                if (task.isSuccessful) {

                    val usuario = auth.currentUser
                    val emailUsuario = usuario?.email
                        ?.trim()
                        ?.lowercase()

                    if (usuario == null || emailUsuario.isNullOrEmpty()) {
                        btnEntrar.isEnabled = true
                        mostrarMensagem("Não foi possível identificar o usuário.")
                        auth.signOut()
                        return@addOnCompleteListener
                    }

                    // Verificar domínio de professor
                    if (emailUsuario.endsWith("@prof.com.br")) {
                        btnEntrar.isEnabled = true
                        abrirTelaProfessor()
                        return@addOnCompleteListener
                    }

                    // Consultar tipo no Firestore
                    db.collection("usuarios")
                        .document(usuario.uid)
                        .get()
                        .addOnSuccessListener { documento ->

                            btnEntrar.isEnabled = true

                            if (documento.exists()) {

                                val tipo = documento.getString("tipo")
                                    ?.trim()
                                    ?.lowercase()

                                when (tipo) {
                                    "aluno" -> abrirTelaAluno()
                                    "professor" -> abrirTelaProfessor()

                                    else -> {
                                        mostrarMensagem("Tipo de usuário inválido.")
                                        auth.signOut()
                                    }
                                }

                            } else {
                                mostrarMensagem("Perfil do usuário não encontrado.")
                                auth.signOut()
                            }
                        }
                        .addOnFailureListener {

                            btnEntrar.isEnabled = true
                            mostrarMensagem(
                                "Erro ao consultar o perfil do usuário."
                            )
                            auth.signOut()
                        }

                } else {
                    btnEntrar.isEnabled = true
                    mostrarMensagem("E-mail ou senha incorretos.")
                }
            }
    }

    // Abrir tela do professor
    private fun abrirTelaProfessor() {
        mostrarMensagem("Login realizado com sucesso!")

        val intent = Intent(this, TelaInicialProfActivity::class.java)
        startActivity(intent)
        finish()
    }

    // Abrir tela do aluno
    private fun abrirTelaAluno() {
        mostrarMensagem("Login realizado com sucesso!")

        val intent = Intent(this, TelaInicialActivity::class.java)
        startActivity(intent)
        finish()
    }

    // Exibir mensagens
    private fun mostrarMensagem(mensagem: String) {
        Toast.makeText(this, mensagem, Toast.LENGTH_SHORT).show()
    }
}
