package com.bomberman;

import com.bomberman.base.Jogo;
import com.bomberman.mapa.Mapa;

import java.awt.Color;
import java.awt.Graphics2D;

public class Bomberman extends Jogo {
    Mapa mapa = new Mapa();

    @Override
    public void atualizar() {
    }

    @Override
    public void desenhar(Graphics2D g) {
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, getLargura(), getAltura());
        mapa.desenhar(g);
    }
}
