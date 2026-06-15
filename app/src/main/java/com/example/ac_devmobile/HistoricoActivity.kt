package com.example.ac_devmobile

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.ac_devmobile.adapter.AvaliacaoAdapter
import com.example.ac_devmobile.model.Avaliacao
import com.example.ac_devmobile.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class HistoricoActivity : AppCompatActivity() {
    private lateinit var adapter: AvaliacaoAdapter
    private lateinit var progressBar: ProgressBar
    private lateinit var tvVazio: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_historico)

        adapter = AvaliacaoAdapter(emptyList())
        progressBar = findViewById(R.id.progressHistorico)
        tvVazio = findViewById(R.id.tvHistoricoVazio)

        val recyclerView = findViewById<RecyclerView>(R.id.recyclerHistorico)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        findViewById<Button>(R.id.btnRecarregarHistorico).setOnClickListener {
            carregarHistorico()
        }
        findViewById<Button>(R.id.btnFecharHistorico).setOnClickListener {
            finish()
        }

        carregarHistorico()
    }

    private fun carregarHistorico() {
        progressBar.visibility = View.VISIBLE
        tvVazio.visibility = View.GONE

        RetrofitClient.instance.listarAvaliacoes().enqueue(object : Callback<List<Avaliacao>> {
            override fun onResponse(call: Call<List<Avaliacao>>, response: Response<List<Avaliacao>>) {
                progressBar.visibility = View.GONE
                val avaliacoes = response.body().orEmpty()
                adapter.updateData(avaliacoes)
                tvVazio.visibility = if (avaliacoes.isEmpty()) View.VISIBLE else View.GONE
            }

            override fun onFailure(call: Call<List<Avaliacao>>, t: Throwable) {
                progressBar.visibility = View.GONE
                tvVazio.visibility = View.VISIBLE
                tvVazio.text = "Não foi possível carregar o histórico."
                Toast.makeText(this@HistoricoActivity, "Erro: ${t.message}", Toast.LENGTH_LONG).show()
            }
        })
    }
}
