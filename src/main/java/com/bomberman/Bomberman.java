package com.bomberman;

import java.awt.Graphics2D;

import com.bomberman.base.Jogo;
import com.bomberman.entidades.Jogador;
import com.bomberman.mapa.Mapa;

public class Bomberman extends Jogo {
    Mapa mapa = new Mapa();
    Jogador jogador = new Jogador(60, 60, 5, 5, 50, 30);

    @Override
    public void atualizar() {


    }

    @Override
    public void desenhar(Graphics2D g) {
    
        g.drawImage(mapa.getBackground(), 0, 0, 800, 600, null);
        jogador.desenhar(g);
    }

}