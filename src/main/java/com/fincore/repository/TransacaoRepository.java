package com.fincore.repository;

import com.fincore.domain.Transacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransacaoRepository extends JpaRepository<Transacao, Long> {

    // O Spring cria o SQL sozinho só de ler o nome desses métodos!
    List<Transacao> findByStatus(String status);

    List<Transacao> findByTipo(String tipo);
}
