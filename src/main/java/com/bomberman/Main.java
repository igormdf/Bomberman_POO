package com.bomberman;

import com.bomberman.base.Janela;
import com.bomberman.mapa.Mapa;

public class Main {
    public static void main(String[] args) {
        Janela janela = new Janela(new Bomberman(), "BomberMan", Mapa.LARGURA, Mapa.ALTURA);
        janela.exibir();
        System.out.println("Jogo iniciado!!!");
    }
}

