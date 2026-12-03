
package com.example.uniforgym_telas

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.card.MaterialCardView
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Locale

class AulasActivity : AppCompatActivity() {

    private val bancoAulas = FirebaseFirestore.getInstance()
        .collection("aulas")

    private lateinit var listaAulas: LinearLayout
    private lateinit var tvNenhumaAula: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_aulas)

        setupBottomNavigation("aulas")

        listaAulas = findViewById(R.id.listaAulas)
        tvNenhumaAula = findViewById(R.id.tvNenhumaAula)
    }

    override fun onResume() {
        super.onResume()
        carregarAulas()
    }

    private fun carregarAulas() {

        bancoAulas.get()
            .addOnSuccessListener { resultado ->

                listaAulas.removeAllViews()

                val documentos = resultado.documents

                if (documentos.isEmpty()) {
                    tvNenhumaAula.visibility = View.VISIBLE
                    return@addOnSuccessListener
                }

                tvNenhumaAula.visibility = View.GONE

                val aulasOrdenadas = documentos.sortedBy {
                    it.getString("data") ?: ""
                }

                aulasOrdenadas.forEach { documento ->

                    val aula = documento.data ?: return@forEach

                    val id = documento.id
                    val nome = aula["nome"]?.toString() ?: "Aula"
                    val data = aula["data"]?.toString() ?: ""
                    val inicio = aula["horarioInicio"]?.toString() ?: ""
                    val fim = aula["horarioFim"]?.toString() ?: ""
                    val local = aula["local"]?.toString() ?: ""

                    val capacidade =
                        (aula["capacidade"] as? Number)?.toInt() ?: 50

                    val inscritos =
                        (aula["quantidadeInscritos"] as? Number)?.toInt() ?: 0

                    criarCardAula(
                        id,
                        nome,
                        data,
                        inicio,
                        fim,
                        local,
                        capacidade,
                        inscritos
                    )
                }
            }
            .addOnFailureListener { erro ->
                Toast.makeText(
                    this,
                    "Erro ao carregar aulas: ${erro.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    private fun criarCardAula(
        id: String,
        nome: String,
        data: String,
        inicio: String,
        fim: String,
        local: String,
        capacidade: Int,
        inscritos: Int
    ) {

        val card = MaterialCardView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 16.dp()
            }

            radius = 16.dp().toFloat()
            cardElevation = 0f
            setCardBackgroundColor(Color.rgb(21, 22, 31))
            strokeWidth = 1.dp()
            strokeColor = Color.rgb(35, 40, 58)
            isClickable = true
            isFocusable = true
        }

        val conteudo = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16.dp(), 16.dp(), 16.dp(), 16.dp())
        }

        // Nome da aula
        val titulo = TextView(this).apply {
            text = nome
            setTextColor(Color.WHITE)
            textSize = 18f
            setTypeface(null, Typeface.BOLD)
        }

        // Data
        val dataFormatada = formatarData(data)

        val dia = TextView(this).apply {
            text = dataFormatada
            setTextColor(Color.rgb(154, 160, 174))
            textSize = 13f
            setPadding(0, 8.dp(), 0, 8.dp())
        }

        // Horário
        val horario = TextView(this).apply {
            text = "$inicio - $fim"
            setTextColor(Color.WHITE)
            textSize = 16f
            setTypeface(null, Typeface.BOLD)
        }

        // Local
        val localAula = TextView(this).apply {
            text = "Local: $local"
            setTextColor(Color.rgb(170, 170, 170))
            textSize = 13f
            setPadding(0, 6.dp(), 0, 10.dp())
        }

        // Vagas
        val vagasDisponiveis = capacidade - inscritos

        val status = TextView(this).apply {

            if (vagasDisponiveis > 0) {
                text = "DISPONÍVEL  •  $vagasDisponiveis vagas"
                setTextColor(Color.rgb(0, 255, 136))
            } else {
                text = "LOTADA"
                setTextColor(Color.rgb(255, 68, 68))
            }

            textSize = 11f
            setTypeface(null, Typeface.BOLD)
        }

        val quantidade = TextView(this).apply {
            text = "$inscritos/$capacidade inscritos"
            setTextColor(Color.rgb(170, 170, 170))
            textSize = 12f
            gravity = Gravity.END
        }

        val linhaInferior = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            addView(
                status,
                LinearLayout.LayoutParams(0, -2, 1f)
            )
            addView(quantidade)
        }

        conteudo.addView(titulo)
        conteudo.addView(dia)
        conteudo.addView(horario)
        conteudo.addView(localAula)
        conteudo.addView(linhaInferior)

        card.addView(conteudo)

        card.setOnClickListener {
            val intent = Intent(this, AulasDetalhesActivity::class.java)
            intent.putExtra("aulaId", id)
            intent.putExtra("modoProfessor", false)
            startActivity(intent)
        }

        listaAulas.addView(card)
    }

    private fun formatarData(data: String): String {

        return try {
            val formatoBanco = SimpleDateFormat(
                "yyyy-MM-dd",
                Locale.getDefault()
            )

            val formatoTela = SimpleDateFormat(
                "EEEE, dd/MM/yyyy",
                Locale("pt", "BR")
            )

            val dataConvertida = formatoBanco.parse(data)
            formatoTela.format(dataConvertida!!)
                .replaceFirstChar { it.uppercase() }

        } catch (e: Exception) {
            data
        }
    }

    private fun Int.dp(): Int {
        return (this * resources.displayMetrics.density).toInt()
    }
}
