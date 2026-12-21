package com.fincore.controller;

import com.fincore.domain.Transacao;
import com.fincore.repository.TransacaoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/transacoes")
public class TransacaoController {

    private final TransacaoRepository transacaoRepository;

    public TransacaoController(TransacaoRepository transacaoRepository) {
        this.transacaoRepository = transacaoRepository;
    }

    // Listar todas as transações (GET http://localhost:8080/api/transacoes)
    @GetMapping
    public List<Transacao> listarTodas() {
        return transacaoRepository.findAll();
    }

    // Cadastrar nova transação (POST http://localhost:8080/api/transacoes)
    @PostMapping
    public ResponseEntity<Transacao> criar(@RequestBody Transacao transacao) {
        Transacao salva = transacaoRepository.save(transacao);
        return ResponseEntity.status(HttpStatus.CREATED).body(salva);
    }

    // Deletar uma transação pelo ID (DELETE http://localhost:8080/api/transacoes/1)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        if (!transacaoRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        transacaoRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
