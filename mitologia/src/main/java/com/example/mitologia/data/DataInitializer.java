package com.example.mitologia.data;

import com.example.mitologia.entity.Deus;

import com.example.mitologia.repository.DeusRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
public class DataInitializer {

    @Bean
    @Profile("dev")
    public CommandLineRunner initDatabase(DeusRepository deusRepository) {
        return args -> {
            // Dados de exemplo para mitologia grega
            if (deusRepository.count() == 0) {
                Deus zeus = new Deus();
                zeus.setNome("Zeus");
                zeus.setMitologia("grega");
                zeus.setTitulo("Rei dos Deuses");
                zeus.setDominio("Céu, Trovões, Relâmpagos, Lei, Ordem, Justiça");
                zeus.setSimbolos("Raio, Águia, Touro, Carvalho");
                zeus.setImagemUrl("/images/zeus.jpg");
                zeus.setHistoria("Zeus é o deus do céu e do trovão na mitologia grega.");

                Deus poseidon = new Deus();
                poseidon.setNome("Poseidon");
                poseidon.setMitologia("grega");
                poseidon.setTitulo("Deus dos Mares");
                poseidon.setDominio("Mares, Oceanos, Terremotos, Cavalos");
                poseidon.setSimbolos("Tridente, Cavalo, Golfinho, Touro");
                poseidon.setImagemUrl("/images/poseidon.jpg");

                Deus odin = new Deus();
                odin.setNome("Odin");
                odin.setMitologia("nordica");
                odin.setTitulo("Pai de Todos");
                odin.setDominio("Sabedoria, Guerra, Magia, Poesia");
                odin.setSimbolos("Lança Gungnir, Corvos Huginn e Muninn, Cavalo Sleipnir");
                odin.setImagemUrl("/images/odin.jpg");

                deusRepository.save(zeus);
                deusRepository.save(poseidon);
                deusRepository.save(odin);

                System.out.println("Dados iniciais inseridos no banco!");
            }
        };
    }
}