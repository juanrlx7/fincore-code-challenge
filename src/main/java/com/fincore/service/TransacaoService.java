package com.fincore.service;

import com.fincore.domain.Transacao;
import com.fincore.repository.TransacaoRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class TransacaoService {

    private final TransacaoRepository transacaoRepository;

    // O Spring entrega o Repository pronto aqui
    public TransacaoService(TransacaoRepository transacaoRepository) {
        this.transacaoRepository = transacaoRepository;
    }

    // --- VALIDAÇÃO BÁSICA ---
    public void validarValorPositivo(BigDecimal valor) {
        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("O valor deve ser maior que zero.");
        }
    }

    // --- FUNCIONALIDADE 1: CADASTRO E ATUALIZAÇÃO ---
    public Transacao cadastrar(Transacao transacao) {
        validarValorPositivo(transacao.getValor());

        if ("LIQUIDADO".equalsIgnoreCase(transacao.getStatus()) && transacao.getDataLiquidacao() == null) {
            throw new IllegalArgumentException("Transação liquidada deve ter data de liquidação.");
        }

        if (transacao.getStatus() == null || transacao.getStatus().isBlank()) {
            transacao.setStatus("PENDENTE");
        }

        return transacaoRepository.save(transacao);
    }

    public Transacao atualizar(Long id, Transacao dadosNovos) {
        Optional<Transacao> busca = transacaoRepository.findById(id);
        if (busca.isEmpty()) {
            throw new IllegalArgumentException("Transação não encontrada.");
        }

        Transacao existente = busca.get();
        validarValorPositivo(dadosNovos.getValor());

        existente.setDescricao(dadosNovos.getDescricao());
        existente.setCategoria(dadosNovos.getCategoria());
        existente.setTipo(dadosNovos.getTipo());
        existente.setValor(dadosNovos.getValor());
        existente.setDataVencimento(dadosNovos.getDataVencimento());
        existente.setStatus(dadosNovos.getStatus());
        existente.setDataLiquidacao(dadosNovos.getDataLiquidacao());

        return transacaoRepository.save(existente);
    }

    // --- FUNCIONALIDADE 2: CONTAS A PAGAR E A RECEBER ---
    public List<Transacao> listarPorStatus(String status) {
        return transacaoRepository.findByStatus(status.toUpperCase());
    }

    public List<Transacao> listarVencidas(LocalDate dataReferencia) {
        List<Transacao> pendentes = transacaoRepository.findByStatus("PENDENTE");
        List<Transacao> vencidas = new ArrayList<>();

        for (Transacao t : pendentes) {
            if (t.estaVencida(dataReferencia)) {
                vencidas.add(t);
            }
        }

        return vencidas;
    }

    public Transacao liquidar(Long id, LocalDate dataLiquidacao) {
        Optional<Transacao> busca = transacaoRepository.findById(id);
        if (busca.isEmpty()) {
            throw new IllegalArgumentException("Transação não encontrada.");
        }

        Transacao transacao = busca.get();

        // Trava obrigatória: não deixa liquidar a mesma conta duas vezes
        if ("LIQUIDADO".equalsIgnoreCase(transacao.getStatus())) {
            throw new IllegalStateException("Esta transação já foi liquidada.");
        }

        if (dataLiquidacao == null) {
            dataLiquidacao = LocalDate.now();
        }

        transacao.setStatus("LIQUIDADO");
        transacao.setDataLiquidacao(dataLiquidacao);

        return transacaoRepository.save(transacao);
    }

    // --- REGRA DE RECORRÊNCIA (vamos completar na Funcionalidade 3) ---
    public LocalDate calcularDataRecorrencia(int ano, int mes, int diaDesejado) {
        YearMonth ym = YearMonth.of(ano, mes);
        int diaAjustado = Math.min(diaDesejado, ym.lengthOfMonth());
        return ym.atDay(diaAjustado);
    }
}
