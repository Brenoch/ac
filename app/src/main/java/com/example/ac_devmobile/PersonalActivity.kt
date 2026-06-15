package com.example.ac_devmobile

import android.app.AlertDialog
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.ac_devmobile.model.Avaliacao
import com.example.ac_devmobile.model.TreinoPersonalizado
import com.example.ac_devmobile.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class PersonalActivity : AppCompatActivity() {
    private lateinit var etBuscaAluno: EditText
    private lateinit var spinnerAlunos: Spinner
    private lateinit var tvDadosAluno: TextView
    private lateinit var tvStatusAluno: TextView
    private lateinit var tvTreinoAtual: TextView
    private lateinit var tvListaExercicios: TextView
    private lateinit var tvFeedbackPersonal: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var etNomeTreino: EditText
    private lateinit var spinnerDiaSemana: Spinner
    private lateinit var spinnerGrupoMuscular: Spinner
    private lateinit var spinnerExercicio: Spinner
    private lateinit var etSeries: EditText
    private lateinit var etRepeticoes: EditText
    private lateinit var etDescanso: EditText
    private lateinit var etObservacaoExercicio: EditText

    private var avaliacoes: List<Avaliacao> = emptyList()
    private var alunosFiltrados: List<Avaliacao> = emptyList()
    private var alunoSelecionado: Avaliacao? = null
    private val exerciciosMontados = mutableListOf<ExercicioMontado>()

    private val diasSemana = listOf(
        "Segunda-feira",
        "Terça-feira",
        "Quarta-feira",
        "Quinta-feira",
        "Sexta-feira",
        "Sábado",
        "Domingo"
    )

    private val gruposMusculares = listOf(
        "Peito e tríceps",
        "Costas e bíceps",
        "Pernas",
        "Ombros",
        "Cardio",
        "Core",
        "Corpo inteiro"
    )

    private val exerciciosDisponiveis = listOf(
        "Supino reto",
        "Agachamento",
        "Leg press",
        "Rosca direta",
        "Tríceps corda",
        "Puxada frontal",
        "Desenvolvimento",
        "Elevação lateral",
        "Cadeira extensora",
        "Mesa flexora",
        "Abdominal",
        "Esteira",
        "Bicicleta"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_personal)

        vincularViews()
        configurarSpinners()
        configurarBusca()
        configurarBotoes()
        carregarAlunos()
    }

    private fun vincularViews() {
        etBuscaAluno = findViewById(R.id.etBuscaAluno)
        spinnerAlunos = findViewById(R.id.spinnerAlunos)
        tvDadosAluno = findViewById(R.id.tvDadosAluno)
        tvStatusAluno = findViewById(R.id.tvStatusAluno)
        tvTreinoAtual = findViewById(R.id.tvTreinoAtual)
        tvListaExercicios = findViewById(R.id.tvListaExercicios)
        tvFeedbackPersonal = findViewById(R.id.tvFeedbackPersonal)
        progressBar = findViewById(R.id.progressPersonal)
        etNomeTreino = findViewById(R.id.etNomeTreino)
        spinnerDiaSemana = findViewById(R.id.spinnerDiaSemana)
        spinnerGrupoMuscular = findViewById(R.id.spinnerGrupoMuscular)
        spinnerExercicio = findViewById(R.id.spinnerExercicio)
        etSeries = findViewById(R.id.etSeries)
        etRepeticoes = findViewById(R.id.etRepeticoes)
        etDescanso = findViewById(R.id.etDescanso)
        etObservacaoExercicio = findViewById(R.id.etObservacaoExercicio)
    }

    private fun configurarSpinners() {
        spinnerDiaSemana.adapter = criarAdapter(diasSemana)
        spinnerGrupoMuscular.adapter = criarAdapter(gruposMusculares)
        spinnerExercicio.adapter = criarAdapter(exerciciosDisponiveis)
    }

    private fun configurarBusca() {
        etBuscaAluno.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit

            override fun afterTextChanged(s: Editable?) {
                filtrarAlunos(s?.toString().orEmpty())
            }
        })
    }

    private fun configurarBotoes() {
        findViewById<Button>(R.id.btnAdicionarExercicio).setOnClickListener {
            adicionarExercicio()
        }

        findViewById<Button>(R.id.btnLimparMontagem).setOnClickListener {
            confirmarAcao(
                "Limpar montagem",
                "Deseja apagar os exercícios montados nesta tela?"
            ) {
                exerciciosMontados.clear()
                atualizarListaExercicios()
                mostrarFeedback("Montagem limpa. O treino salvo na API não foi alterado.")
            }
        }

        findViewById<Button>(R.id.btnSalvarTreinoPersonal).setOnClickListener {
            salvarTreino()
        }

        findViewById<Button>(R.id.btnApagarAluno).setOnClickListener {
            confirmarAcao(
                "Apagar aluno",
                "Deseja apagar este aluno e todo o treino salvo dele?"
            ) {
                apagarAluno()
            }
        }

        findViewById<Button>(R.id.btnVoltarPersonal).setOnClickListener {
            finish()
        }
    }

    private fun carregarAlunos() {
        progressBar.visibility = View.VISIBLE
        tvFeedbackPersonal.text = ""

        RetrofitClient.instance.listarAvaliacoes().enqueue(object : Callback<List<Avaliacao>> {
            override fun onResponse(call: Call<List<Avaliacao>>, response: Response<List<Avaliacao>>) {
                progressBar.visibility = View.GONE
                avaliacoes = response.body().orEmpty().sortedBy { it.nome.lowercase() }
                filtrarAlunos(etBuscaAluno.text.toString())

                if (avaliacoes.isEmpty()) {
                    tvDadosAluno.text = "Nenhum aluno cadastrado ainda."
                    tvStatusAluno.text = "Status do treino: aguardando cadastro."
                    tvTreinoAtual.text = "Quando um aluno preencher o questionário, ele aparecerá aqui."
                }
            }

            override fun onFailure(call: Call<List<Avaliacao>>, t: Throwable) {
                progressBar.visibility = View.GONE
                tvDadosAluno.text = "Não foi possível carregar os alunos."
                tvStatusAluno.text = "Verifique se a API está aberta na porta 8080."
                tvTreinoAtual.text = ""
                Toast.makeText(this@PersonalActivity, "Erro: ${t.message}", Toast.LENGTH_LONG).show()
            }
        })
    }

    private fun filtrarAlunos(termo: String) {
        alunosFiltrados = if (termo.isBlank()) {
            avaliacoes
        } else {
            avaliacoes.filter { it.nome.contains(termo, ignoreCase = true) }
        }

        spinnerAlunos.onItemSelectedListener = null
        spinnerAlunos.adapter = criarAdapter(
            if (alunosFiltrados.isEmpty()) {
                listOf("Nenhum aluno encontrado")
            } else {
                alunosFiltrados.map { "#${it.id ?: "-"} - ${it.nome}" }
            }
        )
        spinnerAlunos.isEnabled = alunosFiltrados.isNotEmpty()

        if (alunosFiltrados.isEmpty()) {
            alunoSelecionado = null
            tvDadosAluno.text = "Nenhum aluno encontrado para o filtro informado."
            tvStatusAluno.text = ""
            tvTreinoAtual.text = ""
            exerciciosMontados.clear()
            atualizarListaExercicios()
            return
        }

        spinnerAlunos.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                selecionarAluno(alunosFiltrados[position])
            }

            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }
        selecionarAluno(alunosFiltrados.first())
    }

    private fun selecionarAluno(avaliacao: Avaliacao) {
        alunoSelecionado = avaliacao
        tvDadosAluno.text = montarResumoAluno(avaliacao)
        tvStatusAluno.text = montarStatus(avaliacao)
        tvStatusAluno.setTextColor(
            Color.parseColor(
                if (avaliacao.treinoPersonalizado == true) "#047857" else "#2563EB"
            )
        )
        tvTreinoAtual.text = montarHistoricoTreino(avaliacao)
        etNomeTreino.setText(avaliacao.nomeTreino ?: "Treino personalizado de ${avaliacao.nome}")
        popularMontagemComTreino(avaliacao)
        mostrarFeedback("")
    }

    private fun adicionarExercicio() {
        val series = etSeries.text.toString().trim()
        val repeticoes = etRepeticoes.text.toString().trim()
        val descanso = etDescanso.text.toString().trim()

        if (series.isEmpty() || repeticoes.isEmpty() || descanso.isEmpty()) {
            Toast.makeText(this, "Informe séries, repetições e descanso.", Toast.LENGTH_SHORT).show()
            return
        }

        exerciciosMontados.add(
            ExercicioMontado(
                dia = spinnerDiaSemana.selectedItem.toString(),
                grupo = spinnerGrupoMuscular.selectedItem.toString(),
                exercicio = spinnerExercicio.selectedItem.toString(),
                series = series,
                repeticoes = repeticoes,
                descanso = descanso,
                observacao = etObservacaoExercicio.text.toString().trim()
            )
        )
        etObservacaoExercicio.text.clear()
        atualizarListaExercicios()
        mostrarFeedback("Exercício adicionado à montagem.")
    }

    private fun salvarTreino() {
        val aluno = alunoSelecionado
        val id = aluno?.id
        if (aluno == null || id == null) {
            Toast.makeText(this, "Selecione um aluno.", Toast.LENGTH_SHORT).show()
            return
        }

        if (exerciciosMontados.isEmpty()) {
            Toast.makeText(this, "Adicione pelo menos um exercício ao treino.", Toast.LENGTH_SHORT).show()
            return
        }

        val treino = TreinoPersonalizado(
            nomeTreino = etNomeTreino.text.toString().trim()
                .ifBlank { "Treino personalizado de ${aluno.nome}" },
            diaSemana = exerciciosMontados.map { it.dia }.distinct().joinToString(", "),
            grupoMuscular = exerciciosMontados.map { it.grupo }.distinct().joinToString(", "),
            exercicios = exerciciosMontados.joinToString("\n") { formatarLinhaApi(it) },
            series = exerciciosMontados.joinToString("\n") {
                "${it.exercicio}: ${normalizarSeries(it.series)}"
            },
            repeticoes = exerciciosMontados.joinToString("\n") {
                "${it.exercicio}: ${normalizarRepeticoes(it.repeticoes)}"
            },
            descanso = exerciciosMontados.joinToString("\n") {
                "${it.exercicio}: ${normalizarDescanso(it.descanso)}"
            },
            observacoes = montarObservacoesGerais()
        )

        progressBar.visibility = View.VISIBLE
        RetrofitClient.instance.personalizarTreino(id, treino).enqueue(object : Callback<Avaliacao> {
            override fun onResponse(call: Call<Avaliacao>, response: Response<Avaliacao>) {
                progressBar.visibility = View.GONE
                val body = response.body()
                if (response.isSuccessful && body != null) {
                    atualizarAlunoLocal(body)
                    mostrarFeedback("Treino salvo com sucesso.")
                    Toast.makeText(this@PersonalActivity, "Treino salvo com sucesso.", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this@PersonalActivity, "Erro ao salvar treino: ${response.code()}", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<Avaliacao>, t: Throwable) {
                progressBar.visibility = View.GONE
                Toast.makeText(this@PersonalActivity, "Erro: ${t.message}", Toast.LENGTH_LONG).show()
            }
        })
    }

    private fun apagarAluno() {
        val aluno = alunoSelecionado
        val id = aluno?.id
        if (id == null) {
            Toast.makeText(this, "Selecione um aluno.", Toast.LENGTH_SHORT).show()
            return
        }

        progressBar.visibility = View.VISIBLE
        RetrofitClient.instance.deletarAvaliacao(id).enqueue(object : Callback<Void> {
            override fun onResponse(call: Call<Void>, response: Response<Void>) {
                progressBar.visibility = View.GONE
                if (response.isSuccessful) {
                    avaliacoes = avaliacoes.filterNot { it.id == id }
                    alunoSelecionado = null
                    exerciciosMontados.clear()
                    filtrarAlunos(etBuscaAluno.text.toString())
                    mostrarFeedback("Aluno apagado com sucesso.")
                    Toast.makeText(this@PersonalActivity, "Aluno apagado com sucesso.", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this@PersonalActivity, "Erro ao apagar aluno: ${response.code()}", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<Void>, t: Throwable) {
                progressBar.visibility = View.GONE
                Toast.makeText(this@PersonalActivity, "Erro: ${t.message}", Toast.LENGTH_LONG).show()
            }
        })
    }

    private fun atualizarAlunoLocal(avaliacaoAtualizada: Avaliacao) {
        avaliacoes = if (avaliacoes.any { it.id == avaliacaoAtualizada.id }) {
            avaliacoes.map { if (it.id == avaliacaoAtualizada.id) avaliacaoAtualizada else it }
        } else {
            (avaliacoes + avaliacaoAtualizada).sortedBy { it.nome.lowercase() }
        }

        val termo = etBuscaAluno.text.toString()
        filtrarAlunos(termo)
        val novaPosicao = alunosFiltrados.indexOfFirst { it.id == avaliacaoAtualizada.id }
        if (novaPosicao >= 0) {
            spinnerAlunos.setSelection(novaPosicao)
        }
        selecionarAluno(avaliacaoAtualizada)
    }

    private fun popularMontagemComTreino(avaliacao: Avaliacao) {
        exerciciosMontados.clear()

        val linhasParseadas = avaliacao.exercicios
            .orEmpty()
            .lines()
            .mapNotNull { parsearLinhaTreino(it) }

        if (linhasParseadas.isNotEmpty()) {
            exerciciosMontados.addAll(linhasParseadas)
        } else {
            popularComTreinoAutomatico(avaliacao)
        }

        atualizarListaExercicios()
    }

    private fun popularComTreinoAutomatico(avaliacao: Avaliacao) {
        val dias = extrairDias(avaliacao.diaSemana)
        val grupo = escolherGrupo(avaliacao.grupoMuscular)
        val nomes = avaliacao.exercicios
            .orEmpty()
            .replace(".", "")
            .replace(" e ", ", ")
            .split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .ifEmpty { exerciciosDisponiveis.take(3) }

        val series = extrairNumero(avaliacao.series) ?: "3"
        val repeticoes = avaliacao.repeticoes?.takeIf { it.isNotBlank() } ?: "10"
        val descanso = avaliacao.descanso?.takeIf { it.isNotBlank() } ?: "60s"

        nomes.forEachIndexed { index, exercicio ->
            exerciciosMontados.add(
                ExercicioMontado(
                    dia = dias[index % dias.size],
                    grupo = grupo,
                    exercicio = exercicio,
                    series = series,
                    repeticoes = repeticoes,
                    descanso = descanso,
                    observacao = "Gerado automaticamente"
                )
            )
        }
    }

    private fun parsearLinhaTreino(linha: String): ExercicioMontado? {
        val partes = linha.split("|").map { it.trim() }
        if (partes.size < 6) {
            return null
        }

        val observacao = partes.drop(6)
            .joinToString(" | ")
            .removePrefix("Observação:")
            .trim()

        return ExercicioMontado(
            dia = partes[0],
            grupo = partes[1],
            exercicio = partes[2],
            series = partes[3]
                .replace("séries", "", ignoreCase = true)
                .replace("série", "", ignoreCase = true)
                .trim(),
            repeticoes = partes[4]
                .replace("repetições", "", ignoreCase = true)
                .replace("repetição", "", ignoreCase = true)
                .trim(),
            descanso = partes[5]
                .replace("descanso", "", ignoreCase = true)
                .trim(),
            observacao = observacao
        )
    }

    private fun atualizarListaExercicios() {
        tvListaExercicios.text = if (exerciciosMontados.isEmpty()) {
            "Nenhum exercício montado ainda. Escolha um dia, grupo muscular e exercício para começar."
        } else {
            exerciciosMontados
                .groupBy { it.dia }
                .entries
                .joinToString("\n\n") { (dia, itens) ->
                    val grupos = itens.map { it.grupo }.distinct().joinToString(", ")
                    val exercicios = itens.joinToString("\n") {
                        "- ${it.exercicio}: ${normalizarSeries(it.series)}, ${normalizarRepeticoes(it.repeticoes)}, descanso ${normalizarDescanso(it.descanso)}${formatarObservacaoCurta(it.observacao)}"
                    }
                    "$dia - $grupos\n$exercicios"
                }
        }
    }

    private fun montarResumoAluno(avaliacao: Avaliacao): String {
        val local = if (avaliacao.treinaEmCasa) "Treina em casa" else "Treina na academia"
        return """
            ${avaliacao.nome}
            Idade: ${avaliacao.idade} anos | Peso: ${avaliacao.peso ?: 0.0} kg | Altura: ${avaliacao.altura ?: 0.0} m
            Objetivo: ${avaliacao.objetivo}
            Nível: ${avaliacao.nivelAtividade} | Frequência: ${avaliacao.frequenciaSemanal ?: 3}x por semana | $local
            Restrições: ${avaliacao.restricoes?.ifBlank { "Não informado" } ?: "Não informado"}
        """.trimIndent()
    }

    private fun montarStatus(avaliacao: Avaliacao): String {
        return """
            Status do treino: ${avaliacao.statusTreino ?: "Gerado automaticamente"}
            Criado em: ${formatarData(avaliacao.dataCriacao)}
            Última alteração: ${formatarData(avaliacao.dataAtualizacao)}
        """.trimIndent()
    }

    private fun montarHistoricoTreino(avaliacao: Avaliacao): String {
        val treinoAtual = avaliacao.treino?.ifBlank { null }
            ?: avaliacao.exercicios?.ifBlank { null }
            ?: "Treino atual ainda não informado."

        val treinoAutomatico = avaliacao.treinoAutomatico?.ifBlank { null }
            ?: "Treino automático ainda não registrado."

        return buildString {
            appendLine("Treino gerado automaticamente:")
            appendLine(treinoAutomatico)
            appendLine()
            appendLine("Treino atual:")
            append(treinoAtual)
        }
    }

    private fun montarObservacoesGerais(): String {
        val observacoes = exerciciosMontados
            .filter { it.observacao.isNotBlank() }
            .joinToString("\n") {
                "${it.dia} - ${it.exercicio}: ${it.observacao}"
            }

        return observacoes.ifBlank { "Treino ajustado pelo personal." }
    }

    private fun formatarLinhaApi(item: ExercicioMontado): String {
        val observacao = item.observacao.ifBlank { "Sem observação" }
        return "${item.dia} | ${item.grupo} | ${item.exercicio} | ${normalizarSeries(item.series)} | ${normalizarRepeticoes(item.repeticoes)} | ${normalizarDescanso(item.descanso)} | Observação: $observacao"
    }

    private fun formatarObservacaoCurta(observacao: String): String {
        return if (observacao.isBlank()) "" else " | Obs.: $observacao"
    }

    private fun normalizarSeries(valor: String): String {
        return if (valor.contains("série", ignoreCase = true)) valor else "$valor séries"
    }

    private fun normalizarRepeticoes(valor: String): String {
        return if (valor.contains("repet", ignoreCase = true) || valor.contains("segundo", ignoreCase = true)) {
            valor
        } else {
            "$valor repetições"
        }
    }

    private fun normalizarDescanso(valor: String): String {
        return if (valor.endsWith("s", ignoreCase = true) || valor.contains("min", ignoreCase = true)) {
            valor
        } else {
            "${valor}s"
        }
    }

    private fun extrairDias(valor: String?): List<String> {
        val encontrados = diasSemana.filter { dia ->
            valor.orEmpty().contains(dia, ignoreCase = true)
                || valor.orEmpty().contains(dia.substringBefore("-"), ignoreCase = true)
        }
        return encontrados.ifEmpty { listOf(diasSemana.first()) }
    }

    private fun escolherGrupo(valor: String?): String {
        val texto = valor.orEmpty()
        return when {
            texto.contains("peito", ignoreCase = true) -> "Peito e tríceps"
            texto.contains("costas", ignoreCase = true) -> "Costas e bíceps"
            texto.contains("perna", ignoreCase = true) -> "Pernas"
            texto.contains("ombro", ignoreCase = true) -> "Ombros"
            texto.contains("cardio", ignoreCase = true) -> "Cardio"
            texto.contains("core", ignoreCase = true) -> "Core"
            else -> "Corpo inteiro"
        }
    }

    private fun extrairNumero(valor: String?): String? {
        return Regex("\\d+").find(valor.orEmpty())?.value
    }

    private fun criarAdapter(itens: List<String>): ArrayAdapter<String> {
        return ArrayAdapter(this, android.R.layout.simple_spinner_item, itens).also {
            it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
    }

    private fun confirmarAcao(titulo: String, mensagem: String, acao: () -> Unit) {
        AlertDialog.Builder(this)
            .setTitle(titulo)
            .setMessage(mensagem)
            .setPositiveButton("Confirmar") { _, _ -> acao() }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun mostrarFeedback(mensagem: String) {
        tvFeedbackPersonal.text = mensagem
        tvFeedbackPersonal.visibility = if (mensagem.isBlank()) View.GONE else View.VISIBLE
    }

    private fun formatarData(valor: String?): String {
        return valor
            ?.replace("T", " ")
            ?.take(16)
            ?.ifBlank { null }
            ?: "Não informado"
    }

    private data class ExercicioMontado(
        val dia: String,
        val grupo: String,
        val exercicio: String,
        val series: String,
        val repeticoes: String,
        val descanso: String,
        val observacao: String
    )
}
