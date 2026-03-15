package com.example.mitologia.controller;

import com.example.mitologia.service.EstatisticaService;
import com.example.mitologia.service.UsuarioService;
import com.example.mitologia.service.DeusService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
@CrossOrigin(origins = "*")
public class DashboardController {

    @Autowired
    private DeusService deusService;  // REMOVA O IMPORT DUPLICADO ACIMA

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private EstatisticaService estatisticaService;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getDashboardData() {
        Map<String, Object> dashboard = new HashMap<>();

        // Dados de deuses
        dashboard.put("totalDeuses", deusService.getTotalDeuses());
        dashboard.put("deusesPorMitologia", deusService.getContagemPorMitologia());

        // Dados de usuários
        dashboard.put("totalUsuariosAtivos", usuarioService.getTotalUsuariosAtivos());
        dashboard.put("usuariosPorInteresse", usuarioService.getContagemPorInteresse());
        dashboard.put("usuariosPorPais", usuarioService.getContagemPorPais());

        // Dados de analytics
        dashboard.put("totalAcessos", estatisticaService.getTotalAcessos());
        dashboard.put("paginasPopulares", estatisticaService.getPaginasMaisAcessadas(5));
        dashboard.put("termosPopulares", estatisticaService.getTermosMaisPesquisados(5));

        return ResponseEntity.ok(dashboard);
    }
}