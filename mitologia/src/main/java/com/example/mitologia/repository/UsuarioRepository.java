package com.example.mitologia.repository;

import com.example.mitologia.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmail(String email);

    List<Usuario> findByInteresse(String interesse);


    // Estatísticas
    @Query("SELECT u.interesse, COUNT(u) FROM Usuario u GROUP BY u.interesse")
    List<Object[]> contarPorInteresse();

    @Query("SELECT COUNT(u) FROM Usuario u WHERE u.ativo = true")
    Long countUsuariosAtivos();

    @Query("SELECT u.pais, COUNT(u) FROM Usuario u WHERE u.pais IS NOT NULL GROUP BY u.pais")
    List<Object[]> contarPorPais();


    // Adicione estes métodos:
    Long countByAtivoTrue();

    // Método para verificar se email existe
    boolean existsByEmail(String email);
}
