package com.bomberman.telas;

import com.bomberman.mapa.Mapa;

import java.awt.*;

public class Pausa {

    public Pausa() {
    }
    public void desenharPausa(Graphics2D g) {
        final int alturaMenu = Hud.espacoHud + Mapa.ALTURA;
        final int larguraMenu = Mapa.LARGURA;

        int tamanhoPausa = 320;

        g.setColor(Color.BLACK);
        g.fillRect((larguraMenu / 2) - (tamanhoPausa / 2),
                (alturaMenu / 2) - (tamanhoPausa / 2),
                tamanhoPausa, tamanhoPausa);

        g.setColor(Color.WHITE);
        g.drawRect((larguraMenu / 2) - (tamanhoPausa / 2),
                (alturaMenu / 2) - (tamanhoPausa / 2),
                tamanhoPausa, tamanhoPausa);

        g.setFont(new Font("Arial", Font.BOLD, 30));
        g.drawString("Pausa", larguraMenu / 2 - 55, alturaMenu / 2);
    }
}
