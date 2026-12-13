package com.bomberman.telas;

import com.bomberman.mapa.Mapa;

import java.awt.*;

public class GameOver {

    public GameOver() {

    }
    public void desenhar(Graphics2D g) {
        int largura = Mapa.LARGURA;
        int altura = Mapa.ALTURA + Hud.espacoHud;

        g.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        g.setPaint(new GradientPaint(0, altura / 2 - 160, new Color(0x000000), 0, altura,
                new Color(0x6B0404)));
        g.fillRect(0, 0, largura, altura);
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 50));
        desenharTexto(
                g, "VOCÊ MORREU!!",
                largura / 2, altura / 2, Color.WHITE, Color.RED);
        g.setFont(new Font("Arial", Font.BOLD, 15));
        desenharTexto(
                g, "(Pressione ENTER para tentar novamente)",
                largura / 2, altura / 2 + 80, Color.GREEN, Color.BLACK);
    }

    private void desenharTexto(
            Graphics2D g, String texto,
            int centroX, int y, Color cor, Color corContorno) {

        FontMetrics fm = g.getFontMetrics();
        int x = centroX - fm.stringWidth(texto) / 2;

        g.setColor(corContorno);

        for (int i = -2; i <= 2; i++) {
            for (int j = -2; j <= 2; j++) {
                g.drawString(texto, x + i, y + j);
            }
        }

        g.setColor(cor);
        g.drawString(texto, x, y);
    }
}