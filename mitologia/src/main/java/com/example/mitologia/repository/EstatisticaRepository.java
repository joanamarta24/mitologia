package com.example.mitologia.repository;

import com.example.mitologia.entity.Estatistica;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface EstatisticaRepository extends JpaRepository<Estatistica, Long> {

    // Métodos de contagem
    Long countByTipo(String tipo);

    // Método para contar por tipo e período
    @Query("SELECT COUNT(e) FROM Estatistica e WHERE e.tipo = :tipo AND e.dataRegistro BETWEEN :inicio AND :fim")
    Long countByTipoAndDataRegistroBetween(
            @Param("tipo") String tipo,
            @Param("inicio") LocalDateTime inicio,
            @Param("fim") LocalDateTime fim
    );

    // Método para buscar por tipo após uma data
    @Query("SELECT e FROM Estatistica e WHERE e.tipo = :tipo AND e.dataRegistro > :data")
    List<Estatistica> findByTipoAndDataRegistroAfter(
            @Param("tipo") String tipo,
            @Param("data") LocalDateTime data
    );

    // Páginas mais acessadas
    @Query("SELECT e.elemento, COUNT(e) as acessos " +
            "FROM Estatistica e " +
            "WHERE e.tipo = 'acesso_pagina' " +
            "GROUP BY e.elemento " +
            "ORDER BY acessos DESC")
    List<Object[]> findPaginasMaisAcessadas(@Param("limit") int limit);

    // Termos mais pesquisados
    @Query("SELECT e.elemento, COUNT(e) as pesquisas " +
            "FROM Estatistica e " +
            "WHERE e.tipo = 'pesquisa' " +
            "GROUP BY e.elemento " +
            "ORDER BY pesquisas DESC")
    List<Object[]> findTermosMaisPesquisados(@Param("limit") int limit);

    // Elementos mais clicados
    @Query("SELECT e.elemento, COUNT(e) as cliques " +
            "FROM Estatistica e " +
            "WHERE e.tipo = 'clique' " +
            "GROUP BY e.elemento " +
            "ORDER BY cliques DESC")
    List<Object[]> findElementosMaisClicados(@Param("limit") int limit);

    // Downloads mais realizados
    @Query("SELECT e.elemento, COUNT(e) as downloads " +
            "FROM Estatistica e " +
            "WHERE e.tipo = 'download' " +
            "GROUP BY e.elemento " +
            "ORDER BY downloads DESC")
    List<Object[]> findDownloadsMaisRealizados(@Param("limit") int limit);

    // Erros mais comuns
    @Query("SELECT e.elemento, COUNT(e) as erros " +
            "FROM Estatistica e " +
            "WHERE e.tipo = 'erro' " +
            "GROUP BY e.elemento " +
            "ORDER BY erros DESC")
    List<Object[]> findErrosMaisComuns(@Param("limit") int limit);

    // Buscar eventos por tipo
    List<Estatistica> findByTipo(String tipo);

    // Buscar eventos por elemento
    List<Estatistica> findByElementoContaining(String elemento);

    // Buscar eventos por período
    List<Estatistica> findByDataRegistroBetween(LocalDateTime inicio, LocalDateTime fim);

    // Buscar eventos por tipo e elemento
    List<Estatistica> findByTipoAndElemento(String tipo, String elemento);
}