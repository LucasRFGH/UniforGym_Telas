
package com.example.uniforgym_telas

import android.os.Bundle
import android.util.Patterns
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.userProfileChangeRequest
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

class CadastroActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_cadastro)

        // Inicializar Firebase
        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        val etNome = findViewById<EditText>(R.id.etNome)
        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etSenha = findViewById<EditText>(R.id.etSenha)
        val btnCriar = findViewById<Button>(R.id.btnCriar)

        btnCriar.setOnClickListener {

            val nome = etNome.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val senha = etSenha.text.toString()

            val msgSenha =
                "A senha deve ter pelo menos 8 caracteres, incluindo um número e uma letra maiúscula."

            // Verificar campos vazios
            if (nome.isEmpty() || email.isEmpty() || senha.isEmpty()) {

                Toast.makeText(
                    this,
                    "Preencha todos os campos!",
                    Toast.LENGTH_SHORT
                ).show()

                // Validar e-mail
            } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {

                etEmail.error = "Digite um e-mail válido!"

                // Validar senha
            } else if (
                senha.length < 8 ||
                !senha.any { it.isDigit() } ||
                !senha.any { it.isUpperCase() }
            ) {

                etSenha.error = msgSenha

                Toast.makeText(
                    this,
                    msgSenha,
                    Toast.LENGTH_SHORT
                ).show()

            } else {

                btnCriar.isEnabled = false

                // Criar conta no Firebase Authentication
                auth.createUserWithEmailAndPassword(email, senha)
                    .addOnCompleteListener(this) { task ->

                        if (task.isSuccessful) {

                            val usuario = auth.currentUser

                            if (usuario == null) {
                                btnCriar.isEnabled = true
                                Toast.makeText(
                                    this,
                                    "Conta criada, mas não foi possível obter os dados do usuário.",
                                    Toast.LENGTH_LONG
                                ).show()
                                return@addOnCompleteListener
                            }

                            // Atualizar nome no perfil do Authentication
                            val perfil = userProfileChangeRequest {
                                displayName = nome
                            }

                            usuario.updateProfile(perfil)
                                .addOnCompleteListener {

                                    // Preparar dados para o Firestore
                                    val dadosUsuario = hashMapOf(
                                        "uid" to usuario.uid,
                                        "nome" to nome,
                                        "email" to email,
                                        "tipo" to "aluno",
                                        "dataCadastro" to FieldValue.serverTimestamp()
                                    )

                                    // Salvar na coleção usuarios
                                    db.collection("usuarios")
                                        .document(usuario.uid)
                                        .set(dadosUsuario)
                                        .addOnSuccessListener {

                                            btnCriar.isEnabled = true

                                            Toast.makeText(
                                                this,
                                                "Conta criada com sucesso!",
                                                Toast.LENGTH_SHORT
                                            ).show()

                                            finish()
                                        }
                                        .addOnFailureListener { erro ->

                                            btnCriar.isEnabled = true

                                            Toast.makeText(
                                                this,
                                                "Conta criada, mas houve erro ao salvar no banco: ${erro.localizedMessage}",
                                                Toast.LENGTH_LONG
                                            ).show()
                                        }
                                }

                        } else {

                            btnCriar.isEnabled = true

                            val erro = task.exception?.message
                                ?: "Erro ao criar conta."

                            Toast.makeText(
                                this,
                                "Erro no cadastro: $erro",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
            }
        }
    }
}
