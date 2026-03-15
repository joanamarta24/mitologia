package com.example.mitologia.controller;

import com.example.mitologia.entity.Usuario;
import com.example.mitologia.service.EstatisticaService;
import com.example.mitologia.service.UsuarioService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/usuarios")
@CrossOrigin(origins = "*")
public class UsuarioController {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private EstatisticaService estatisticaService;

    @PostMapping("/cadastrar")
    public ResponseEntity<?> cadastrarUsuario(
            @Valid @RequestBody Usuario usuario,
            HttpServletRequest request) {

        try {
            Usuario novoUsuario = usuarioService.cadastrarUsuario(usuario);

            // REGISTRAR O CLIQUE DO CADASTRO
            estatisticaService.registrarClique("cadastro_usuario",
                    "{\"email\": \"" + usuario.getEmail() + "\"}", request);

            return ResponseEntity.status(HttpStatus.CREATED).body(novoUsuario);

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<List<Usuario>> getAllUsuarios() {
        List<Usuario> usuarios = usuarioService.getAllUsuarios();
        return ResponseEntity.ok(usuarios);
    }

    @GetMapping("/estatisticas/interesse")
    public ResponseEntity<Map<String, Long>> getEstatisticasInteresse() {
        Map<String, Long> estatisticas = usuarioService.getContagemPorInteresse();
        return ResponseEntity.ok(estatisticas);
    }

    @GetMapping("/estatisticas/pais")
    public ResponseEntity<Map<String, Long>> getEstatisticasPais() {
        Map<String, Long> estatisticas = usuarioService.getContagemPorPais();
        return ResponseEntity.ok(estatisticas);
    }

    @GetMapping("/total-ativos")
    public ResponseEntity<Map<String, Long>> getTotalUsuariosAtivos() {
        Long total = usuarioService.getTotalUsuariosAtivos();
        return ResponseEntity.ok(Map.of("totalAtivos", total));
    }


    @GetMapping("/por-email/{email}")
    public ResponseEntity<Usuario> getUsuarioPorEmail(@PathVariable String email) {
        return usuarioService.getUsuarioByEmail(email)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    @GetMapping("/estatisticas/cliques")
    public ResponseEntity<Map<String, Object>> getEstatisticasCliques() {
        Map<String, Object> estatisticas = new HashMap<>();
        estatisticas.put("totalCliques", estatisticaService.getTotalCliques());
        estatisticas.put("elementosMaisClicados", estatisticaService.getElementosMaisClicados(10));
        return ResponseEntity.ok(estatisticas);
    }

}
