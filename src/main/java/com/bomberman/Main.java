package com.bomberman;

import com.bomberman.base.Janela;
import com.bomberman.mapa.CarregadorDeFase;
import com.bomberman.mapa.Fase;
import com.bomberman.mapa.Mapa;
import com.bomberman.telas.Hud;

public class Main {
    public static void main(String[] args) {
        Janela janela = new Janela(new Bomberman(), "BomberMan", Mapa.LARGURA, Mapa.ALTURA + Hud.espacoHud);
        janela.exibir();
        System.out.println("Jogo iniciado!!!");

    }

}