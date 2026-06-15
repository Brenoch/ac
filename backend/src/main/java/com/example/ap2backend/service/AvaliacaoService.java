package com.example.ap2backend.service;

import com.example.ap2backend.model.Avaliacao;
import com.example.ap2backend.model.TreinoPersonalizadoRequest;
import com.example.ap2backend.repository.AvaliacaoRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class AvaliacaoService {
    private static final String STATUS_AUTOMATICO = "Gerado automaticamente";
    private static final String STATUS_EDITADO = "Editado pelo personal";

    private final AvaliacaoRepository repository;

    public AvaliacaoService(AvaliacaoRepository repository) {
        this.repository = repository;
    }

    public List<Avaliacao> listar() {
        return repository.findAll();
    }

    public Optional<Avaliacao> buscar(Long id) {
        return repository.findById(id);
    }

    public Avaliacao salvar(Avaliacao avaliacao) {
        LocalDateTime agora = LocalDateTime.now();
        avaliacao.setDataCriacao(agora);
        avaliacao.setDataAtualizacao(agora);
        preencherResultadoAutomatico(avaliacao);
        return repository.save(avaliacao);
    }

    public Optional<Avaliacao> atualizar(Long id, Avaliacao novosDados) {
        return repository.findById(id).map(avaliacao -> {
            avaliacao.setNome(novosDados.getNome());
            avaliacao.setIdade(novosDados.getIdade());
            avaliacao.setObjetivo(novosDados.getObjetivo());
            avaliacao.setNivelAtividade(novosDados.getNivelAtividade());
            avaliacao.setTempoDisponivel(novosDados.getTempoDisponivel());
            avaliacao.setTreinaEmCasa(novosDados.getTreinaEmCasa());
            avaliacao.setPeso(novosDados.getPeso());
            avaliacao.setAltura(novosDados.getAltura());
            avaliacao.setFrequenciaSemanal(novosDados.getFrequenciaSemanal());
            avaliacao.setRestricoes(novosDados.getRestricoes());
            avaliacao.setInteresses(novosDados.getInteresses());
            avaliacao.setDataAtualizacao(LocalDateTime.now());
            preencherResultadoAutomatico(avaliacao);
            return repository.save(avaliacao);
        });
    }

    public Optional<Avaliacao> personalizarTreino(Long id, TreinoPersonalizadoRequest treino) {
        return repository.findById(id).map(avaliacao -> {
            aplicarTreinoPersonalizado(avaliacao, treino);
            avaliacao.setTreinoPersonalizado(true);
            avaliacao.setStatusTreino(STATUS_EDITADO);
            avaliacao.setDataAtualizacao(LocalDateTime.now());
            return repository.save(avaliacao);
        });
    }

    public boolean deletar(Long id) {
        if (!repository.existsById(id)) {
            return false;
        }
        repository.deleteById(id);
        return true;
    }

    private void preencherResultadoAutomatico(Avaliacao avaliacao) {
        int tempo = valorOuZero(avaliacao.getTempoDisponivel());
        int frequencia = avaliacao.getFrequenciaSemanal() == null || avaliacao.getFrequenciaSemanal() <= 0
            ? 3
            : avaliacao.getFrequenciaSemanal();
        String objetivo = texto(avaliacao.getObjetivo());
        String nivel = texto(avaliacao.getNivelAtividade());
        String interesses = texto(avaliacao.getInteresses());
        boolean casa = Boolean.TRUE.equals(avaliacao.getTreinaEmCasa());

        String perfil;
        if (tempo < 30 || eh(nivel, "Sedentario") || eh(nivel, "Sedentário")) {
            perfil = "Plano inicial";
        } else if ((eh(nivel, "Avancado") || eh(nivel, "Avançado")) && tempo >= 45) {
            perfil = "Plano intenso";
        } else {
            perfil = "Plano equilibrado";
        }

        String local = casa ? "em casa" : "na academia";
        avaliacao.setResultado(perfil);
        avaliacao.setRecomendacao("Objetivo: " + objetivo + ". Foco em " + interesses
            + ". Sugestão: treinar " + local + " por " + tempo
            + " minutos, " + frequencia + " vezes por semana, com progressão gradual.");

        preencherCamposAutomaticos(avaliacao, objetivo, nivel, interesses, tempo, frequencia, casa);
        avaliacao.setTreinoPersonalizado(false);
        avaliacao.setStatusTreino(STATUS_AUTOMATICO);
        avaliacao.setTreino(formatarTreino(avaliacao));
        avaliacao.setTreinoAutomatico(avaliacao.getTreino());
    }

    private void preencherCamposAutomaticos(
        Avaliacao avaliacao,
        String objetivo,
        String nivel,
        String interesses,
        int tempo,
        int frequencia,
        boolean casa
    ) {
        int series = (eh(nivel, "Avancado") || eh(nivel, "Avançado")) ? 4 : 3;
        int descanso = (eh(nivel, "Sedentario") || eh(nivel, "Sedentário")) ? 60 : 45;

        avaliacao.setNomeTreino("Treino de " + objetivo + " - " + avaliacao.getResultado());
        avaliacao.setDiaSemana(diasPorFrequencia(frequencia));
        avaliacao.setDivisaoSemanal(frequencia + " treino(s) por semana, alternando esforço e recuperação.");

        if (eh(objetivo, "Ganho de massa")) {
            avaliacao.setGrupoMuscular("Peito, costas, pernas e ombros");
            avaliacao.setExercicios(casa
                ? "Agachamento livre, flexão de braço, remada com mochila, ponte de glúteo e prancha."
                : "Supino reto, puxada frontal, leg press, desenvolvimento e abdominal.");
            avaliacao.setSeries(series + " séries por exercício");
            avaliacao.setRepeticoes("8 a 12 repetições");
            avaliacao.setDescanso(descanso + "s");
            avaliacao.setObservacoes("Priorize execução controlada, carga progressiva e descanso adequado para hipertrofia.");
            return;
        }

        if (eh(objetivo, "Emagrecimento")) {
            avaliacao.setGrupoMuscular("Corpo inteiro e cardio");
            avaliacao.setExercicios(casa
                ? "Agachamento, corrida parada, flexão adaptada, abdominal e prancha."
                : "Esteira, remada baixa, agachamento, bicicleta e abdominal.");
            avaliacao.setSeries(series + " voltas em circuito");
            avaliacao.setRepeticoes("40 segundos por exercício");
            avaliacao.setDescanso(descanso + "s");
            avaliacao.setObservacoes("Mantenha ritmo constante, hidrate-se bem e respeite restrições: " + texto(avaliacao.getRestricoes()) + ".");
            return;
        }

        if (eh(objetivo, "Condicionamento")) {
            avaliacao.setGrupoMuscular("Cardiorrespiratório e core");
            avaliacao.setExercicios(casa
                ? "Corrida parada, burpee adaptado, afundo, escalador e prancha lateral."
                : "Bicicleta, esteira inclinada, remada, desenvolvimento e abdominal.");
            avaliacao.setSeries(series + " blocos de 6 minutos");
            avaliacao.setRepeticoes("Ritmo moderado a forte");
            avaliacao.setDescanso(descanso + "s");
            avaliacao.setObservacoes("Interesses considerados: " + interesses + ". Foque em constância e controle da respiração.");
            return;
        }

        avaliacao.setGrupoMuscular("Mobilidade, resistência leve e core");
        avaliacao.setExercicios(casa
            ? "Caminhada leve, agachamento no peso corporal, panturrilha, mobilidade de coluna e respiração."
            : "Esteira leve, cadeira extensora, puxada frontal leve, mobilidade e abdominal controlado.");
        avaliacao.setSeries(series + " séries confortáveis");
        avaliacao.setRepeticoes("10 a 15 repetições");
        avaliacao.setDescanso(descanso + "s");
        avaliacao.setObservacoes("Treino pensado para saúde e bem-estar. Aumente a intensidade aos poucos.");
    }

    private void aplicarTreinoPersonalizado(Avaliacao avaliacao, TreinoPersonalizadoRequest treino) {
        avaliacao.setNomeTreino(texto(treino.getNomeTreino()));
        avaliacao.setDiaSemana(texto(treino.getDiaSemana()));
        avaliacao.setGrupoMuscular(texto(treino.getGrupoMuscular()));
        avaliacao.setExercicios(texto(treino.getExercicios()));
        avaliacao.setSeries(texto(treino.getSeries()));
        avaliacao.setRepeticoes(texto(treino.getRepeticoes()));
        avaliacao.setDescanso(texto(treino.getDescanso()));
        avaliacao.setObservacoes(texto(treino.getObservacoes()));
        avaliacao.setDivisaoSemanal("Treino personalizado para " + avaliacao.getDiaSemana());
        avaliacao.setTreino(formatarTreino(avaliacao));
    }

    private String formatarTreino(Avaliacao avaliacao) {
        return "Nome do treino: " + texto(avaliacao.getNomeTreino()) + "\n"
            + "Dia da semana: " + texto(avaliacao.getDiaSemana()) + "\n"
            + "Divisão semanal: " + texto(avaliacao.getDivisaoSemanal()) + "\n"
            + "Grupo muscular: " + texto(avaliacao.getGrupoMuscular()) + "\n"
            + "Exercícios: " + texto(avaliacao.getExercicios()) + "\n"
            + "Séries: " + texto(avaliacao.getSeries()) + "\n"
            + "Repetições: " + texto(avaliacao.getRepeticoes()) + "\n"
            + "Descanso: " + texto(avaliacao.getDescanso()) + "\n"
            + "Observações: " + texto(avaliacao.getObservacoes());
    }

    private String diasPorFrequencia(int frequencia) {
        if (frequencia <= 2) {
            return "Terça-feira e quinta-feira";
        }
        if (frequencia == 3) {
            return "Segunda-feira, quarta-feira e sexta-feira";
        }
        if (frequencia == 4) {
            return "Segunda-feira, terça-feira, quinta-feira e sexta-feira";
        }
        return "Segunda-feira a sexta-feira";
    }

    private int valorOuZero(Integer valor) {
        return valor == null ? 0 : valor;
    }

    private String texto(String valor) {
        return valor == null || valor.isBlank() ? "Não informado" : valor;
    }

    private boolean eh(String valor, String esperado) {
        return valor != null && valor.equalsIgnoreCase(esperado);
    }
}
