package com.bomberman.mapa;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;



public class CarregadorDeFase {

    private static final ObjectMapper mapeamento = new ObjectMapper();

    public Fase carregar(int numero) {
        String caminho = "/persistencia/fase" + numero + ".json";

        try (InputStream in = getClass().getResourceAsStream(caminho)) {
            return mapeamento.readValue(in, Fase.class);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}