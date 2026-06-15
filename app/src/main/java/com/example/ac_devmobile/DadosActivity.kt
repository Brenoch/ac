package com.example.ac_devmobile

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class DadosActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dados)

        val etNome = findViewById<EditText>(R.id.etNome)
        val etIdade = findViewById<EditText>(R.id.etIdade)
        val etPeso = findViewById<EditText>(R.id.etPeso)
        val etAltura = findViewById<EditText>(R.id.etAltura)

        findViewById<Button>(R.id.btnDadosProximo).setOnClickListener {
            val nome = etNome.text.toString().trim()
            val idade = etIdade.text.toString().toIntOrNull()
            val peso = etPeso.text.toString().replace(",", ".").toDoubleOrNull()
            val altura = etAltura.text.toString().replace(",", ".").toDoubleOrNull()

            if (nome.isEmpty() || idade == null || idade <= 0 || peso == null || altura == null) {
                Toast.makeText(this, "Informe nome, idade, peso e altura válidos.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val intent = Intent(this, HabitosActivity::class.java)
                .putExtra("nome", nome)
                .putExtra("idade", idade)
                .putExtra("peso", peso)
                .putExtra("altura", altura)
            startActivity(intent)
        }
    }
}
