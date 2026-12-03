
package com.example.uniforgym_telas

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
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
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

class MeusTreinosProfFragment : Fragment() {

    private val db by lazy {
        FirebaseFirestore.getInstance()
    }

    private val auth by lazy {
        FirebaseAuth.getInstance()
    }

    private lateinit var containerTreinos: LinearLayout
    private lateinit var campoBusca: EditText

    private val listaTreinos = mutableListOf<Treino>()

    data class Treino(
        val id: String,
        val nome: String,
        val descricao: String
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        val view = inflater.inflate(
            R.layout.activity_meustreinos_prof,
            container,
            false
        )

        containerTreinos = view.findViewById(R.id.containerTreinos)
        campoBusca = view.findViewById(R.id.edtBuscarExercicio)

        val btnAdicionarTreino =
            view.findViewById<View>(R.id.btnAdicionarTreino)

        btnAdicionarTreino.setOnClickListener {
            abrirDialogoCriacao()
        }

        // Atualiza a busca enquanto o usuário digita
        campoBusca.addTextChangedListener(object : TextWatcher {

            override fun beforeTextChanged(
                s: CharSequence?,
                start: Int,
                count: Int,
                after: Int
            ) {}

            override fun onTextChanged(
                s: CharSequence?,
                start: Int,
                before: Int,
                count: Int
            ) {
                exibirTreinos(s.toString())
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        return view
    }

    override fun onResume() {
        super.onResume()
        carregarTreinos()
    }

    // Busca os treinos do professor no Firestore
    private fun carregarTreinos() {

        val professorId = auth.currentUser?.uid

        if (professorId == null) {
            Toast.makeText(
                requireContext(),
                "Nenhum professor está autenticado.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        db.collection("treinos")
            .whereEqualTo("professorId", professorId)
            .get()
            .addOnSuccessListener { resultado ->

                listaTreinos.clear()

                for (documento in resultado) {

                    val treino = Treino(
                        id = documento.id,
                        nome = documento.getString("nome") ?: "",
                        descricao = documento.getString("descricao") ?: ""
                    )

                    listaTreinos.add(treino)
                }

                exibirTreinos(campoBusca.text.toString())
            }
            .addOnFailureListener { erro ->

                Toast.makeText(
                    requireContext(),
                    "Erro ao carregar treinos: ${erro.localizedMessage}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    // Exibe os cards na tela
    private fun exibirTreinos(filtro: String = "") {

        containerTreinos.removeAllViews()

        val treinosFiltrados = listaTreinos.filter {
            it.nome.contains(filtro, ignoreCase = true) ||
                    it.descricao.contains(filtro, ignoreCase = true)
        }

        if (treinosFiltrados.isEmpty()) {

            val mensagem = TextView(requireContext()).apply {
                text = if (listaTreinos.isEmpty()) {
                    "Nenhum treino cadastrado ainda."
                } else {
                    "Nenhum treino encontrado."
                }

                setTextColor(Color.parseColor("#9AA0B4"))
                textSize = 14f
                gravity = Gravity.CENTER
                setPadding(16, 32, 16, 32)
            }

            containerTreinos.addView(mensagem)
            return
        }

        for (treino in treinosFiltrados) {
            criarCardTreino(treino)
        }
    }

    // Cria individualmente cada card
    private fun criarCardTreino(treino: Treino) {

        val card = MaterialCardView(requireContext()).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = dp(12)
            }

            radius = dp(16).toFloat()
            cardElevation = 0f
            setCardBackgroundColor(Color.parseColor("#141824"))
            strokeColor = Color.parseColor("#23283A")
            strokeWidth = dp(1)
        }

        val linha = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(16))
        }

        val textos = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            )
        }

        val nome = TextView(requireContext()).apply {
            text = treino.nome
            setTextColor(Color.WHITE)
            textSize = 16f
            setTypeface(null, android.graphics.Typeface.BOLD)
        }

        val descricao = TextView(requireContext()).apply {
            text = treino.descricao.ifBlank { "Sem descrição" }
            setTextColor(Color.parseColor("#9AA0B4"))
            textSize = 13f
            setPadding(0, dp(4), 0, 0)
        }

        textos.addView(nome)
        textos.addView(descricao)

        val btnMenu = ImageView(requireContext()).apply {
            setImageResource(R.drawable.ic_menu)
            setColorFilter(Color.WHITE)
            contentDescription = "Menu do treino"
            layoutParams = LinearLayout.LayoutParams(
                dp(32),
                dp(32)
            ).apply {
                marginStart = dp(12)
            }

            setPadding(dp(4), dp(4), dp(4), dp(4))
            setOnClickListener {
                abrirMenuTreino(this, treino)
            }
        }

        linha.addView(textos)
        linha.addView(btnMenu)

        card.addView(linha)
        containerTreinos.addView(card)
    }

    // Menu de opções de cada treino
    private fun abrirMenuTreino(
        anchor: View,
        treino: Treino
    ) {

        val popup = PopupMenu(requireContext(), anchor)

        popup.menu.add("Adicionar exercício")
        popup.menu.add("Ver detalhe")
        popup.menu.add("Editar")
        popup.menu.add("Excluir")

        popup.setOnMenuItemClickListener { item ->

            when (item.title.toString()) {

                "Adicionar exercício" -> {

                    val intent = Intent(
                        requireContext(),
                        AdicionarExercicioProfActivity::class.java
                    )

                    // Envia o ID do treino selecionado
                    intent.putExtra("treinoId", treino.id)

                    startActivity(intent)
                    true
                }

                "Ver detalhe" -> {

                    val intent = Intent(
                        requireContext(),
                        TreinoDetalheActivity::class.java
                    )

                    intent.putExtra("treinoId", treino.id)
                    startActivity(intent)
                    true
                }

                "Editar" -> {
                    val intent = Intent(
                        requireContext(),
                        EditarExercicioProfActivity::class.java
                    )

                    intent.putExtra("treinoId", treino.id)
                    startActivity(intent)
                    true
                }

                "Excluir" -> {
                    confirmarExclusao(treino)
                    true
                }

                else -> false
            }
        }

        popup.show()
    }

    // Janela para criar treino
    private fun abrirDialogoCriacao() {

        val inputNome = criarCampoDialogo("Ex: Treino A")
        val inputDescricao = criarCampoDialogo("Ex: Treino de peito")

        val layout = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(8), dp(24), 0)
            addView(inputNome)
            addView(inputDescricao)
        }

        AlertDialog.Builder(requireContext())
            .setTitle("Adicionar Treino")
            .setMessage("Informe os dados do novo treino:")
            .setView(layout)
            .setPositiveButton("Criar", null)
            .setNegativeButton("Cancelar", null)
            .create()
            .apply {

                setOnShowListener {

                    getButton(AlertDialog.BUTTON_POSITIVE)
                        .setOnClickListener {

                            val nome = inputNome.text.toString().trim()
                            val descricao = inputDescricao.text.toString().trim()

                            if (nome.isEmpty()) {
                                inputNome.error = "Digite o nome do treino"
                                return@setOnClickListener
                            }

                            salvarTreinoNoFirestore(nome, descricao)
                            dismiss()
                        }
                }

                show()
            }
    }

