package com.example.mitologia.service;

import com.example.mitologia.entity.Estatistica;
import com.example.mitologia.repository.EstatisticaRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

@Service
public class EstatisticaService {

    @Autowired
    private EstatisticaRepository estatisticaRepository;

    @Transactional
    public void registrarAcessoPagina(String pagina, HttpServletRequest request) {
        Estatistica estatistica = new Estatistica();
        estatistica.setTipo("acesso_pagina");
        estatistica.setElemento(pagina);
        estatistica.setIpUsuario(getClientIP(request));
        estatistica.setUserAgent(request.getHeader("User-Agent"));
        estatistica.setDataRegistro(LocalDateTime.now());

        estatisticaRepository.save(estatistica);
    }

    @Transactional
    public void registrarPesquisa(String termo, int resultados, HttpServletRequest request) {
        Estatistica estatistica = new Estatistica();
        estatistica.setTipo("pesquisa");
        estatistica.setElemento(termo);
        estatistica.setDados("{\"resultados\": " + resultados + "}");
        estatistica.setIpUsuario(getClientIP(request));
        estatistica.setUserAgent(request.getHeader("User-Agent"));
        estatistica.setDataRegistro(LocalDateTime.now());

        estatisticaRepository.save(estatistica);
    }

    @Transactional
    public void registrarClique(String elemento, String dadosExtras, HttpServletRequest request) {
        Estatistica estatistica = new Estatistica();
        estatistica.setTipo("clique");
        estatistica.setElemento(elemento);
        estatistica.setDados(dadosExtras != null ? dadosExtras : "{}");
        estatistica.setIpUsuario(getClientIP(request));
        estatistica.setUserAgent(request.getHeader("User-Agent"));
        estatistica.setDataRegistro(LocalDateTime.now());

        estatisticaRepository.save(estatistica);
    }

    private String getClientIP(HttpServletRequest request) {
        String xfHeader = request.getHeader("X-Forwarded-For");
        if (xfHeader == null) {
            return request.getRemoteAddr();
        }
        return xfHeader.split(",")[0];
    }

    public Long getTotalAcessos() {
        return estatisticaRepository.countByTipo("acesso_pagina");
    }

    public List<Object[]> getPaginasMaisAcessadas(int limit) {
        return estatisticaRepository.findPaginasMaisAcessadas(limit);
    }

    public List<Object[]> getTermosMaisPesquisados(int limit) {
        return estatisticaRepository.findTermosMaisPesquisados(limit);
    }

    public Long getTotalCliques() {
        return estatisticaRepository.countByTipo("clique");
    }

    public List<Object[]> getElementosMaisClicados(int limit) {
        return estatisticaRepository.findElementosMaisClicados(limit);
    }

    // ============ NOVOS MÉTODOS ADICIONADOS ============

    @Transactional
    public void registrarEvento(String tipo, String elemento, String dados, HttpServletRequest request) {
        Estatistica estatistica = new Estatistica();
        estatistica.setTipo(tipo);
        estatistica.setElemento(elemento);
        estatistica.setDados(dados != null ? dados : "{}");
        estatistica.setIpUsuario(getClientIP(request));
        estatistica.setUserAgent(request.getHeader("User-Agent"));
        estatistica.setDataRegistro(LocalDateTime.now());

        estatisticaRepository.save(estatistica);
    }

    @Transactional
    public void registrarDownload(String arquivo, HttpServletRequest request) {
        registrarEvento("download", arquivo, null, request);
    }

    @Transactional
    public void registrarErro(String tipoErro, String mensagem, HttpServletRequest request) {
        String dados = "{\"tipo\": \"" + tipoErro + "\", \"mensagem\": \"" + mensagem + "\"}";
        registrarEvento("erro", tipoErro, dados, request);
    }

    @Transactional
    public void registrarEventoGenerico(String tipo, String elemento, String dados, HttpServletRequest request) {
        registrarEvento(tipo, elemento, dados, request);
    }

    public Long getTotalAcessosHoje() {
        LocalDateTime inicioDoDia = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
        LocalDateTime fimDoDia = LocalDateTime.now().withHour(23).withMinute(59).withSecond(59);

        // Implementação manual (não depende do repository)
        List<Estatistica> todas = estatisticaRepository.findAll();
        return todas.stream()
                .filter(e -> "acesso_pagina".equals(e.getTipo()))
                .filter(e -> e.getDataRegistro() != null)
                .filter(e -> !e.getDataRegistro().isBefore(inicioDoDia) && !e.getDataRegistro().isAfter(fimDoDia))
                .count();
    }

    public Integer getUsuariosOnline() {
        LocalDateTime ultimos15Minutos = LocalDateTime.now().minusMinutes(15);

        List<Estatistica> todas = estatisticaRepository.findAll();
        return (int) todas.stream()
                .filter(e -> "acesso_pagina".equals(e.getTipo()))
                .filter(e -> e.getDataRegistro() != null && !e.getDataRegistro().isBefore(ultimos15Minutos))
                .map(Estatistica::getIpUsuario)
                .filter(ip -> ip != null && !ip.isEmpty())
                .distinct()
                .count();
    }

    // Método auxiliar para verificar se um evento é válido
    public boolean validarEvento(String tipo, String elemento) {
        if (tipo == null || tipo.trim().isEmpty()) {
            return false;
        }
        if (elemento == null || elemento.trim().isEmpty()) {
            return false;
        }
        return true;
    }

