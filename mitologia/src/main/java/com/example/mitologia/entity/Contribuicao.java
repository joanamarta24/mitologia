package com.example.mitologia.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "contribuicoes")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Contribuicao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @Column(nullable = false)
    private String tipo; // correcao, nova_info, pergunta, sugestao

    @Column(columnDefinition = "TEXT", nullable = false)
    private String conteudo;

    private String itemRelacionado; // Zeus, Odin, etc.

    private String status = "pendente"; // pendente, revisado, aceito, rejeitado

    @Column(name = "data_envio")
    private LocalDateTime dataEnvio = LocalDateTime.now();

    private String respostaAdmin;
    private LocalDateTime dataResposta;
}