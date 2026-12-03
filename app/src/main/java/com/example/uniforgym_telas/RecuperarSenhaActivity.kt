package com.example.uniforgym_telas

import android.os.Bundle
import android.util.Patterns
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class RecuperarSenhaActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_recuperar_senha)

        // Inicializar Firebase
        auth = FirebaseAuth.getInstance()

        // Componentes do XML
        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etNovaSenha = findViewById<EditText>(R.id.etNovaSenha)
        val btnCriar = findViewById<Button>(R.id.btnCriar)

        // Botão para recuperar senha
        btnCriar.setOnClickListener {

            val email = etEmail.text.toString().trim()
            val novaSenha = etNovaSenha.text.toString()

            val msgSenha =
                "A senha deve ter pelo menos 8 caracteres, incluindo um número e uma letra maiúscula."

            // Verificar campos vazios
            if (email.isEmpty() || novaSenha.isEmpty()) {

                mostrarMensagem("Preencha todos os campos!")

                // Validar e-mail
            } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {

                etEmail.error = "Digite um e-mail válido!"

                // Validar nova senha
            } else if (
                novaSenha.length < 8 ||
                !novaSenha.any { it.isDigit() } ||
                !novaSenha.any { it.isUpperCase() }
            ) {

                etNovaSenha.error = msgSenha
                mostrarMensagem(msgSenha)

            } else {

                btnCriar.isEnabled = false

                // Enviar e-mail de recuperação
                auth.sendPasswordResetEmail(email)
                    .addOnCompleteListener { task ->

                        btnCriar.isEnabled = true

                        if (task.isSuccessful) {

                            mostrarMensagem(
                                "E-mail de recuperação enviado! " +
                                        "Acesse sua caixa de entrada para redefinir a senha."
                            )

                            finish()

                        } else {

                            val erro = task.exception?.localizedMessage
                                ?: "Não foi possível enviar o e-mail."

                            mostrarMensagem("Erro: $erro")
                        }
                    }
            }
        }
    }

    // Exibir mensagens
    private fun mostrarMensagem(mensagem: String) {

        Toast.makeText(
            this,
            mensagem,
            Toast.LENGTH_LONG
        ).show()
    }
}