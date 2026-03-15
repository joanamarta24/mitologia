package com.example.mitologia.repository;

import com.example.mitologia.entity.Contribuicao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ContribuicaoRepository extends JpaRepository<Contribuicao, Long> {

    List<Contribuicao> findByStatus(String status);

    List<Contribuicao> findByUsuarioId(Long usuarioId);

    @Query("SELECT c.tipo, COUNT(c) FROM Contribuicao c GROUP BY c.tipo")
    List<Object[]> contarPorTipo();

    @Query("SELECT c.itemRelacionado, COUNT(c) FROM Contribuicao c " +
            "WHERE c.itemRelacionado IS NOT NULL GROUP BY c.itemRelacionado " +
            "ORDER BY COUNT(c) DESC")
    List<Object[]> topItensContribuidos(int limit);
}