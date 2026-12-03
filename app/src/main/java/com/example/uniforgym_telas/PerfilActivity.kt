
package com.example.uniforgym_telas

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class PerfilActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private lateinit var tvNomePerfil: TextView
    private lateinit var tvPesoPerfil: TextView
    private lateinit var tvAlturaPerfil: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_perfil)

        tvNomePerfil = findViewById(R.id.tvNomePerfil)
        tvPesoPerfil = findViewById(R.id.tvPesoPerfil)
        tvAlturaPerfil = findViewById(R.id.tvAlturaPerfil)

        findViewById<View>(R.id.btnConfig).setOnClickListener {
            startActivity(Intent(this, ConfiguracoesActivity::class.java))
        }

        findViewById<View>(R.id.btnVoltar).setOnClickListener {
            finish()
        }

        findViewById<View>(R.id.ivEditarPerfil).setOnClickListener {
            startActivity(Intent(this, EditarPerfilActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        carregarPerfil()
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
            return
        }

        // Nome vem da coleção usuarios
        tvNomePerfil.text = usuario.displayName ?: ""

        db.collection("usuarios")
            .document(uid)
            .get()
            .addOnSuccessListener { documento ->

                if (documento.exists()) {
                    val nome = documento.getString("nome")

                    tvNomePerfil.text = nome
                        ?.takeIf { it.isNotBlank() }
                        ?: usuario.displayName.orEmpty()
                }
            }
            .addOnFailureListener { erro ->
                Toast.makeText(
                    this,
                    "Erro ao carregar nome: ${erro.message}",
                    Toast.LENGTH_LONG
                ).show()
            }

        // Altura e peso vêm da coleção perfil
        db.collection("perfil")
            .document(uid)
            .get()
            .addOnSuccessListener { documento ->

                if (documento.exists()) {

                    val altura = documento.get("altura") as? Number
                    val peso = documento.get("peso") as? Number

                    // Altura
                    if (altura != null) {
                        tvAlturaPerfil.text = "${altura.toInt()} cm"
                        tvAlturaPerfil.visibility = View.VISIBLE
                    } else {
                        tvAlturaPerfil.text = ""
                        tvAlturaPerfil.visibility = View.GONE
                    }

                    // Peso
                    if (peso != null) {
                        val pesoFormatado = String.format(
                            java.util.Locale("pt", "BR"),
                            "%.1f",
                            peso.toDouble()
                        )

                        tvPesoPerfil.text = "$pesoFormatado kg"
                        tvPesoPerfil.visibility = View.VISIBLE
                    } else {
                        tvPesoPerfil.text = ""
                        tvPesoPerfil.visibility = View.GONE
                    }

                } else {
                    tvAlturaPerfil.text = ""
                    tvPesoPerfil.text = ""

                    tvAlturaPerfil.visibility = View.GONE
                    tvPesoPerfil.visibility = View.GONE
                }
            }
            .addOnFailureListener { erro ->
                Toast.makeText(
                    this,
                    "Erro ao carregar medidas: ${erro.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }
}
