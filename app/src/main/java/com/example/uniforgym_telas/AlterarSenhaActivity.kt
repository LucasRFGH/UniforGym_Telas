package com.example.uniforgym_telas

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth

class AlterarSenhaActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_alterar_senha)

        // Inicializar Firebase
        auth = FirebaseAuth.getInstance()

        // Componentes do XML
        val etSenhaAtual =
            findViewById<EditText>(R.id.etSenhaAtual)

        val etNovaSenha =
            findViewById<EditText>(R.id.etNovaSenha)

        val etConfirmarSenha =
            findViewById<EditText>(R.id.etConfirmarSenha)

        val btnConfirmar =
            findViewById<Button>(R.id.btnConfirmar)

        // Botão voltar
        // Considere btnVoltar como ImageButton ou Button no XML.
        val btnVoltar = findViewById<android.view.View>(R.id.btnVoltar)

        btnVoltar.setOnClickListener {
            finish()
        }

        // Botão confirmar
        btnConfirmar.setOnClickListener {

            val senhaAtual = etSenhaAtual.text.toString()
            val novaSenha = etNovaSenha.text.toString()
            val confirmarSenha = etConfirmarSenha.text.toString()

            val msgSenha =
                "A senha deve ter pelo menos 8 caracteres, incluindo um número e uma letra maiúscula."

            // Verificar campos vazios
            if (
                senhaAtual.isEmpty() ||
                novaSenha.isEmpty() ||
                confirmarSenha.isEmpty()
            ) {

                mostrarMensagem("Preencha todos os campos!")

                // Verificar tamanho e requisitos da senha
            } else if (
                novaSenha.length < 8 ||
                !novaSenha.any { it.isDigit() } ||
                !novaSenha.any { it.isUpperCase() }
            ) {

                etNovaSenha.error = msgSenha
                mostrarMensagem(msgSenha)

                // Verificar confirmação da senha
            } else if (novaSenha != confirmarSenha) {

                etConfirmarSenha.error = "As senhas não coincidem!"
                mostrarMensagem("A confirmação da senha está incorreta.")

                // Verificar se a nova senha é diferente da atual
            } else if (senhaAtual == novaSenha) {

                etNovaSenha.error = "Digite uma senha diferente da atual!"
                mostrarMensagem("A nova senha deve ser diferente da atual.")

            } else {

                btnConfirmar.isEnabled = false

                alterarSenha(
                    senhaAtual,
                    novaSenha,
                    btnConfirmar
                )
            }
        }
    }

    // Função para alterar a senha no Firebase
    private fun alterarSenha(
        senhaAtual: String,
        novaSenha: String,
        btnConfirmar: Button
    ) {

        val usuario = auth.currentUser

        if (usuario == null) {

            btnConfirmar.isEnabled = true
            mostrarMensagem("Usuário não está autenticado.")
            return
        }

        val email = usuario.email

        if (email.isNullOrEmpty()) {

            btnConfirmar.isEnabled = true
            mostrarMensagem("Não foi possível identificar o e-mail.")
            return
        }

        // Reautenticar usuário com a senha atual
        val credencial = EmailAuthProvider.getCredential(
            email,
            senhaAtual
        )

        usuario.reauthenticate(credencial)
            .addOnCompleteListener { autenticacao ->

                if (autenticacao.isSuccessful) {

                    // Atualizar senha
                    usuario.updatePassword(novaSenha)
                        .addOnCompleteListener { resultado ->

                            btnConfirmar.isEnabled = true

                            if (resultado.isSuccessful) {

                                mostrarMensagem(
                                    "Senha alterada com sucesso!"
                                )

                                finish()

                            } else {

                                mostrarMensagem(
                                    "Erro ao alterar senha: " +
                                            (resultado.exception?.localizedMessage
                                                ?: "Erro desconhecido.")
                                )
                            }
                        }

                } else {

                    btnConfirmar.isEnabled = true

                    mostrarMensagem(
                        "A senha atual está incorreta."
                    )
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