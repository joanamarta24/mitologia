package com.example.mitologia.service;

import com.example.mitologia.entity.Deus;
import com.example.mitologia.repository.DeusRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.HashMap;

@Service
public class DeusService {

    @Autowired
    private DeusRepository deusRepository;

    public List<Deus> getAllDeuses() {
        return deusRepository.findAll();
    }

    public List<Deus> getDeusesByMitologia(String mitologia) {
        return deusRepository.findByMitologia(mitologia);
    }

    public Deus getDeusById(Long id) {
        return deusRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Deus não encontrado com id: " + id));
    }

    @Transactional
    public Deus saveDeus(Deus deus) {
        return deusRepository.save(deus);
    }

    @Transactional
    public void deleteDeus(Long id) {
        deusRepository.deleteById(id);
    }

    public List<Deus> searchDeuses(String nome, String mitologia, String dominio) {
        return deusRepository.buscarAvancado(nome, mitologia, dominio);
    }

    // Métodos para estatísticas usando contarPorMitologia

    public Map<String, Long> getContagemPorMitologia() {
        List<Object[]> resultados = deusRepository.contarPorMitologia();
        return resultados.stream()
                .collect(Collectors.toMap(
                        obj -> (String) obj[0],
                        obj -> (Long) obj[1]
                ));
    }

    // Método formatado para dashboard
    public List<Map<String, Object>> getContagemPorMitologiaFormatada() {
        List<Object[]> resultados = deusRepository.contarPorMitologia();

        return resultados.stream()
                .map(obj -> {
                    Map<String, Object> item = new HashMap<>();
                    item.put("mitologia", obj[0]);
                    item.put("quantidade", obj[1]);
                    item.put("porcentagem", calcularPorcentagem((Long) obj[1]));
                    item.put("cor", getCorPorMitologia((String) obj[0]));
                    return item;
                })
                .collect(Collectors.toList());
    }

    private double calcularPorcentagem(Long quantidade) {
        Long total = deusRepository.countTotal();
        return total > 0 ? Math.round((quantidade.doubleValue() / total.doubleValue()) * 100 * 100.0) / 100.0 : 0;
    }

    private String getCorPorMitologia(String mitologia) {
        Map<String, String> cores = Map.of(
                "grega", "#8B4513",      // Marrom
                "nordica", "#2F4F4F",    // DarkSlateGray
                "egipcia", "#DAA520",    // GoldenRod
                "romana", "#B22222",     // FireBrick
                "hindu", "#FF4500",      // OrangeRed
                "celtica", "#228B22",    // ForestGreen
                "japonesa", "#DC143C"    // Crimson
        );
        return cores.getOrDefault(mitologia.toLowerCase(), "#6A5ACD");
    }

    public Map<String, Object> getEstatisticasCompletas() {
        Map<String, Object> estatisticas = new HashMap<>();

        // Contagem por mitologia
        estatisticas.put("porMitologia", getContagemPorMitologiaFormatada());

        // Total de deuses
        estatisticas.put("total", deusRepository.countTotal());

        // Deuses mais recentes
        estatisticas.put("recentes", deusRepository.findTop10ByOrderByDataCadastroDesc());

        // Contagem por país
        List<Object[]> porPais = deusRepository.contarPorPaisOrigem();
        estatisticas.put("porPais", porPais.stream()
                .collect(Collectors.toMap(
                        obj -> (String) obj[0],
                        obj -> (Long) obj[1]
                )));

        // Deuses incompletos (para moderadores)
        estatisticas.put("incompletos", deusRepository.findDeusesIncompletos().size());

        // Status das imagens
        List<Object[]> statusImagens = deusRepository.contarPorStatusImagem();
        estatisticas.put("statusImagens", statusImagens.stream()
                .collect(Collectors.toMap(
                        obj -> (String) obj[0],
                        obj -> (Long) obj[1]
                )));

        return estatisticas;
    }

    // Método para obter dados para gráfico
    public Map<String, Object> getDadosGraficoMitologia() {
        List<Object[]> resultados = deusRepository.contarPorMitologia();

        Map<String, Object> dadosGrafico = new HashMap<>();
        List<String> labels = new java.util.ArrayList<>();
        List<Long> data = new java.util.ArrayList<>();
        List<String> backgroundColors = new java.util.ArrayList<>();

        resultados.forEach(obj -> {
            String mitologia = (String) obj[0];
            Long quantidade = (Long) obj[1];

            labels.add(traduzirMitologia(mitologia));
            data.add(quantidade);
            backgroundColors.add(getCorPorMitologia(mitologia));
        });

        dadosGrafico.put("labels", labels);
        dadosGrafico.put("data", data);
        dadosGrafico.put("backgroundColors", backgroundColors);
        dadosGrafico.put("total", data.stream().mapToLong(Long::longValue).sum());

        return dadosGrafico;
    }

    private String traduzirMitologia(String mitologia) {
        Map<String, String> traducao = Map.of(
                "grega", "Grega",
                "nordica", "Nórdica",
                "egipcia", "Egípcia",
                "romana", "Romana",
                "hindu", "Hindu",
                "celtica", "Céltica",
                "japonesa", "Japonesa"
        );
        return traducao.getOrDefault(mitologia.toLowerCase(), mitologia);
    }

    public Long getTotalDeuses() {
        return deusRepository.countTotal();
    }

    // Método para comparação entre mitologias
    public Map<String, Object> getComparacaoMitologias() {
        List<Object[]> resultados = deusRepository.contarPorMitologia();
        Long total = getTotalDeuses();

        List<Map<String, Object>> comparacao = resultados.stream()
                .map(obj -> {
                    Map<String, Object> item = new HashMap<>();
                    String mitologia = (String) obj[0];
                    Long quantidade = (Long) obj[1];
                    double porcentagem = total > 0 ?
                            Math.round((quantidade.doubleValue() / total.doubleValue()) * 100 * 10.0) / 10.0 : 0;

                    item.put("mitologia", mitologia);
                    item.put("nome", traduzirMitologia(mitologia));
                    item.put("quantidade", quantidade);
                    item.put("porcentagem", porcentagem);
                    item.put("icone", getIconePorMitologia(mitologia));

                    return item;
                })
                .sorted((a, b) -> Long.compare((Long) b.get("quantidade"), (Long) a.get("quantidade")))
                .collect(Collectors.toList());

        Map<String, Object> resultado = new HashMap<>();
        resultado.put("comparacao", comparacao);
        resultado.put("total", total);
        resultado.put("mitologiasDiferentes", resultados.size());

        return resultado;
    }

    private String getIconePorMitologia(String mitologia) {
        Map<String, String> icones = Map.of(
                "grega", "⚡",
                "nordica", "⚔️",
                "egipcia", "☀️",
                "romana", "🏛️",
                "hindu", "🕉️",
                "celtica", "🌿",
                "japonesa", "⛩️"
        );
        return icones.getOrDefault(mitologia.toLowerCase(), "🏺");
    }

}