package com.fincore.service;

import com.fincore.domain.Transacao;
import com.fincore.repository.TransacaoRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Service
public class TransacaoService {

    private final TransacaoRepository transacaoRepository;

    // O Spring entrega o Repository pronto aqui (Injeção de Dependência)
    public TransacaoService(TransacaoRepository transacaoRepository) {
        this.transacaoRepository = transacaoRepository;
    }

    // validação básica para não ter número negativp
    public void validarValorPositivo(BigDecimal valor) {
        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("O valor deve ser maior que zero.");
        }
    }

    // --- FUNCIONALIDADE 1: CADASTRO E ATUALIZAÇÃO ---
    public Transacao cadastrar(Transacao transacao) {
        validarValorPositivo(transacao.getValor());

        // Se já vier como LIQUIDADO, precisa ter data de liquidação
        if ("LIQUIDADO".equalsIgnoreCase(transacao.getStatus()) && transacao.getDataLiquidacao() == null) {
            throw new IllegalArgumentException("Transação liquidada deve ter data de liquidação.");
        }

        // Se não informar status, começa como PENDENTE
        if (transacao.getStatus() == null || transacao.getStatus().isBlank()) {
            transacao.setStatus("PENDENTE");
        }

        return transacaoRepository.save(transacao);
    }

    public Transacao atualizar(Long id, Transacao dadosNovos) {
        Transacao existente = transacaoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Transação não encontrada."));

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
        return transacaoRepository.findByStatus("PENDENTE").stream()
                .filter(t -> t.estaVencida(dataReferencia))
                .toList();
    }

    public Transacao liquidar(Long id, LocalDate dataLiquidacao) {
        Transacao transacao = transacaoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Transação não encontrada."));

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
}package com.fincore.service;

import com.fincore.domain.Transacao;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

public class TransacaoService {

    // Regra 1: não aceita valor zero ou negativo
    public void validarValorPositivo(BigDecimal valor) {
        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("O valor inserido deve ser maior que zero.");
        }
    }

    // Regra 2: se o mês tiver menos dias (ex: fevereiro), usa o último dia válido
    public LocalDate calcularDataRecorrencia(int ano, int mes, int diaDesejado) {
        YearMonth ym = YearMonth.of(ano, mes);
        int diaAjustado = Math.min(diaDesejado, ym.lengthOfMonth());
        return ym.atDay(diaAjustado);
    }

    // Regra 3: liquidar uma conta (vamos completar a trava contra duplicidade no PC)
    public void liquidar(Transacao transacao, LocalDate dataLiquidacao) {
        if (transacao == null) {
            throw new IllegalArgumentException("Transação não encontrada.");
        }
        // TODO no PC: verificar se o status já é "LIQUIDADO" e bloquear
        // TODO no PC: mudar status para "LIQUIDADO" e salvar dataLiquidacao
    }
}
