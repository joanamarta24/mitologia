package com.example.mitologia.repository;

import com.example.mitologia.entity.Deus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface DeusRepository extends JpaRepository<Deus, Long> {

    // Busca por mitologia
    List<Deus> findByMitologia(String mitologia);

    // Busca por nome (contém)
    List<Deus> findByNomeContainingIgnoreCase(String nome);

    // Busca por domínio
    @Query("SELECT d FROM Deus d WHERE LOWER(d.dominio) LIKE LOWER(CONCAT('%', :dominio, '%'))")
    List<Deus> findByDominioContaining(@Param("dominio") String dominio);

    // Busca avançada
    @Query("SELECT d FROM Deus d WHERE " +
            "(:nome IS NULL OR LOWER(d.nome) LIKE LOWER(CONCAT('%', :nome, '%'))) AND " +
            "(:mitologia IS NULL OR d.mitologia = :mitologia) AND " +
            "(:dominio IS NULL OR LOWER(d.dominio) LIKE LOWER(CONCAT('%', :dominio, '%')))")
    List<Deus> buscarAvancado(
            @Param("nome") String nome,
            @Param("mitologia") String mitologia,
            @Param("dominio") String dominio
    );

    // Contagem por mitologia - MÉTODO ADICIONADO AQUI!
    @Query("SELECT d.mitologia, COUNT(d) as quantidade FROM Deus d GROUP BY d.mitologia ORDER BY quantidade DESC")
    List<Object[]> contarPorMitologia();

    // Contagem total de deuses
    @Query("SELECT COUNT(d) FROM Deus d")
    Long countTotal();

    // Deuses mais recentes
    List<Deus> findTop10ByOrderByDataCadastroDesc();

    // Busca por família
    List<Deus> findByFamiliaContainingIgnoreCase(String familia);

    // Busca por símbolos
    @Query("SELECT d FROM Deus d WHERE LOWER(d.simbolos) LIKE LOWER(CONCAT('%', :simbolo, '%'))")
    List<Deus> findBySimbolo(@Param("simbolo") String simbolo);

    // Deuses por país de origem
    @Query("SELECT d.paisOrigem, COUNT(d) FROM Deus d WHERE d.paisOrigem IS NOT NULL GROUP BY d.paisOrigem")
    List<Object[]> contarPorPaisOrigem();

    // Deuses por domínio específico
    @Query("SELECT d.dominio, COUNT(d) FROM Deus d GROUP BY d.dominio HAVING COUNT(d) > 0 ORDER BY COUNT(d) DESC")
    List<Object[]> contarPorDominio();

    // Busca de deuses relacionados (mesma família ou domínio)
    @Query("SELECT d FROM Deus d WHERE " +
            "(d.familia LIKE %:familia% OR d.dominio LIKE %:dominio%) AND d.id != :excluirId")
    List<Deus> findRelacionados(
            @Param("familia") String familia,
            @Param("dominio") String dominio,
            @Param("excluirId") Long excluirId
    );

    // Estatísticas por período de cadastro
    @Query("SELECT FUNCTION('DATE', d.dataCadastro) as data, COUNT(d) as cadastros " +
            "FROM Deus d " +
            "WHERE d.dataCadastro BETWEEN :inicio AND :fim " +
            "GROUP BY FUNCTION('DATE', d.dataCadastro) " +
            "ORDER BY data")
    List<Object[]> contarCadastrosPorPeriodo(
            @Param("inicio") java.time.LocalDateTime inicio,
            @Param("fim") java.time.LocalDateTime fim
    );

    // Deuses com imagens vs sem imagens
    @Query("SELECT " +
            "CASE WHEN d.imagemUrl IS NULL OR d.imagemUrl = '' THEN 'Sem Imagem' ELSE 'Com Imagem' END, " +
            "COUNT(d) " +
            "FROM Deus d " +
            "GROUP BY CASE WHEN d.imagemUrl IS NULL OR d.imagemUrl = '' THEN 'Sem Imagem' ELSE 'Com Imagem' END")
    List<Object[]> contarPorStatusImagem();

    // Top deuses por comprimento da história
    @Query("SELECT d.nome, LENGTH(d.historia) as tamanhoHistoria " +
            "FROM Deus d " +
            "WHERE d.historia IS NOT NULL " +
            "ORDER BY tamanhoHistoria DESC")
    List<Object[]> findTopDeusesPorTamanhoHistoria(@Param("limit") int limit);

    // Deuses sem informações específicas
    @Query("SELECT d FROM Deus d WHERE " +
            "(d.historia IS NULL OR d.historia = '') OR " +
            "(d.imagemUrl IS NULL OR d.imagemUrl = '')")
    List<Deus> findDeusesIncompletos();
}