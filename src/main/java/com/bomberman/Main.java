package com.bomberman;

import com.bomberman.base.Janela;
import com.bomberman.mapa.Mapa;

public class Main {
    public static void main(String[] args) {
        final int espacoHud = 64;
        Janela janela = new Janela(new Bomberman(), "BomberMan", Mapa.LARGURA, Mapa.ALTURA + espacoHud);
        janela.exibir();
        System.out.println("Jogo iniciado!!!");
    }
}