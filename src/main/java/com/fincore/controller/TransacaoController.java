package com.fincore.controller;

import com.fincore.domain.Transacao;
import com.fincore.service.TransacaoService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/transacoes")
public class TransacaoController {

    private final TransacaoService transacaoService;

    public TransacaoController(TransacaoService transacaoService) {
        this.transacaoService = transacaoService;
    }

    // --- FUNCIONALIDADE 1: CADASTRO, CONSULTA E ATUALIZAÇÃO ---
    @PostMapping
    public ResponseEntity<Transacao> cadastrar(@RequestBody Transacao transacao) {
        Transacao salva = transacaoService.cadastrar(transacao);
        return ResponseEntity.status(HttpStatus.CREATED).body(salva);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Transacao> atualizar(@PathVariable Long id, @RequestBody Transacao dadosNovos) {
        Transacao atualizada = transacaoService.atualizar(id, dadosNovos);
        return ResponseEntity.ok(atualizada);
    }

    @GetMapping("/status/{status}")
    public List<Transacao> listarPorStatus(@PathVariable String status) {
        return transacaoService.listarPorStatus(status);
    }

    // --- FUNCIONALIDADE 2: CONTAS VENCIDAS E LIQUIDAÇÃO ---
    @GetMapping("/vencidas")
    public List<Transacao> listarVencidas(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataReferencia) {
        if (dataReferencia == null) {
            dataReferencia = LocalDate.now();
        }
        return transacaoService.listarVencidas(dataReferencia);
    }

    @PatchMapping("/{id}/liquidar")
    public ResponseEntity<Transacao> liquidar(
            @PathVariable Long id,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataLiquidacao) {
        Transacao liquidada = transacaoService.liquidar(id, dataLiquidacao);
        return ResponseEntity.ok(liquidada);
    }

    // --- FUNCIONALIDADE 3: RECORRÊNCIAS MENSAIS ---
    @PostMapping("/recorrentes")
    public ResponseEntity<List<Transacao>> gerarRecorrencias(
            @RequestBody Transacao modelo,
            @RequestParam int anoInicial,
            @RequestParam int mesInicial,
            @RequestParam int diaDesejado,
            @RequestParam int quantidadeMeses) {
        List<Transacao> geradas = transacaoService.gerarRecorrencias(
                modelo, anoInicial, mesInicial, diaDesejado, quantidadeMeses
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(geradas);
    }

    // --- FUNCIONALIDADE 4: FLUXO DE CAIXA E RELATÓRIOS ---
    @GetMapping("/fluxo-de-caixa")
    public Map<String, BigDecimal> calcularFluxoDeCaixa(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim,
            @RequestParam(required = false) String categoria) {
        return transacaoService.calcularFluxoDeCaixa(inicio, fim, categoria);
    }
}