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
    }
}