package com.example.uniforgym_telas

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Calendar

class TelaInicialActivity : AppCompatActivity() {

    private val db by lazy {
        FirebaseFirestore.getInstance()
    }

    private val auth by lazy {
        FirebaseAuth.getInstance()
    }

    private var ultimoTreinoId: String? = null

    private lateinit var tvTreinoTitle: TextView
    private lateinit var tvTreinoSubtitle: TextView
    private lateinit var btnIniciar: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_tela_inicial)

        setupBottomNavigation("inicio")

        tvTreinoTitle = findViewById(R.id.tvTreinoTitle)
        tvTreinoSubtitle = findViewById(R.id.tvTreinoSubtitle)
        btnIniciar = findViewById(R.id.btnIniciar)

        btnIniciar.isEnabled = false

        tvTreinoSubtitle.text = obterDiaAtual()

        carregarUltimoTreino()

        btnIniciar.setOnClickListener {
            val treinoId = ultimoTreinoId

            if (treinoId != null) {
                val intent = Intent(this, TreinoDetalheActivity::class.java)
                intent.putExtra("treinoId", treinoId)
                startActivity(intent)
            }
        }

        val tvComments1 = findViewById<View>(R.id.tvComments1)

        tvComments1?.setOnClickListener {
            val intent = Intent(this, ComentarioActivity::class.java)
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()

        if (::tvTreinoTitle.isInitialized) {
            carregarUltimoTreino()
        }
    }

    private fun carregarUltimoTreino() {

        val alunoId = auth.currentUser?.uid

        if (alunoId == null) {
            mostrarTreinoVazio()
            return
        }

        db.collection("ultimo_treino_aluno")
            .document(alunoId)
            .get()
            .addOnSuccessListener { documento ->

                if (!documento.exists()) {
                    mostrarTreinoVazio()
                    return@addOnSuccessListener
                }

                val treinoId = documento.getString("treinoId")

                if (treinoId.isNullOrEmpty()) {
                    mostrarTreinoVazio()
                    return@addOnSuccessListener
                }

                db.collection("treinos")
                    .document(treinoId)
                    .get()
                    .addOnSuccessListener { treino ->

                        if (!treino.exists()) {
                            mostrarTreinoVazio()
                            return@addOnSuccessListener
                        }

                        ultimoTreinoId = treinoId

                        tvTreinoTitle.text =
                            treino.getString("nome") ?: "Treino"

                        btnIniciar.isEnabled = true
                    }
                    .addOnFailureListener {
                        mostrarTreinoVazio()
                    }
            }
            .addOnFailureListener {
                mostrarTreinoVazio()
            }
    }

    private fun mostrarTreinoVazio() {

        ultimoTreinoId = null

        tvTreinoTitle.text = "Nenhum treino aberto recentemente"
        btnIniciar.isEnabled = false
    }

    private fun obterDiaAtual(): String {

        val dias = arrayOf(
            "DOMINGO",
            "SEGUNDA-FEIRA",
            "TERÇA-FEIRA",
            "QUARTA-FEIRA",
            "QUINTA-FEIRA",
            "SEXTA-FEIRA",
            "SÁBADO"
        )

        val dia = Calendar.getInstance()
            .get(Calendar.DAY_OF_WEEK)

        return dias[dia - 1]
    }
}
