package com.example.ac_devmobile

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.RadioGroup
import android.widget.Spinner
import android.widget.Switch
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class HabitosActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_habitos)

        val spinnerObjetivo = findViewById<Spinner>(R.id.spinnerObjetivo)
        val rgNivel = findViewById<RadioGroup>(R.id.rgNivel)
        val switchCasa = findViewById<Switch>(R.id.switchCasa)

        val objetivos = listOf("Emagrecimento", "Ganho de massa", "Condicionamento", "Saúde e bem-estar")
        spinnerObjetivo.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            objetivos
        )

        findViewById<Button>(R.id.btnHabitosProximo).setOnClickListener {
            val nivel = when (rgNivel.checkedRadioButtonId) {
                R.id.rbSedentario -> "Sedentário"
                R.id.rbIntermediario -> "Intermediário"
                R.id.rbAvancado -> "Avançado"
                else -> null
            }

            if (nivel == null) {
                Toast.makeText(this, "Selecione seu nível de atividade.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val intent = Intent(this, PreferenciasActivity::class.java)
                .putExtra("nome", getIntent().getStringExtra("nome"))
                .putExtra("idade", getIntent().getIntExtra("idade", 0))
                .putExtra("peso", getIntent().getDoubleExtra("peso", 0.0))
                .putExtra("altura", getIntent().getDoubleExtra("altura", 0.0))
                .putExtra("objetivo", spinnerObjetivo.selectedItem.toString())
                .putExtra("nivelAtividade", nivel)
                .putExtra("treinaEmCasa", switchCasa.isChecked)
            startActivity(intent)
        }
    }
}
