package com.example.mitologia.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "deuses")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Deus {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Nome é obrigatorio")
    @Column(nullable = false)
    private String nome;

    @NotBlank(message = "Mitologia é obrigatoria")
    @Column(nullable = false)
    private String mitologia; // grega, nordica, egipcia, romana

    private String titulo;

    @Column(columnDefinition = "TEXT")
    private String dominio;

    @Column(columnDefinition = "TEXT")
    private String simbolos;

    private String imagemUrl;

    @Column(columnDefinition = "TEXT")
    private String historia;

    private String paisOrigem;
    private String familia;
    private String consorte;

    @Column(name = "data_cadastro")
    private LocalDateTime dataCadastro = LocalDateTime.now();

    public String getMitologiaTraduzida(){
        return switch (mitologia.toLowerCase()){
            case "grega" -> "Mitologia Grega";
            case "nordica" -> "Mitologia Nórdica";
            case "egipcia" -> "Mitologia Egípcia";
            case "romana" -> "Mitologia Romana";
            case "africana" -> "Mitologia Africana";
            default -> mitologia;
        };
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getMitologia() {
        return mitologia;
    }

    public void setMitologia(String mitologia) {
        this.mitologia = mitologia;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDominio() {
        return dominio;
    }

    public void setDominio(String dominio) {
        this.dominio = dominio;
    }

    public String getSimbolos() {
        return simbolos;
    }

    public void setSimbolos(String simbolos) {
        this.simbolos = simbolos;
    }

    public String getImagemUrl() {
        return imagemUrl;
    }

    public void setImagemUrl(String imagemUrl) {
        this.imagemUrl = imagemUrl;
    }

    public String getHistoria() {
        return historia;
    }

    public void setHistoria(String historia) {
        this.historia = historia;
    }

    public String getPaisOrigem() {
        return paisOrigem;
    }

    public void setPaisOrigem(String paisOrigem) {
        this.paisOrigem = paisOrigem;
    }

    public String getFamilia() {
        return familia;
    }

    public void setFamilia(String familia) {
        this.familia = familia;
    }

    public String getConsorte() {
        return consorte;
    }

    public void setConsorte(String consorte) {
        this.consorte = consorte;
    }

    public LocalDateTime getDataCadastro() {
        return dataCadastro;
    }

    public void setDataCadastro(LocalDateTime dataCadastro) {
        this.dataCadastro = dataCadastro;
    }
}


