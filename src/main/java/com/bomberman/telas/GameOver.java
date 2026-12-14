package com.bomberman.telas;

import com.bomberman.mapa.Mapa;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;

public class GameOver {

    private BufferedImage imagem;

    public GameOver() {
        carregarImagem();
    }
    private void carregarImagem() {
        try {
            URL url = getClass().getResource("/imagens/GameOver.JPEG");
            if (url != null) {
                imagem = ImageIO.read(url);
            } else {
                System.err.println("Imagem não encontrada em /imagens/GameOver.JPEG");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    public void desenhar(Graphics2D g) {
        int largura = Mapa.LARGURA;
        int altura = Mapa.ALTURA + Hud.espacoHud;

        g.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );
        if (imagem != null) {
            g.drawImage(imagem, 0, 0, largura, altura, null);
        } else {
            g.setColor(Color.BLACK);
            g.fillRect(0, 0, largura, altura);
        }

        g.setFont(new Font("Arial Black", Font.BOLD | Font.ITALIC, 80));
        desenharTexto(g, "GAME-OVER",
                largura / 2, 200, Color.WHITE, Color.RED);
        g.setFont(new Font("Arial Black", Font.BOLD | Font.ITALIC, 15));
        desenharTexto(g, "Que pisa desgramda cara!!",
                largura / 2, 240, Color.RED, Color.WHITE);
        desenharTexto(g, "(Pressione ENTER para tentar novamente)",
                largura / 2, altura - 80, Color.RED, Color.BLACK);
    }

    private void desenharTexto(Graphics2D g, String texto, int centroX, int y, Color cor, Color corContorno) {
        FontMetrics fm = g.getFontMetrics();
        int x = centroX - fm.stringWidth(texto) / 2;

        g.setColor(corContorno);
        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                g.drawString(texto, x + i, y + j);
            }
        }

        g.setColor(cor);
        g.drawString(texto, x, y);
    }
}