package com.example.ap2backend.controller;

import com.example.ap2backend.model.Avaliacao;
import com.example.ap2backend.model.TreinoPersonalizadoRequest;
import com.example.ap2backend.service.AvaliacaoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/avaliacoes")
@CrossOrigin(origins = "*")
@Tag(name = "Avaliações", description = "Endpoints do questionário fitness")
public class AvaliacaoController {
    private final AvaliacaoService service;

    public AvaliacaoController(AvaliacaoService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Lista todas as avaliações salvas")
    public List<Avaliacao> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca uma avaliação pelo id")
    public ResponseEntity<Avaliacao> buscar(@PathVariable("id") Long id) {
        return service.buscar(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(summary = "Cria uma avaliação e gera recomendação personalizada")
    public ResponseEntity<Avaliacao> salvar(@RequestBody Avaliacao avaliacao) {
        Avaliacao salva = service.salvar(avaliacao);
        return ResponseEntity.created(URI.create("/api/avaliacoes/" + salva.getId())).body(salva);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza uma avaliação existente")
    public ResponseEntity<Avaliacao> atualizar(@PathVariable("id") Long id, @RequestBody Avaliacao avaliacao) {
        return service.atualizar(id, avaliacao)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/treino")
    @Operation(summary = "Personaliza apenas o treino de uma avaliação")
    public ResponseEntity<Avaliacao> personalizarTreino(
        @PathVariable("id") Long id,
        @RequestBody TreinoPersonalizadoRequest treino
    ) {
        return service.personalizarTreino(id, treino)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remove uma avaliação")
    public ResponseEntity<Void> deletar(@PathVariable("id") Long id) {
        if (!service.deletar(id)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.noContent().build();
    }
}