    // Método para obter estatísticas por período
    public Long getTotalEventosPorPeriodo(String tipo, LocalDateTime inicio, LocalDateTime fim) {
        List<Estatistica> todas = estatisticaRepository.findAll();
        return todas.stream()
                .filter(e -> tipo.equals(e.getTipo()))
                .filter(e -> e.getDataRegistro() != null)
                .filter(e -> !e.getDataRegistro().isBefore(inicio) && !e.getDataRegistro().isAfter(fim))
                .count();
    }

    // Método para obter eventos recentes
    public List<Estatistica> getEventosRecentes(int limite) {
        List<Estatistica> todas = estatisticaRepository.findAll();
        return todas.stream()
                .sorted((e1, e2) -> e2.getDataRegistro().compareTo(e1.getDataRegistro()))
                .limit(limite)
                .collect(java.util.stream.Collectors.toList());
    }

    // Método para conteúdo mais popular
    public List<Object[]> getConteudosMaisPopulares() {
        List<Estatistica> todas = estatisticaRepository.findAll();
        Map<String, Long> contagem = new HashMap<>();

        for (Estatistica e : todas) {
            if (e.getElemento() != null && !e.getElemento().isEmpty()) {
                String elemento = e.getElemento().toLowerCase();
                String categoria = "Outros";

                if (elemento.contains("zeus") || elemento.contains("poseidon") || elemento.contains("hades")) {
                    categoria = "Deuses Gregos";
                } else if (elemento.contains("odin") || elemento.contains("thor") || elemento.contains("loki")) {
                    categoria = "Deuses Nórdicos";
                } else if (elemento.contains("ra") || elemento.contains("isis") || elemento.contains("osiris")) {
                    categoria = "Deuses Egípcios";
                } else if (elemento.contains("home") || elemento.contains("index")) {
                    categoria = "Página Inicial";
                }

                contagem.put(categoria, contagem.getOrDefault(categoria, 0L) + 1);
            }
        }

        return contagem.entrySet().stream()
                .map(entry -> new Object[]{entry.getKey(), entry.getValue()})
                .sorted((a, b) -> Long.compare((Long) b[1], (Long) a[1]))
                .limit(10)
                .collect(java.util.stream.Collectors.toList());
    }

    // Método para métricas de engajamento
    public Map<String, Long> getMetricasEngajamento() {
        Map<String, Long> metricas = new HashMap<>();

        List<Estatistica> todas = estatisticaRepository.findAll();

        long totalAcessos = 0;
        long totalCliques = 0;
        long totalPesquisas = 0;
        long totalDownloads = 0;

        for (Estatistica e : todas) {
            String tipo = e.getTipo();
            if ("acesso_pagina".equals(tipo)) {
                totalAcessos++;
            } else if ("clique".equals(tipo)) {
                totalCliques++;
            } else if ("pesquisa".equals(tipo)) {
                totalPesquisas++;
            } else if ("download".equals(tipo)) {
                totalDownloads++;
            }
        }

        metricas.put("totalAcessos", totalAcessos);
        metricas.put("totalCliques", totalCliques);
        metricas.put("totalPesquisas", totalPesquisas);
        metricas.put("totalDownloads", totalDownloads);

        // Taxa de engajamento (cliques por acesso)
        if (totalAcessos > 0) {
            long taxaEngajamento = (totalCliques * 100) / totalAcessos;
            metricas.put("taxaEngajamento", taxaEngajamento);
        } else {
            metricas.put("taxaEngajamento", 0L);
        }

        return metricas;
    }

    // Método para dados de tráfego
    public Map<String, Object> getDadosTrafego() {
        Map<String, Object> dados = new HashMap<>();

        List<Estatistica> todas = estatisticaRepository.findAll();

        // Navegadores mais usados
        Map<String, Long> navegadores = new HashMap<>();
        Map<String, Long> horarios = new HashMap<>();
        long usuariosUnicos = 0;

        // Lista para armazenar IPs únicos
        java.util.Set<String> ipsUnicos = new java.util.HashSet<>();

        for (Estatistica e : todas) {
            // Contagem de navegadores
            if (e.getUserAgent() != null) {
                String userAgent = e.getUserAgent().toLowerCase();
                String navegador = "Outro";

                if (userAgent.contains("chrome")) {
                    navegador = "Chrome";
                } else if (userAgent.contains("firefox")) {
                    navegador = "Firefox";
                } else if (userAgent.contains("safari")) {
                    navegador = "Safari";
                } else if (userAgent.contains("edge")) {
                    navegador = "Edge";
                }

                navegadores.put(navegador, navegadores.getOrDefault(navegador, 0L) + 1);
            }

            // Horários de pico
            if (e.getDataRegistro() != null) {
                int hora = e.getDataRegistro().getHour();
                String periodo;

                if (hora >= 6 && hora < 12) {
                    periodo = "Manhã (6-12h)";
                } else if (hora >= 12 && hora < 18) {
                    periodo = "Tarde (12-18h)";
                } else if (hora >= 18 && hora < 24) {
                    periodo = "Noite (18-24h)";
                } else {
                    periodo = "Madrugada (0-6h)";
                }

                horarios.put(periodo, horarios.getOrDefault(periodo, 0L) + 1);
            }

            // IPs únicos
            if (e.getIpUsuario() != null && !e.getIpUsuario().isEmpty()) {
                ipsUnicos.add(e.getIpUsuario());
            }
        }

        usuariosUnicos = ipsUnicos.size();

        dados.put("navegadores", navegadores);
        dados.put("horarios", horarios);
        dados.put("usuariosUnicos", usuariosUnicos);
        dados.put("totalEventos", (long) todas.size());

        return dados;
    }
}