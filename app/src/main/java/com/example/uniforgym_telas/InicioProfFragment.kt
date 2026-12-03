
package com.example.uniforgym_telas

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class InicioProfFragment : Fragment() {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    private var listaAulasDia: LinearLayout? = null
    private var tvSemAulasHoje: TextView? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        val view = inflater.inflate(
            R.layout.fragment_inicio_prof,
            container,
            false
        )

        // Carrega o nome do professor
        val tvWelcome = view.findViewById<TextView>(R.id.tvWelcome)
        carregarNomeProfessor(tvWelcome)

        // Referências da lista de aulas
        listaAulasDia = view.findViewById(R.id.listaAulasDia)
        tvSemAulasHoje = view.findViewById(R.id.tvSemAulasHoje)

        // Botão de criar publicação
        val btnCriarPublicacao =
            view.findViewById<Button>(R.id.btnCriarPublicacao)

        btnCriarPublicacao?.setOnClickListener {
            val intent = Intent(
                requireContext(),
                CriarPublicacaoActivity::class.java
            )
            startActivity(intent)
        }

        // Foto de perfil
        val ivProfile = view.findViewById<View>(R.id.ivProfile)

        ivProfile?.setOnClickListener {
            val intent = Intent(
                requireContext(),
                PerfilActivity::class.java
            )
            startActivity(intent)
        }

        // Comentários
        val tvCommentsProf = view.findViewById<View>(R.id.tvCommentsProf)

        tvCommentsProf?.setOnClickListener {
            val intent = Intent(
                requireContext(),
                ComentarioActivity::class.java
            )
            startActivity(intent)
        }

        return view
    }

    override fun onResume() {
        super.onResume()
        carregarAulasDoDia()
    }

    private fun carregarNomeProfessor(tvWelcome: TextView) {

        val usuario = auth.currentUser

        if (usuario == null) {
            tvWelcome.text = "Bem-vindo!"
            return
        }

        tvWelcome.text = "Bem-vindo, ${usuario.displayName ?: ""}!"

        db.collection("usuarios")
            .document(usuario.uid)
            .get()
            .addOnSuccessListener { documento ->

                if (!isAdded) return@addOnSuccessListener

                val nome = documento.getString("nome")
                    ?: usuario.displayName
                    ?: ""

                tvWelcome.text = if (nome.isNotBlank()) {
                    "Bem-vindo, $nome!"
                } else {
                    "Bem-vindo!"
                }
            }
            .addOnFailureListener {
                if (isAdded) {
                    tvWelcome.text =
                        "Bem-vindo, ${usuario.displayName ?: ""}!"
                }
            }
    }

    private fun carregarAulasDoDia() {

        val professorId = auth.currentUser?.uid

        if (professorId == null) {
            mostrarSemAulas()
            return
        }

        val dataHoje = SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.getDefault()
        ).format(Date())

        db.collection("aulas")
            .whereEqualTo("professorId", professorId)
            .whereEqualTo("data", dataHoje)
            .get()
            .addOnSuccessListener { resultado ->

                if (!isAdded || listaAulasDia == null) return@addOnSuccessListener

                listaAulasDia?.removeAllViews()

                val aulas = resultado.documents.sortedBy {
                    it.getString("horarioInicio") ?: ""
                }

                if (aulas.isEmpty()) {
                    mostrarSemAulas()
                    return@addOnSuccessListener
                }

                tvSemAulasHoje?.visibility = View.GONE

                aulas.forEach { documento ->

                    val nome = documento.getString("nome") ?: "Aula"
                    val inicio = documento.getString("horarioInicio") ?: ""
                    val fim = documento.getString("horarioFim") ?: ""

                    criarLinhaAula(nome, inicio, fim)
                }
            }
            .addOnFailureListener {

                if (!isAdded) return@addOnFailureListener

                listaAulasDia?.removeAllViews()
                tvSemAulasHoje?.text = "Não foi possível carregar suas aulas."
                tvSemAulasHoje?.visibility = View.VISIBLE
            }
    }

    private fun criarLinhaAula(
        nome: String,
        inicio: String,
        fim: String
    ) {

        val linha = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 0, 0, 8.dp())
        }

        val nomeAula = TextView(requireContext()).apply {
            text = nome
            setTextColor(Color.WHITE)
            textSize = 16f
            setTypeface(null, Typeface.BOLD)

            layoutParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            )
        }

        val horario = TextView(requireContext()).apply {
            text = "$inicio - $fim"
            setTextColor(Color.rgb(0, 122, 255))
            textSize = 14f
            setTypeface(null, Typeface.BOLD)
        }

        linha.addView(nomeAula)
        linha.addView(horario)

        listaAulasDia?.addView(linha)
    }

    private fun mostrarSemAulas() {
        listaAulasDia?.removeAllViews()
        tvSemAulasHoje?.text = "Você não possui aulas hoje."
        tvSemAulasHoje?.visibility = View.VISIBLE
    }

    private fun Int.dp(): Int {
        return (this * resources.displayMetrics.density).toInt()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        listaAulasDia = null
        tvSemAulasHoje = null
    }
}
