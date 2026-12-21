package com.fincore.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "transacoes")
public class Transacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String descricao;

    @Column(nullable = false)
    private String categoria;

    @Column(nullable = false)
    private String tipo; // RECEITA ou DESPESA

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal valor;

    @Column(nullable = false)
    private LocalDate dataVencimento;

    @Column(nullable = false)
    private String status; // PENDENTE, LIQUIDADO, CANCELADO

    private LocalDate dataLiquidacao;

    public Transacao() {
    }

    public boolean estaVencida(LocalDate dataReferencia) {
        return "PENDENTE".equals(status) && dataVencimento.isBefore(dataReferencia);
    }

    // Getters e Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }

    public LocalDate getDataVencimento() {
        return dataVencimento;
    }

    public void setDataVencimento(LocalDate dataVencimento) {
        this.dataVencimento = dataVencimento;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDate getDataLiquidacao() {
        return dataLiquidacao;
    }

    public void setDataLiquidacao(LocalDate dataLiquidacao) {
        this.dataLiquidacao = dataLiquidacao;
    }
}package com.fincore.domain;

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