    // Cria campos com texto legível no diálogo
    private fun criarCampoDialogo(hintTexto: String): EditText {

        return EditText(requireContext()).apply {
            hint = hintTexto
            setTextColor(Color.parseColor("#222222"))
            setHintTextColor(Color.parseColor("#777777"))
            textSize = 15f
            setSingleLine(true)
            inputType = EditorInfo.TYPE_CLASS_TEXT

            setBackgroundColor(Color.parseColor("#F1F3F8"))

            val padding = dp(10)
            setPadding(padding, padding, padding, padding)

            val parametros = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )

            parametros.bottomMargin = dp(12)
            layoutParams = parametros
        }
    }

    // Salva o treino no Firestore
    private fun salvarTreinoNoFirestore(
        nome: String,
        descricao: String
    ) {

        val professorId = auth.currentUser?.uid

        if (professorId == null) {
            Toast.makeText(
                requireContext(),
                "Nenhum professor está autenticado.",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        val treino = hashMapOf(
            "nome" to nome,
            "descricao" to descricao,
            "professorId" to professorId,
            "ativo" to true,
            "dataCriacao" to FieldValue.serverTimestamp()
        )

        db.collection("treinos")
            .add(treino)
            .addOnSuccessListener {

                Toast.makeText(
                    requireContext(),
                    "Treino criado com sucesso!",
                    Toast.LENGTH_SHORT
                ).show()

                carregarTreinos()
            }
            .addOnFailureListener { erro ->

                Toast.makeText(
                    requireContext(),
                    "Erro ao salvar treino: ${erro.localizedMessage}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    // Edita o nome e a descrição de um treino
    private fun abrirDialogoEdicao(treino: Treino) {

        val inputNome = criarCampoDialogo("Nome do treino")
        val inputDescricao = criarCampoDialogo("Descrição")

        inputNome.setText(treino.nome)
        inputDescricao.setText(treino.descricao)

        val layout = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(8), dp(24), 0)
            addView(inputNome)
            addView(inputDescricao)
        }

        AlertDialog.Builder(requireContext())
            .setTitle("Editar treino")
            .setView(layout)
            .setPositiveButton("Salvar") { _, _ ->

                val nome = inputNome.text.toString().trim()
                val descricao = inputDescricao.text.toString().trim()

                if (nome.isEmpty()) {
                    Toast.makeText(
                        requireContext(),
                        "Digite o nome do treino.",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setPositiveButton
                }

                db.collection("treinos")
                    .document(treino.id)
                    .update(
                        mapOf(
                            "nome" to nome,
                            "descricao" to descricao
                        )
                    )
                    .addOnSuccessListener {
                        Toast.makeText(
                            requireContext(),
                            "Treino atualizado!",
                            Toast.LENGTH_SHORT
                        ).show()

                        carregarTreinos()
                    }
                    .addOnFailureListener { erro ->
                        Toast.makeText(
                            requireContext(),
                            "Erro ao editar: ${erro.localizedMessage}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    // Confirma a exclusão do treino
    private fun confirmarExclusao(treino: Treino) {

        AlertDialog.Builder(requireContext())
            .setTitle("Excluir treino")
            .setMessage(
                "Deseja realmente excluir ${treino.nome} e os exercícios associados?"
            )
            .setPositiveButton("Excluir") { _, _ ->
                excluirTreino(treino)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    // Exclui o treino e seus exercícios associados
    private fun excluirTreino(treino: Treino) {

        db.collection("exercicios")
            .whereEqualTo("treinoId", treino.id)
            .get()
            .addOnSuccessListener { resultado ->

                val lote = db.batch()

                for (documento in resultado) {
                    lote.delete(documento.reference)
                }

                val referenciaTreino = db.collection("treinos")
                    .document(treino.id)

                lote.delete(referenciaTreino)

                lote.commit()
                    .addOnSuccessListener {

                        Toast.makeText(
                            requireContext(),
                            "Treino excluído com sucesso!",
                            Toast.LENGTH_SHORT
                        ).show()

                        carregarTreinos()
                    }
                    .addOnFailureListener { erro ->
                        Toast.makeText(
                            requireContext(),
                            "Erro ao excluir: ${erro.localizedMessage}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
            }
            .addOnFailureListener { erro ->

                Toast.makeText(
                    requireContext(),
                    "Erro ao localizar exercícios: ${erro.localizedMessage}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    private fun dp(valor: Int): Int {
        return (valor * resources.displayMetrics.density).toInt()
    }
}
