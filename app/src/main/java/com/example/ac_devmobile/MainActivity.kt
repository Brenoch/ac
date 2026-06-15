package com.example.ac_devmobile

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        findViewById<Button>(R.id.btnComecar).setOnClickListener {
            startActivity(Intent(this, DadosActivity::class.java))
        }

        findViewById<Button>(R.id.btnPersonal).setOnClickListener {
            startActivity(Intent(this, PersonalActivity::class.java))
        }
    }
}
