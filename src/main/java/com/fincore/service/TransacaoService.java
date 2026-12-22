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
import java.util.HashMap;
import java.util.Map;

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
    // --- FUNCIONALIDADE 3: TRANSAÇÕES RECORRENTES ---
    public List<Transacao> gerarRecorrencias(Transacao modelo, int anoInicial, int mesInicial, int diaDesejado, int quantidadeMeses) {
        validarValorPositivo(modelo.getValor());

        if (quantidadeMeses <= 0) {
            throw new IllegalArgumentException("A quantidade de meses deve ser maior que zero.");
        }

        List<Transacao> existentes = transacaoRepository.findAll();
        List<Transacao> geradas = new ArrayList<>();
        YearMonth mesAtual = YearMonth.of(anoInicial, mesInicial);

        for (int i = 0; i < quantidadeMeses; i++) {
            LocalDate dataVenc = calcularDataRecorrencia(mesAtual.getYear(), mesAtual.getMonthValue(), diaDesejado);

            // Trava anti-duplicidade: checa se já existe igual no banco
            boolean jaExiste = false;
            for (Transacao t : existentes) {
                boolean mesmaDescricao = t.getDescricao().equalsIgnoreCase(modelo.getDescricao());
                boolean mesmoTipo = t.getTipo().equalsIgnoreCase(modelo.getTipo());
                boolean mesmaData = t.getDataVencimento().equals(dataVenc);

                if (mesmaDescricao && mesmoTipo && mesmaData) {
                    jaExiste = true;
                    break;
                }
            }

            if (!jaExiste) {
                Transacao nova = new Transacao();
                nova.setDescricao(modelo.getDescricao());
                nova.setCategoria(modelo.getCategoria());
                nova.setTipo(modelo.getTipo().toUpperCase());
                nova.setValor(modelo.getValor());
                nova.setDataVencimento(dataVenc);
                nova.setStatus("PENDENTE");

                Transacao salva = transacaoRepository.save(nova);
                geradas.add(salva);
                existentes.add(salva); // evita duplicar na mesma rodada
            }

            mesAtual = mesAtual.plusMonths(1);
        }

        return geradas;
    }

    // --- FUNCIONALIDADE 4: FLUXO DE CAIXA E RELATÓRIOS ---
    public Map<String, BigDecimal> calcularFluxoDeCaixa(LocalDate inicio, LocalDate fim, String categoria) {
        List<Transacao> todas = transacaoRepository.findAll();

        BigDecimal receitasLiquidadas = BigDecimal.ZERO;
        BigDecimal despesasLiquidadas = BigDecimal.ZERO;
        BigDecimal receitasPendentes = BigDecimal.ZERO;
        BigDecimal despesasPendentes = BigDecimal.ZERO;

        for (Transacao t : todas) {
            // Se o usuário informou categoria, ignora as de outras categorias
            if (categoria != null && !categoria.isBlank() && !categoria.equalsIgnoreCase(t.getCategoria())) {
                continue;
            }

            // REALIZADO: olha sempre para a DATA DE LIQUIDAÇÃO
            if ("LIQUIDADO".equalsIgnoreCase(t.getStatus()) && t.getDataLiquidacao() != null) {
                LocalDate dataLiq = t.getDataLiquidacao();
                boolean dentroDoPeriodo = !dataLiq.isBefore(inicio) && !dataLiq.isAfter(fim);

                if (dentroDoPeriodo) {
                    if ("RECEITA".equalsIgnoreCase(t.getTipo())) {
                        receitasLiquidadas = receitasLiquidadas.add(t.getValor());
                    } else if ("DESPESA".equalsIgnoreCase(t.getTipo())) {
                        despesasLiquidadas = despesasLiquidadas.add(t.getValor());
                    }
                }
            }

            // PENDENTE / PROJEÇÃO: olha sempre para a DATA DE VENCIMENTO
            if ("PENDENTE".equalsIgnoreCase(t.getStatus()) && t.getDataVencimento() != null) {
                LocalDate dataVenc = t.getDataVencimento();
                boolean dentroDoPeriodo = !dataVenc.isBefore(inicio) && !dataVenc.isAfter(fim);

                if (dentroDoPeriodo) {
                    if ("RECEITA".equalsIgnoreCase(t.getTipo())) {
                        receitasPendentes = receitasPendentes.add(t.getValor());
                    } else if ("DESPESA".equalsIgnoreCase(t.getTipo())) {
                        despesasPendentes = despesasPendentes.add(t.getValor());
                    }
                }
            }
        }

        BigDecimal saldoRealizado = receitasLiquidadas.subtract(despesasLiquidadas);
        BigDecimal saldoPendente = receitasPendentes.subtract(despesasPendentes);
        BigDecimal projecaoSaldo = saldoRealizado.add(saldoPendente);

        Map<String, BigDecimal> relatorio = new HashMap<>();
        relatorio.put("receitasLiquidadas", receitasLiquidadas);
        relatorio.put("despesasLiquidadas", despesasLiquidadas);
        relatorio.put("saldoRealizado", saldoRealizado);
        relatorio.put("receitasPendentes", receitasPendentes);
        relatorio.put("despesasPendentes", despesasPendentes);
        relatorio.put("projecaoSaldo", projecaoSaldo);

        return relatorio;
    }
}
