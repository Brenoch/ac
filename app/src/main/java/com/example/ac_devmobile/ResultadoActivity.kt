package com.example.ac_devmobile

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.ac_devmobile.model.Avaliacao
import com.example.ac_devmobile.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ResultadoActivity : AppCompatActivity() {
    private lateinit var progressBar: ProgressBar
    private lateinit var tvResultado: TextView
    private lateinit var tvObjetivoTreino: TextView
    private lateinit var tvDivisaoSemanal: TextView
    private lateinit var tvExercicios: TextView
    private lateinit var tvSeriesRepeticoes: TextView
    private lateinit var tvObservacoes: TextView
    private lateinit var btnCompartilhar: Button
    private var avaliacaoSalva: Avaliacao? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_resultado)

        progressBar = findViewById(R.id.progressResultado)
        tvResultado = findViewById(R.id.tvResultado)
        tvObjetivoTreino = findViewById(R.id.tvObjetivoTreino)
        tvDivisaoSemanal = findViewById(R.id.tvDivisaoSemanal)
        tvExercicios = findViewById(R.id.tvExercicios)
        tvSeriesRepeticoes = findViewById(R.id.tvSeriesRepeticoes)
        tvObservacoes = findViewById(R.id.tvObservacoes)
        btnCompartilhar = findViewById(R.id.btnCompartilhar)
        btnCompartilhar.isEnabled = false

        findViewById<Button>(R.id.btnVoltarInicio).setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            startActivity(intent)
        }

        btnCompartilhar.setOnClickListener {
            compartilharResultado()
        }

        enviarAvaliacao()
    }

    private fun enviarAvaliacao() {
        progressBar.visibility = View.VISIBLE
        tvResultado.text = "Gerando treino personalizado..."
        limparCards()

        val avaliacao = Avaliacao(
            nome = intent.getStringExtra("nome").orEmpty(),
            idade = intent.getIntExtra("idade", 0),
            objetivo = intent.getStringExtra("objetivo").orEmpty(),
            nivelAtividade = intent.getStringExtra("nivelAtividade").orEmpty(),
            tempoDisponivel = intent.getIntExtra("tempoDisponivel", 0),
            treinaEmCasa = intent.getBooleanExtra("treinaEmCasa", false),
            peso = intent.getDoubleExtra("peso", 0.0),
            altura = intent.getDoubleExtra("altura", 0.0),
            frequenciaSemanal = intent.getIntExtra("frequenciaSemanal", 3),
            restricoes = intent.getStringExtra("restricoes").orEmpty(),
            interesses = intent.getStringExtra("interesses").orEmpty()
        )

        RetrofitClient.instance.salvarAvaliacao(avaliacao).enqueue(object : Callback<Avaliacao> {
            override fun onResponse(call: Call<Avaliacao>, response: Response<Avaliacao>) {
                progressBar.visibility = View.GONE
                val body = response.body()
                if (response.isSuccessful && body != null) {
                    avaliacaoSalva = body
                    preencherCards(body)
                    btnCompartilhar.isEnabled = true
                } else {
                    tvResultado.text = "A API respondeu com erro ${response.code()}"
                    tvObjetivoTreino.text = "Confira se os dados enviados estão completos."
                }
            }

            override fun onFailure(call: Call<Avaliacao>, t: Throwable) {
                progressBar.visibility = View.GONE
                tvResultado.text = "Não foi possível conectar à API."
                tvObjetivoTreino.text = "Abra o backend na porta 8080 e tente novamente."
                Toast.makeText(this@ResultadoActivity, "Erro: ${t.message}", Toast.LENGTH_LONG).show()
            }
        })
    }

    private fun preencherCards(avaliacao: Avaliacao) {
        val exerciciosMontados = parsearExercicios(avaliacao.exercicios)
        tvResultado.text = avaliacao.nomeTreino ?: avaliacao.resultado ?: "Treino personalizado"
        tvObjetivoTreino.text = montarObjetivo(avaliacao)
        tvDivisaoSemanal.text = montarDivisao(avaliacao)
        tvExercicios.text = montarExerciciosPorDia(avaliacao, exerciciosMontados)
        tvSeriesRepeticoes.text = montarSeriesRepeticoes(avaliacao, exerciciosMontados)
        tvObservacoes.text = montarObservacoes(avaliacao)
    }

    private fun limparCards() {
        tvObjetivoTreino.text = ""
        tvDivisaoSemanal.text = ""
        tvExercicios.text = ""
        tvSeriesRepeticoes.text = ""
        tvObservacoes.text = ""
    }

    private fun compartilharResultado() {
        val avaliacao = avaliacaoSalva ?: return
        val exerciciosMontados = parsearExercicios(avaliacao.exercicios)
        val texto = """
            ${avaliacao.nome}: ${avaliacao.nomeTreino ?: avaliacao.resultado}
            
            Objetivo: ${avaliacao.objetivo}
            Divisão semanal: ${montarDivisao(avaliacao)}
            Exercícios: ${montarExerciciosPorDia(avaliacao, exerciciosMontados)}
            Séries e repetições: ${montarSeriesRepeticoes(avaliacao, exerciciosMontados)}
            Observações: ${montarObservacoes(avaliacao)}
        """.trimIndent()
        val intent = Intent(Intent.ACTION_SEND)
            .setType("text/plain")
            .putExtra(Intent.EXTRA_TEXT, texto)
        startActivity(Intent.createChooser(intent, "Compartilhar resultado"))
    }

    private fun montarObjetivo(avaliacao: Avaliacao): String {
        return """
            Objetivo: ${avaliacao.objetivo}
            ${avaliacao.recomendacao.orEmpty()}
            Status: ${avaliacao.statusTreino ?: "Gerado automaticamente"}
        """.trimIndent()
    }

    private fun montarDivisao(avaliacao: Avaliacao): String {
        return """
            ${avaliacao.divisaoSemanal ?: "Divisão não informada."}
            Dias: ${avaliacao.diaSemana ?: "Não informado"}
            Grupo muscular: ${avaliacao.grupoMuscular ?: "Não informado"}
        """.trimIndent()
    }

    private fun montarExerciciosPorDia(
        avaliacao: Avaliacao,
        exerciciosMontados: List<ExercicioResultado>
    ): String {
        if (exerciciosMontados.isEmpty()) {
            return "${avaliacao.diaSemana.orEmpty()}\n${avaliacao.grupoMuscular.orEmpty()}\n${avaliacao.exercicios.orEmpty()}".trim()
        }

        return exerciciosMontados
            .groupBy { it.dia }
            .entries
            .joinToString("\n\n") { (dia, itens) ->
                val grupos = itens.map { it.grupo }.distinct().joinToString(", ")
                val linhas = itens.joinToString("\n") { "- ${it.exercicio}" }
                "$dia - $grupos\n$linhas"
            }
    }

    private fun montarSeriesRepeticoes(
        avaliacao: Avaliacao,
        exerciciosMontados: List<ExercicioResultado>
    ): String {
        if (exerciciosMontados.isEmpty()) {
            return "${avaliacao.series.orEmpty()}\n${avaliacao.repeticoes.orEmpty()}\nDescanso: ${avaliacao.descanso.orEmpty()}".trim()
        }

        return exerciciosMontados.joinToString("\n") {
            "${it.exercicio}: ${it.series} | ${it.repeticoes} | descanso ${it.descanso}"
        }
    }

    private fun montarObservacoes(avaliacao: Avaliacao): String {
        val observacoes = avaliacao.observacoes
            ?.ifBlank { null }
            ?: "Respeite seus limites e procure orientação profissional em caso de dor."

        return """
            $observacoes
            
            Dicas importantes:
            - Faça aquecimento antes do treino.
            - Mantenha a execução controlada.
            - Pare o exercício se sentir dor.
        """.trimIndent()
    }

    private fun parsearExercicios(valor: String?): List<ExercicioResultado> {
        return valor
            .orEmpty()
            .lines()
            .mapNotNull { linha ->
                val partes = linha.split("|").map { it.trim() }
                if (partes.size < 6) {
                    null
                } else {
                    ExercicioResultado(
                        dia = partes[0],
                        grupo = partes[1],
                        exercicio = partes[2],
                        series = partes[3],
                        repeticoes = partes[4],
                        descanso = partes[5]
                    )
                }
            }
    }

    private data class ExercicioResultado(
        val dia: String,
        val grupo: String,
        val exercicio: String,
        val series: String,
        val repeticoes: String,
        val descanso: String
    )
}
