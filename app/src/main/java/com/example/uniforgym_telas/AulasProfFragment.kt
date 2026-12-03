package com.example.uniforgym_telas

import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.widget.PopupMenu
import androidx.fragment.app.Fragment
import com.google.android.material.card.MaterialCardView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class AulasProfFragment : Fragment() {

    private val bancoAulas = FirebaseFirestore.getInstance()
        .collection("aulas")

    private lateinit var listaAulas: LinearLayout
    private lateinit var tvNenhumaAula: TextView
    private lateinit var edtBuscarAula: EditText

    private var aulasCarregadas = listOf<Map<String, Any>>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        val view = inflater.inflate(
            R.layout.activity_aulas_prof,
            container,
            false
        )

        listaAulas = view.findViewById(R.id.listaAulas)
        tvNenhumaAula = view.findViewById(R.id.tvNenhumaAula)
        edtBuscarAula = view.findViewById(R.id.edtBuscarAula)

        view.findViewById<View>(R.id.btnAdicionarAula).setOnClickListener {
            startActivity(
                Intent(requireContext(), AdicionarAulaActivity::class.java)
            )
        }

        view.findViewById<View>(R.id.btnBuscarAula).setOnClickListener {
            filtrarAulas()
        }

        edtBuscarAula.setOnEditorActionListener { _, _, _ ->
            filtrarAulas()
            true
        }

        return view
    }

    override fun onResume() {
        super.onResume()
        carregarAulas()
    }

    private fun carregarAulas() {

        val professorId = FirebaseAuth.getInstance().currentUser?.uid

        if (professorId == null) {
            Toast.makeText(
                requireContext(),
                "Faça login para visualizar suas aulas.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        bancoAulas
            .whereEqualTo("professorId", professorId)
            .get()
            .addOnSuccessListener { resultado ->

                if (!isAdded) return@addOnSuccessListener

                aulasCarregadas = resultado.documents.mapNotNull { documento ->
                    documento.data?.toMutableMap()?.apply {
                        put("id", documento.id)
                    }
                }

                filtrarAulas()
            }
            .addOnFailureListener { erro ->
                if (!isAdded) return@addOnFailureListener

                Toast.makeText(
                    requireContext(),
                    "Erro ao carregar aulas: ${erro.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    private fun filtrarAulas() {

        val pesquisa = edtBuscarAula.text.toString().trim()

        val aulasFiltradas = aulasCarregadas.filter { aula ->
            val nome = aula["nome"]?.toString() ?: ""
            nome.contains(pesquisa, ignoreCase = true)
        }

        exibirAulas(aulasFiltradas)
    }

    private fun exibirAulas(aulas: List<Map<String, Any>>) {

        listaAulas.removeAllViews()

        tvNenhumaAula.visibility =
            if (aulas.isEmpty()) View.VISIBLE else View.GONE

        aulas.forEach { aula ->
            criarCardAula(aula)
        }
    }

    private fun criarCardAula(aula: Map<String, Any>) {

        val contexto = requireContext()

        val id = aula["id"]?.toString() ?: return
        val nome = aula["nome"]?.toString() ?: "Aula"
        val inscritos = (aula["quantidadeInscritos"] as? Number)?.toInt() ?: 0
        val capacidade = (aula["capacidade"] as? Number)?.toInt() ?: 50

        val card = MaterialCardView(contexto).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 12.dp()
            }
            radius = 16.dp().toFloat()
            cardElevation = 0f
            setCardBackgroundColor(android.graphics.Color.rgb(20, 24, 36))
            strokeWidth = 1.dp()
            strokeColor = android.graphics.Color.rgb(35, 40, 58)
        }

        val linha = LinearLayout(contexto).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(16.dp(), 16.dp(), 16.dp(), 16.dp())
        }

        val titulo = TextView(contexto).apply {
            text = nome
            setTextColor(android.graphics.Color.WHITE)
            textSize = 16f
            setTypeface(null, android.graphics.Typeface.BOLD)
        }

        val vagas = TextView(contexto).apply {
            text = "$inscritos/$capacidade"
            setTextColor(android.graphics.Color.rgb(154, 160, 180))
            textSize = 13f
            setTypeface(null, android.graphics.Typeface.BOLD)
        }

        val menu = ImageView(contexto).apply {
            setImageResource(R.drawable.ic_menu)
            contentDescription = "Menu da aula"
            setColorFilter(android.graphics.Color.WHITE)
            layoutParams = LinearLayout.LayoutParams(
                24.dp(),
                24.dp()
            )
        }

        linha.addView(
            titulo,
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        linha.addView(
            vagas,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                marginStart = 24.dp()
                marginEnd = 16.dp()
            }
        )

        linha.addView(menu)
        card.addView(linha)
        listaAulas.addView(card)

        menu.setOnClickListener { anchor ->

            val popup = PopupMenu(contexto, anchor)

            popup.menu.add("Ver detalhe")
            popup.menu.add("Editar")
            popup.menu.add("Excluir")

            popup.setOnMenuItemClickListener { item ->

                when (item.title.toString()) {

                    "Ver detalhe" -> {
                        val intent = Intent(
                            contexto,
                            AulasDetalhesActivity::class.java
                        )
                        intent.putExtra("aulaId", id)
                        intent.putExtra("modoProfessor", true)
                        startActivity(intent)
                        true
                    }

                    "Editar" -> {
                        val intent = Intent(
                            contexto,
                            EditarAulaActivity::class.java
                        )
                        intent.putExtra("aulaId", id)
                        startActivity(intent)
                        true
                    }

                    "Excluir" -> {
                        confirmarExclusao(id, nome)
                        true
                    }

                    else -> false
                }
            }

            popup.show()
        }
    }

    private fun confirmarExclusao(id: String, nome: String) {

        AlertDialog.Builder(requireContext())
            .setTitle("Excluir aula")
            .setMessage("Deseja realmente excluir a aula \"$nome\"?")
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Excluir") { _, _ ->

                bancoAulas.document(id)
                    .delete()
                    .addOnSuccessListener {
                        if (!isAdded) return@addOnSuccessListener

                        Toast.makeText(
                            requireContext(),
                            "Aula excluída com sucesso!",
                            Toast.LENGTH_SHORT
                        ).show()

                        carregarAulas()
                    }
                    .addOnFailureListener { erro ->
                        if (!isAdded) return@addOnFailureListener

                        Toast.makeText(
                            requireContext(),
                            "Erro ao excluir: ${erro.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
            }
            .show()
    }

    private fun Int.dp(): Int {
        return (this * resources.displayMetrics.density).toInt()
    }
}
