package com.fincore.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Transacao {
    private Long id;
    private String descricao;
    private String categoria;
    private String tipo; // RECEITA ou DESPESA
    private BigDecimal valor;
    private LocalDate dataVencimento;
    private String status; // PENDENTE, LIQUIDADO, CANCELADO
    private LocalDate dataLiquidacao;

    public boolean estaVencida(LocalDate dataReferencia) {
        return "PENDENTE".equals(status) && dataVencimento.isBefore(dataReferencia);
    }
}
