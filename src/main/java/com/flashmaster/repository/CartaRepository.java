package com.flashmaster.repository;

import com.flashmaster.model.Carta;
import com.flashmaster.model.Dificuldade;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;

public interface CartaRepository extends JpaRepository<Carta, Long> {
    Page<Carta> findByBaralho_IdBaralho(Long idBaralho, Pageable pageable);
    Page<Carta> findByBaralho_IdBaralhoAndDificuldade(Long idBaralho, Dificuldade dificuldade, Pageable pageable);
    /** Cartas já vencidas, isto é, que devem ser revisadas agora. */
    Page<Carta> findByBaralho_IdBaralhoAndDataRevisaoLessThanEqual(Long idBaralho, LocalDateTime agora, Pageable pageable);
}
