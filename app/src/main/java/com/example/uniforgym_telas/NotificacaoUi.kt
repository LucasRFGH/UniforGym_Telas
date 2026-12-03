package com.example.uniforgym_telas

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.cardview.widget.CardView
import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.Locale

object NotificacaoUi {

    fun adicionarCard(
        context: Context,
        lista: LinearLayout,
        titulo: String,
        mensagem: String,
        dataEnvio: Timestamp?
    ) {
        val card = CardView(context).apply {
            radius = dp(context, 16).toFloat()
            cardElevation = dp(context, 2).toFloat()
            setCardBackgroundColor(Color.rgb(21, 22, 31))

            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = dp(context, 16)
            }
        }

        val conteudo = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(
                dp(context, 16),
                dp(context, 16),
                dp(context, 16),
                dp(context, 16)
            )
        }

        val tituloView = TextView(context).apply {
            text = titulo
            textSize = 16f
            setTextColor(Color.rgb(0, 122, 255))
            setTypeface(null, Typeface.BOLD)
        }

        val mensagemView = TextView(context).apply {
            text = mensagem
            textSize = 14f
            setTextColor(Color.WHITE)
            setPadding(0, dp(context, 8), 0, 0)
        }

        val dataView = TextView(context).apply {
            text = dataEnvio?.toDate()?.let {
                SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("pt", "BR")).format(it)
            } ?: "Enviada recentemente"

            textSize = 12f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.END
            setPadding(0, dp(context, 12), 0, 0)
        }

        conteudo.addView(tituloView)
        conteudo.addView(mensagemView)
        conteudo.addView(dataView)

        card.addView(conteudo)
        lista.addView(card)
    }

    fun mostrarMensagem(
        context: Context,
        lista: LinearLayout,
        mensagem: String
    ) {
        lista.removeAllViews()

        val texto = TextView(context).apply {
            text = mensagem
            textSize = 14f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(
                dp(context, 16),
                dp(context, 24),
                dp(context, 16),
                dp(context, 24)
            )
        }

        lista.addView(texto)
    }

    private fun dp(context: Context, valor: Int): Int {
        return (valor * context.resources.displayMetrics.density).toInt()
    }
}