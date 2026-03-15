package com.example.mitologia.service;

import com.example.mitologia.entity.Usuario;
import com.example.mitologia.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Transactional
    public Usuario cadastrarUsuario(Usuario usuario) {
        // Verifica se email já existe
        Optional<Usuario> existente = usuarioRepository.findByEmail(usuario.getEmail());
        if (existente.isPresent()) {
            throw new RuntimeException("Email já cadastrado");
        }

        // Define valores padrão para campo String
        if (usuario.getAtivo() == null || usuario.getAtivo().isEmpty()) {
            usuario.setAtivo("S"); // Valor padrão
        } else {
            // Normaliza o valor
            String ativo = usuario.getAtivo().toUpperCase();
            if (ativo.equals("S") || ativo.equals("SIM") || ativo.equals("TRUE") || ativo.equals("1")) {
                usuario.setAtivo("S");
            } else if (ativo.equals("N") || ativo.equals("NÃO") || ativo.equals("NAO") || ativo.equals("FALSE") || ativo.equals("0")) {
                usuario.setAtivo("N");
            }
        }

        if (usuario.getNewsletter() == null) {
            usuario.setNewsletter(true);
        }
        if (usuario.getDataRegistro() == null) {
            usuario.setDataRegistro(LocalDateTime.now());
        }

        return usuarioRepository.save(usuario);
    }

    public List<Usuario> getAllUsuarios() {
        return usuarioRepository.findAll();
    }

    public Map<String, Long> getContagemPorInteresse() {
        List<Usuario> usuarios = usuarioRepository.findAll();
        return usuarios.stream()
                .filter(u -> u.getInteresse() != null && !u.getInteresse().isEmpty())
                .collect(Collectors.groupingBy(
                        Usuario::getInteresse,
                        Collectors.counting()
                ));
    }

    public Map<String, Long> getContagemPorPais() {
        List<Usuario> usuarios = usuarioRepository.findAll();
        return usuarios.stream()
                .filter(u -> u.getPais() != null && !u.getPais().isEmpty())
                .collect(Collectors.groupingBy(
                        Usuario::getPais,
                        Collectors.counting()
                ));
    }

    public Long getTotalUsuariosAtivos() {
        // Conta usuários com ativo = "S"
        return usuarioRepository.findAll().stream()
                .filter(u -> "S".equalsIgnoreCase(u.getAtivo()))
                .count();
    }

    public Optional<Usuario> getUsuarioByEmail(String email) {
        return usuarioRepository.findByEmail(email);
    }

    // MÉTODOS ADICIONAIS PARA TRABALHAR COM O CAMPO STRING

    public List<Usuario> getUsuariosAtivos() {
        return usuarioRepository.findAll().stream()
                .filter(u -> "S".equalsIgnoreCase(u.getAtivo()))
                .collect(Collectors.toList());
    }

    public List<Usuario> getUsuariosInativos() {
        return usuarioRepository.findAll().stream()
                .filter(u -> "N".equalsIgnoreCase(u.getAtivo()))
                .collect(Collectors.toList());
    }

    @Transactional
    public void ativarUsuario(Long id) {
        usuarioRepository.findById(id).ifPresent(usuario -> {
            usuario.setAtivo("S");
            usuarioRepository.save(usuario);
        });
    }

    @Transactional
    public void desativarUsuario(Long id) {
        usuarioRepository.findById(id).ifPresent(usuario -> {
            usuario.setAtivo("N");
            usuarioRepository.save(usuario);
        });
    }

    // Método para converter valores
    public String converterParaString(boolean valor) {
        return valor ? "S" : "N";
    }

    public boolean converterParaBoolean(String valor) {
        return "S".equalsIgnoreCase(valor);
    }

}