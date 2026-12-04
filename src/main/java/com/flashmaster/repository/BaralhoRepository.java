package com.flashmaster.repository;

import com.flashmaster.model.Baralho;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BaralhoRepository extends JpaRepository<Baralho, Long> {
    Page<Baralho> findByUser_IdUser(Long idUser, Pageable pageable);
    Page<Baralho> findByUser_IdUserAndCategoriaIgnoreCase(Long idUser, String categoria, Pageable pageable);
}
