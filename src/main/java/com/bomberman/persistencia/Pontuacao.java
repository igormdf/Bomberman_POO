package com.bomberman.persistencia;

import java.time.LocalDate;


public record Pontuacao(String nome, int pontos, int fase, LocalDate data) {

    public static final String NOME_PADRAO = "Jogador";

    public Pontuacao {
        if (nome == null || nome.isBlank()) {
            nome = NOME_PADRAO;
        } else {
            nome = nome.trim();
        }
    }
}
