package com.example.ac_devmobile

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.ac_devmobile.adapter.ProdutoAdapter
import com.example.ac_devmobile.model.Produto
import com.example.ac_devmobile.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MainActivity : AppCompatActivity() {

    private lateinit var etId: EditText
    private lateinit var etNome: EditText
    private lateinit var btnSalvar: Button
    private lateinit var btnAtualizar: Button
    private lateinit var btnDeletar: Button
    private lateinit var btnListar: Button
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: ProdutoAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        etId = findViewById(R.id.etId)
        etNome = findViewById(R.id.etNome)
        btnSalvar = findViewById(R.id.btnSalvar)
        btnAtualizar = findViewById(R.id.btnAtualizar)
        btnDeletar = findViewById(R.id.btnDeletar)
        btnListar = findViewById(R.id.btnListar)
        recyclerView = findViewById(R.id.recyclerView)

        adapter = ProdutoAdapter(emptyList())
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        btnSalvar.setOnClickListener { salvar() }
        btnAtualizar.setOnClickListener { atualizar() }
        btnDeletar.setOnClickListener { deletar() }
        btnListar.setOnClickListener { listar() }

        listar()
    }

    private fun listar() {
        RetrofitClient.instance.listar().enqueue(object : Callback<List<Produto>> {
            override fun onResponse(call: Call<List<Produto>>, response: Response<List<Produto>>) {
                if (response.isSuccessful) {
                    response.body()?.let { adapter.updateData(it) }
                }
            }

            override fun onFailure(call: Call<List<Produto>>, t: Throwable) {
                Toast.makeText(this@MainActivity, "Erro ao listar", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun salvar() {
        val nome = etNome.text.toString()
        if (nome.isEmpty()) return

        val produto = Produto(nome = nome)
        RetrofitClient.instance.salvar(produto).enqueue(object : Callback<Produto> {
            override fun onResponse(call: Call<Produto>, response: Response<Produto>) {
                if (response.isSuccessful) {
                    listar()
                    etNome.text.clear()
                }
            }

            override fun onFailure(call: Call<Produto>, t: Throwable) {
                Toast.makeText(this@MainActivity, "Erro ao salvar", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun atualizar() {
        val id = etId.text.toString().toLongOrNull()
        val nome = etNome.text.toString()
        if (id == null || nome.isEmpty()) return

        val produto = Produto(id = id, nome = nome)
        RetrofitClient.instance.atualizar(id, produto).enqueue(object : Callback<Produto> {
            override fun onResponse(call: Call<Produto>, response: Response<Produto>) {
                if (response.isSuccessful) {
                    listar()
                    etId.text.clear()
                    etNome.text.clear()
                }
            }

            override fun onFailure(call: Call<Produto>, t: Throwable) {
                Toast.makeText(this@MainActivity, "Erro ao atualizar", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun deletar() {
        val id = etId.text.toString().toLongOrNull()
        if (id == null) return

        RetrofitClient.instance.deletar(id).enqueue(object : Callback<Void> {
            override fun onResponse(call: Call<Void>, response: Response<Void>) {
                if (response.isSuccessful) {
                    listar()
                    etId.text.clear()
                }
            }

            override fun onFailure(call: Call<Void>, t: Throwable) {
                Toast.makeText(this@MainActivity, "Erro ao deletar", Toast.LENGTH_SHORT).show()
            }
        })
    }
}
