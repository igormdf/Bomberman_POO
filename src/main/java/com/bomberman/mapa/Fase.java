package com.bomberman.mapa;
import java.util.List;


public record Fase(
        String nome,
        String imagemFundo,
        String blocoFixo,
        String blocoDestrutivel,
        Posicao jogador,
        List<InimigoFase> inimigos,
        // opcional: true = o espaço 3x3 do meio fica vazio (sem pilares nem caixas), vai ser util na terceira fase para o boss central
        Boolean centroLivre) {

    public record Posicao(int linha, int coluna) {}

    public record InimigoFase(String tipo, int linha, int coluna) {}
}