package com.fincore.service;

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
