package com.example.ac_devmobile

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class PreferenciasActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_preferencias)

        val etTempo = findViewById<EditText>(R.id.etTempo)
        val cbForca = findViewById<CheckBox>(R.id.cbForca)
        val cbCardio = findViewById<CheckBox>(R.id.cbCardio)
        val cbMobilidade = findViewById<CheckBox>(R.id.cbMobilidade)
        val etFrequencia = findViewById<EditText>(R.id.etFrequencia)
        val etRestricoes = findViewById<EditText>(R.id.etRestricoes)

        findViewById<Button>(R.id.btnGerarResultado).setOnClickListener {
            val tempo = etTempo.text.toString().toIntOrNull()
            val frequencia = etFrequencia.text.toString().toIntOrNull()
            val interesses = mutableListOf<String>()
            if (cbForca.isChecked) interesses.add("Força")
            if (cbCardio.isChecked) interesses.add("Cardio")
            if (cbMobilidade.isChecked) interesses.add("Mobilidade")

            if (tempo == null || tempo <= 0 || frequencia == null || frequencia <= 0) {
                Toast.makeText(this, "Informe tempo disponível e frequência semanal.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (interesses.isEmpty()) {
                Toast.makeText(this, "Selecione pelo menos um interesse.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val intent = Intent(this, ResultadoActivity::class.java)
                .putExtras(getIntent())
                .putExtra("tempoDisponivel", tempo)
                .putExtra("frequenciaSemanal", frequencia)
                .putExtra("restricoes", etRestricoes.text.toString().trim())
                .putExtra("interesses", interesses.joinToString(", "))
            startActivity(intent)
        }
    }
}
