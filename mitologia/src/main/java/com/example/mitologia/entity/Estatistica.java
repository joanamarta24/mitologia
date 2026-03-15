package com.example.mitologia.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "estatisticas")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Estatistica {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String tipo; // acesso_pagina, pesquisa, clique_botao, tempo_sessao
    private String elemento; // nome da página ou elemento
    private String dados; // dados adicionais em JSON

    @Column(name = "data_registro")
    private LocalDateTime dataRegistro = LocalDateTime.now();

    private String ipUsuario;
    private String userAgent;
}