package com.example.ap2backend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import java.time.LocalDateTime;

@Entity
public class Avaliacao {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nome;
    private Integer idade;
    private String objetivo;
    private String nivelAtividade;
    private Integer tempoDisponivel;
    private Boolean treinaEmCasa;
    private Double peso;
    private Double altura;
    private Integer frequenciaSemanal;

    @Column(columnDefinition = "TEXT")
    private String restricoes;

    private String interesses;
    private String resultado;

    @Column(columnDefinition = "TEXT")
    private String recomendacao;

    @Column(columnDefinition = "TEXT")
    private String treino;

    @Column(columnDefinition = "TEXT")
    private String treinoAutomatico;

    private String nomeTreino;
    private String diaSemana;
    private String divisaoSemanal;
    private String grupoMuscular;

    @Column(columnDefinition = "TEXT")
    private String exercicios;

    private String series;
    private String repeticoes;
    private String descanso;

    @Column(columnDefinition = "TEXT")
    private String observacoes;

    private Boolean treinoPersonalizado = false;
    private String statusTreino;
    private LocalDateTime dataCriacao;
    private LocalDateTime dataAtualizacao;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public Integer getIdade() {
        return idade;
    }

    public void setIdade(Integer idade) {
        this.idade = idade;
    }

    public String getObjetivo() {
        return objetivo;
    }

    public void setObjetivo(String objetivo) {
        this.objetivo = objetivo;
    }

    public String getNivelAtividade() {
        return nivelAtividade;
    }

    public void setNivelAtividade(String nivelAtividade) {
        this.nivelAtividade = nivelAtividade;
    }

    public Integer getTempoDisponivel() {
        return tempoDisponivel;
    }

    public void setTempoDisponivel(Integer tempoDisponivel) {
        this.tempoDisponivel = tempoDisponivel;
    }

    public Boolean getTreinaEmCasa() {
        return treinaEmCasa;
    }

    public void setTreinaEmCasa(Boolean treinaEmCasa) {
        this.treinaEmCasa = treinaEmCasa;
    }

    public Double getPeso() {
        return peso;
    }

    public void setPeso(Double peso) {
        this.peso = peso;
    }

    public Double getAltura() {
        return altura;
    }

    public void setAltura(Double altura) {
        this.altura = altura;
    }

    public Integer getFrequenciaSemanal() {
        return frequenciaSemanal;
    }

    public void setFrequenciaSemanal(Integer frequenciaSemanal) {
        this.frequenciaSemanal = frequenciaSemanal;
    }

    public String getRestricoes() {
        return restricoes;
    }

    public void setRestricoes(String restricoes) {
        this.restricoes = restricoes;
    }

    public String getInteresses() {
        return interesses;
    }

    public void setInteresses(String interesses) {
        this.interesses = interesses;
    }

    public String getResultado() {
        return resultado;
    }

    public void setResultado(String resultado) {
        this.resultado = resultado;
    }

    public String getRecomendacao() {
        return recomendacao;
    }

    public void setRecomendacao(String recomendacao) {
        this.recomendacao = recomendacao;
    }

    public String getTreino() {
        return treino;
    }

    public void setTreino(String treino) {
        this.treino = treino;
    }

    public String getTreinoAutomatico() {
        return treinoAutomatico;
    }

    public void setTreinoAutomatico(String treinoAutomatico) {
        this.treinoAutomatico = treinoAutomatico;
    }

    public String getNomeTreino() {
        return nomeTreino;
    }

    public void setNomeTreino(String nomeTreino) {
        this.nomeTreino = nomeTreino;
    }

    public String getDiaSemana() {
        return diaSemana;
    }

    public void setDiaSemana(String diaSemana) {
        this.diaSemana = diaSemana;
    }

    public String getDivisaoSemanal() {
        return divisaoSemanal;
    }

    public void setDivisaoSemanal(String divisaoSemanal) {
        this.divisaoSemanal = divisaoSemanal;
    }

    public String getGrupoMuscular() {
        return grupoMuscular;
    }

    public void setGrupoMuscular(String grupoMuscular) {
        this.grupoMuscular = grupoMuscular;
    }

    public String getExercicios() {
        return exercicios;
    }

    public void setExercicios(String exercicios) {
        this.exercicios = exercicios;
    }

    public String getSeries() {
        return series;
    }

    public void setSeries(String series) {
        this.series = series;
    }

    public String getRepeticoes() {
        return repeticoes;
    }

    public void setRepeticoes(String repeticoes) {
        this.repeticoes = repeticoes;
    }

    public String getDescanso() {
        return descanso;
    }

    public void setDescanso(String descanso) {
        this.descanso = descanso;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }

    public Boolean getTreinoPersonalizado() {
        return treinoPersonalizado;
    }

    public void setTreinoPersonalizado(Boolean treinoPersonalizado) {
        this.treinoPersonalizado = treinoPersonalizado;
    }

    public String getStatusTreino() {
        return statusTreino;
    }

    public void setStatusTreino(String statusTreino) {
        this.statusTreino = statusTreino;
    }

    public LocalDateTime getDataCriacao() {
        return dataCriacao;
    }

    public void setDataCriacao(LocalDateTime dataCriacao) {
        this.dataCriacao = dataCriacao;
    }

    public LocalDateTime getDataAtualizacao() {
        return dataAtualizacao;
    }

    public void setDataAtualizacao(LocalDateTime dataAtualizacao) {
        this.dataAtualizacao = dataAtualizacao;
    }
}
