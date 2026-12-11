package com.bomberman.telas;

import com.bomberman.mapa.Mapa;

import java.awt.*;

public class GameOver {

    public GameOver() {

    }
    public void desenhar(Graphics2D g) {
        int largura = Mapa.LARGURA;
        int altura = Mapa.ALTURA + Hud.espacoHud;

        g.setPaint(new GradientPaint(0, altura / 2 - 160, new Color(0x000000), 0, altura,
                new Color(0x6B0404)));
        g.fillRect(0, 0, largura, altura);
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 50));
        g.drawString("VOCÊ MORREU!!",largura / 2 - 185, largura / 2  - 30);
    }
}