package com.example.mitologia.controller;

import com.example.mitologia.service.EstatisticaService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/estatisticas")
@CrossOrigin(origins = "*")
public class EstatisticaController {

    @Autowired
    private EstatisticaService estatisticaService;

    // Endpoint para rastrear eventos (usado pelo JavaScript)
    @PostMapping("/track")
    public ResponseEntity<Map<String, String>> trackEvent(
            @RequestParam String tipo,
            @RequestParam String elemento,
            @RequestParam(required = false) String dados,
            HttpServletRequest request) {

        try {
            // Valida o evento
            if (!estatisticaService.validarEvento(tipo, elemento)) {
                return ResponseEntity.badRequest()
                        .body(Map.of("status", "erro", "mensagem", "Tipo ou elemento inválido"));
            }

            // Normaliza o tipo
            String tipoNormalizado = tipo.toLowerCase().trim();

            switch (tipoNormalizado) {
                case "pageview":
                case "acesso_pagina":
                    estatisticaService.registrarAcessoPagina(elemento, request);
                    break;

                case "click":
                case "clique":
                    estatisticaService.registrarClique(elemento, dados != null ? dados : "{}", request);
                    break;

                case "search":
                case "pesquisa":
                    try {
                        int resultados = dados != null ? Integer.parseInt(dados) : 0;
                        estatisticaService.registrarPesquisa(elemento, resultados, request);
                    } catch (NumberFormatException e) {
                        estatisticaService.registrarPesquisa(elemento, 0, request);
                    }
                    break;

                case "download":
                    estatisticaService.registrarDownload(elemento, request);
                    break;

                case "error":
                case "erro":
                    estatisticaService.registrarErro(elemento, dados != null ? dados : "", request);
                    break;

                default:
                    // Usa o método genérico para outros tipos
                    estatisticaService.registrarEventoGenerico(tipo, elemento, dados != null ? dados : "{}", request);
                    break;
            }

            return ResponseEntity.ok(Map.of("status", "sucesso", "mensagem", "Evento registrado"));

        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("status", "erro", "mensagem", "Falha ao registrar evento: " + e.getMessage()));
        }
    }

    // Endpoint alternativo com @RequestBody (para JSON)
    @PostMapping("/track/json")
    public ResponseEntity<Map<String, String>> trackEventJson(
            @RequestBody Map<String, Object> evento,
            HttpServletRequest request) {

        try {
            String tipo = (String) evento.getOrDefault("tipo", "desconhecido");
            String elemento = (String) evento.getOrDefault("elemento", "");
            String dados = evento.containsKey("dados") ? evento.get("dados").toString() : null;

            return trackEvent(tipo, elemento, dados, request);

        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("status", "erro", "mensagem", "Formato inválido: " + e.getMessage()));
        }
    }

    // Dashboard de estatísticas
    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> getDashboard(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime inicio,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime fim) {

        try {
            if (inicio == null) {
                inicio = LocalDateTime.now().minusDays(7);
            }
            if (fim == null) {
                fim = LocalDateTime.now();
            }

            Map<String, Object> dashboard = new HashMap<>();
            dashboard.put("periodo", Map.of("inicio", inicio, "fim", fim));
            dashboard.put("totalAcessos", estatisticaService.getTotalAcessos());
            dashboard.put("paginasMaisAcessadas", estatisticaService.getPaginasMaisAcessadas(10));
            dashboard.put("termosMaisPesquisados", estatisticaService.getTermosMaisPesquisados(10));

            return ResponseEntity.ok(dashboard);

        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("status", "erro", "mensagem", e.getMessage()));
        }
    }

    // Estatísticas em tempo real
    @GetMapping("/tempo-real")
    public ResponseEntity<Map<String, Object>> getEstatisticasTempoReal() {
        try {
            Map<String, Object> tempoReal = new HashMap<>();
            tempoReal.put("totalAcessosHoje", estatisticaService.getTotalAcessosHoje());
            tempoReal.put("usuariosOnline", estatisticaService.getUsuariosOnline());
            tempoReal.put("status", "sucesso");

            return ResponseEntity.ok(tempoReal);
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("status", "erro", "mensagem", e.getMessage()));
        }
    }

    // Conteúdo mais popular
    @GetMapping("/conteudo-popular")
    public ResponseEntity<List<Object[]>> getConteudoPopular() {
        try {
            return ResponseEntity.ok(estatisticaService.getConteudosMaisPopulares());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    // Dados de engajamento
    @GetMapping("/engajamento")
    public ResponseEntity<Map<String, Long>> getMetricasEngajamento() {
        try {
            return ResponseEntity.ok(estatisticaService.getMetricasEngajamento());
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("erro", 0L));
        }
    }

    // Dados de tráfego
    @GetMapping("/trafego")
    public ResponseEntity<Map<String, Object>> getDadosTrafego() {
        try {
            return ResponseEntity.ok(estatisticaService.getDadosTrafego());
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("status", "erro", "mensagem", e.getMessage()));
        }
    }
}