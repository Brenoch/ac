package com.example.ac_devmobile.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.ac_devmobile.R
import com.example.ac_devmobile.model.Avaliacao

class AvaliacaoAdapter(private var avaliacoes: List<Avaliacao>) :
    RecyclerView.Adapter<AvaliacaoAdapter.AvaliacaoViewHolder>() {

    class AvaliacaoViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val titulo: TextView = view.findViewById(R.id.tvItemTitulo)
        val detalhe: TextView = view.findViewById(R.id.tvItemDetalhe)
        val recomendacao: TextView = view.findViewById(R.id.tvItemRecomendacao)
        val treino: TextView = view.findViewById(R.id.tvItemTreino)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AvaliacaoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_avaliacao, parent, false)
        return AvaliacaoViewHolder(view)
    }

    override fun onBindViewHolder(holder: AvaliacaoViewHolder, position: Int) {
        val avaliacao = avaliacoes[position]
        holder.titulo.text = "#${avaliacao.id ?: "-"} - ${avaliacao.nome}"
        holder.detalhe.text = "${avaliacao.objetivo} | ${avaliacao.nivelAtividade} | ${avaliacao.tempoDisponivel} min"
        holder.recomendacao.text = avaliacao.resultado ?: "Resultado pendente"
        holder.treino.text = avaliacao.nomeTreino ?: avaliacao.treino ?: "Treino ainda não gerado"
    }

    override fun getItemCount() = avaliacoes.size

    fun updateData(newAvaliacoes: List<Avaliacao>) {
        avaliacoes = newAvaliacoes
        notifyDataSetChanged()
    }
}
