package com.bomberman.telas;

import java.awt.*;

public class Vitoria {

    public Vitoria() {

    }
    public void desenharTelaVitoria(Graphics2D g) {
        int largura = 600;
        int altura = 664;
        int centroX = largura / 2;

        g.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        g.setColor(Color.BLACK);
        g.fillRect(0, 0, largura, altura);

        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(8));
        g.drawRect(13,13 , largura - 25, altura - 25);

        g.setFont(new Font("Arial Black", Font.BOLD | Font.ITALIC, 60));
        desenharTexto(g, "VITÓRIA", centroX, altura / 2 - 200, Color.WHITE, Color.RED);
        g.setStroke(new BasicStroke(4));
        g.drawRect(centroX - 200, altura / 2 - 270,400, 80);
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
