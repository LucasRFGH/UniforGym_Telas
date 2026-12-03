
package com.example.uniforgym_telas

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import java.util.Locale

class EditarPerfilActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private lateinit var etNome: EditText
    private lateinit var tvAltura: EditText
    private lateinit var tvPeso: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_editar_perfil)

        etNome = findViewById(R.id.etNome)
        tvAltura = findViewById(R.id.tvAltura)
        tvPeso = findViewById(R.id.tvPeso)

        findViewById<View>(R.id.btnVoltar).setOnClickListener {
            finish()
        }

        carregarPerfil()

        // Aumentar altura
        findViewById<View>(R.id.btnAlturaMais).setOnClickListener {
            val valorAtual = tvAltura.text.toString().toIntOrNull() ?: 0

            if (valorAtual < 250) {
                tvAltura.setText((valorAtual + 1).toString())
            }
        }

        // Diminuir altura
        findViewById<View>(R.id.btnAlturaMenos).setOnClickListener {
            val valorAtual = tvAltura.text.toString().toIntOrNull() ?: 0

            if (valorAtual > 0) {
                tvAltura.setText((valorAtual - 1).toString())
            }
        }

        // Aumentar peso
        findViewById<View>(R.id.btnPesoMais).setOnClickListener {
            val valorAtual = lerPeso()

            if (valorAtual != null && valorAtual < 300) {
                tvPeso.setText(formatarPeso(valorAtual + 1.0))
            }
        }

        // Diminuir peso
        findViewById<View>(R.id.btnPesoMenos).setOnClickListener {
            val valorAtual = lerPeso()

            if (valorAtual != null && valorAtual > 0) {
                tvPeso.setText(formatarPeso(valorAtual - 1.0))
            }
        }

        // Salvar alterações
        findViewById<View>(R.id.btnSalvar).setOnClickListener {
            validarESalvar()
        }
    }

    private fun lerPeso(): Double? {
        val texto = tvPeso.text.toString()
            .trim()
            .replace(",", ".")

        return texto.toDoubleOrNull()
    }

    private fun formatarPeso(valor: Double): String {
        return String.format(Locale("pt", "BR"), "%.1f", valor)
    }

    private fun carregarPerfil() {
        val usuario = auth.currentUser
        val uid = usuario?.uid

        if (uid == null) {
            Toast.makeText(
                this,
                "Usuário não autenticado.",
                Toast.LENGTH_SHORT
            ).show()
            finish()
            return
        }

        // Carregar nome da coleção usuarios
        etNome.setText(usuario.displayName ?: "")

        db.collection("usuarios")
            .document(uid)
            .get()
            .addOnSuccessListener { documento ->
                if (documento.exists()) {
                    etNome.setText(
                        documento.getString("nome") ?: usuario.displayName ?: ""
                    )
                }
            }
            .addOnFailureListener {
                Toast.makeText(
                    this,
                    "Erro ao carregar nome: ${it.message}",
                    Toast.LENGTH_LONG
                ).show()
            }

        // Carregar altura e peso da coleção perfil
        db.collection("perfil")
            .document(uid)
            .get()
            .addOnSuccessListener { documento ->

                if (documento.exists()) {
                    val alturaSalva = documento.get("altura") as? Number
                    val pesoSalvo = documento.get("peso") as? Number

                    tvAltura.setText(
                        alturaSalva?.toInt()?.toString() ?: ""
                    )

                    tvPeso.setText(
                        pesoSalvo?.toDouble()?.let { formatarPeso(it) } ?: ""
                    )
                } else {
                    tvAltura.setText("")
                    tvPeso.setText("")
                }
            }
            .addOnFailureListener {
                Toast.makeText(
                    this,
                    "Erro ao carregar medidas: ${it.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    private fun validarESalvar() {
        val nome = etNome.text.toString().trim()
        val altura = tvAltura.text.toString().trim().toIntOrNull()
        val peso = lerPeso()

        if (nome.length < 2) {
            etNome.error = "Insira um nome válido"
            return
        }

        if (altura == null || altura !in 50..250) {
            tvAltura.error = "Informe uma altura válida"
            Toast.makeText(
                this,
                "Informe uma altura entre 50 e 250 cm.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        if (peso == null || peso <= 0 || peso > 300) {
            tvPeso.error = "Informe um peso válido"
            Toast.makeText(
                this,
                "Informe um peso maior que 0 e até 300 kg.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        salvarNoFirestore(nome, altura, peso)
    }

    private fun salvarNoFirestore(
        nome: String,
        altura: Int,
        peso: Double
    ) {
        val usuario = auth.currentUser
        val uid = usuario?.uid

        if (uid == null) {
            Toast.makeText(
                this,
                "Usuário não autenticado.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val dadosUsuario = hashMapOf<String, Any>(
            "nome" to nome
        )

        val dadosPerfil = hashMapOf<String, Any>(
            "altura" to altura,
            "peso" to peso
        )

        // Salva nome e medidas no Firestore
        val lote = db.batch()

        val referenciaUsuario = db.collection("usuarios").document(uid)
        val referenciaPerfil = db.collection("perfil").document(uid)

        lote.set(
            referenciaUsuario,
            dadosUsuario,
            SetOptions.merge()
        )

        lote.set(
            referenciaPerfil,
            dadosPerfil,
            SetOptions.merge()
        )

        lote.commit()
            .addOnSuccessListener {

                // Atualiza também o nome do Firebase Authentication
                val atualizacao = UserProfileChangeRequest.Builder()
                    .setDisplayName(nome)
                    .build()

                usuario.updateProfile(atualizacao)
                    .addOnCompleteListener { tarefa ->

                        if (tarefa.isSuccessful) {
                            Toast.makeText(
                                this,
                                "Perfil atualizado com sucesso!",
                                Toast.LENGTH_SHORT
                            ).show()
                            finish()
                        } else {
                            Toast.makeText(
                                this,
                                "Dados salvos, mas não foi possível atualizar o nome de exibição.",
                                Toast.LENGTH_LONG
                            ).show()
                            finish()
                        }
                    }
            }
            .addOnFailureListener {
                Toast.makeText(
                    this,
                    "Erro ao salvar: ${it.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }
}
