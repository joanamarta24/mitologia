package com.example.mitologia.controller;

import com.example.mitologia.entity.Deus;
import com.example.mitologia.service.EstatisticaService;
import com.example.mitologia.service.DeusService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/deuses")
@CrossOrigin(origins = "*")
public class DeusController {

    @Autowired
    private DeusService deusService;

    @Autowired
    private EstatisticaService estatisticaService;

    @GetMapping
    public ResponseEntity<List<Deus>> getAllDeuses(
            @RequestParam(required = false) String mitologia,
            HttpServletRequest request) {

        estatisticaService.registrarAcessoPagina("lista_deuses", request);

        List<Deus> deuses;
        if (mitologia != null && !mitologia.isEmpty()) {
            deuses = deusService.getDeusesByMitologia(mitologia);
        } else {
            deuses = deusService.getAllDeuses();
        }

        return ResponseEntity.ok(deuses);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Deus> getDeusById(@PathVariable Long id, HttpServletRequest request) {
        estatisticaService.registrarAcessoPagina("deus_" + id, request);

        Deus deus = deusService.getDeusById(id);
        return ResponseEntity.ok(deus);
    }

    @PostMapping
    public ResponseEntity<Deus> createDeus(@Valid @RequestBody Deus deus) {
        Deus novoDeus = deusService.saveDeus(deus);
        return ResponseEntity.status(HttpStatus.CREATED).body(novoDeus);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Deus> updateDeus(@PathVariable Long id, @Valid @RequestBody Deus deusDetails) {
        Deus deus = deusService.getDeusById(id);

        deus.setNome(deusDetails.getNome());
        deus.setMitologia(deusDetails.getMitologia());
        deus.setTitulo(deusDetails.getTitulo());
        deus.setDominio(deusDetails.getDominio());
        deus.setSimbolos(deusDetails.getSimbolos());
        deus.setImagemUrl(deusDetails.getImagemUrl());

        Deus updatedDeus = deusService.saveDeus(deus);
        return ResponseEntity.ok(updatedDeus);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDeus(@PathVariable Long id) {
        deusService.deleteDeus(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/buscar")
    public ResponseEntity<List<Deus>> buscarDeuses(
            @RequestParam(required = false) String nome,
            @RequestParam(required = false) String mitologia,
            @RequestParam(required = false) String dominio,
            HttpServletRequest request) {

        estatisticaService.registrarPesquisa(nome != null ? nome : "busca_avancada", 0, request);

        List<Deus> deuses = deusService.searchDeuses(nome, mitologia, dominio);
        return ResponseEntity.ok(deuses);
    }

    @GetMapping("/estatisticas/mitologia")
    public ResponseEntity<Map<String, Long>> getEstatisticasMitologia() {
        Map<String, Long> estatisticas = deusService.getContagemPorMitologia();
        return ResponseEntity.ok(estatisticas);
    }

    @GetMapping("/total")
    public ResponseEntity<Map<String, Long>> getTotalDeuses() {
        Long total = deusService.getTotalDeuses();
        return ResponseEntity.ok(Map.of("total", total));
    }
}