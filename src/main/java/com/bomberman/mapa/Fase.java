package com.bomberman.mapa;

import java.util.List;

public record Fase(
        String nome,
        String imagemFundo,
        String blocoFixo,
        String blocoDestrutivel,
        Posicao jogador,
        List<InimigoFase> inimigos,
        // opcionais: sprites usados da coluna divisória em diante (fundo "dividido")
        String blocoFixoDireita,
        String blocoDestrutivelDireita,
        Integer colunaDivisoria) {

    public record Posicao(int linha, int coluna) {}

    public record InimigoFase(String tipo, int linha, int coluna) {}
}