package com.example.uniforgym_telas

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment

class ConversasProfFragment : Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.activity_conversas, container, false)

        val barraNavInterna = view.findViewById<View>(R.id.barraNavegacao)
        barraNavInterna?.visibility = View.GONE

        val cardChatIndividual = view.findViewById<View>(R.id.ConstraintLayout1)
        cardChatIndividual?.setOnClickListener {
            val intent = Intent(requireContext(), ChatIndividualActivity::class.java)
            startActivity(intent)
        }

        val btnBotEma = view.findViewById<View>(R.id.ibEma)
        btnBotEma?.setOnClickListener {
            val intent = Intent(requireContext(), ChatBotActivity::class.java)
            startActivity(intent)
        }

        return view
    }
}