package com.bomberman;

import com.bomberman.base.Jogo;
import java.awt.Color;
import java.awt.Graphics2D;

public class Bomberman extends Jogo {

    @Override
    public void atualizar() {
    }

    @Override
    public void desenhar(Graphics2D g) {
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, getLargura(), getAltura());
    }
}
