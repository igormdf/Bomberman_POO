package com.bomberman.telas;

import com.bomberman.mapa.Mapa;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;

public class MenuInicial {

    private final int alturaMenu = Hud.espacoHud + Mapa.ALTURA;
    private final int larguraMenu = Mapa.LARGURA;
    private BufferedImage imagem;
    public MenuInicial() {
        carregarImagem();
    }
    private void carregarImagem() {
        try {
            imagem = ImageIO.read(getClass().getResource("/imagens/MenuInicial.png"));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    public void desenharInicial(Graphics2D g) {
        g.drawImage(imagem,0,0, larguraMenu,alturaMenu, null);
        //Titulo do menu inicial
        g.setStroke(new BasicStroke(5));
        g.setColor(new Color(0x34EE85));
        g.fillRect(larguraMenu / 2 - 210, 50, 435, 80);
        g.setColor(Color.BLACK);

        g.drawRect(larguraMenu / 2 - 210, 50, 435, 80);
        g.setFont(new Font("Titulo", Font.ITALIC, 30));
        g.drawString("BOMBERMAN of FidiHUGO", larguraMenu / 2 - 180, 103);
        g.drawString("BOMBERMAN of FidiHUGO", larguraMenu / 2 - 180, 97);
        g.drawString("BOMBERMAN of FidiHUGO", larguraMenu / 2 - 183, 100);
        g.drawString("BOMBERMAN of FidiHUGO", larguraMenu / 2 - 177, 100);
        g.setColor(Color.GREEN);
        g.drawString("BOMBERMAN of FidiHUGO", larguraMenu / 2 - 180, 100);

        //Menu de inicio
        int tamanhoOpcoes = 320;


        g.setColor(new Color(35, 187, 187, 215));
        g.fillRect((larguraMenu / 2) - (tamanhoOpcoes / 2),
                (alturaMenu / 2) - (tamanhoOpcoes / 2),
                    tamanhoOpcoes, tamanhoOpcoes);
        g.setColor(new Color(0x0A50AB));
        g.drawRect((larguraMenu / 2) - (tamanhoOpcoes / 2),
                (alturaMenu / 2) - (tamanhoOpcoes / 2),
                    tamanhoOpcoes, tamanhoOpcoes);
        g.setColor(Color.YELLOW);
        g.setFont(new Font("Arial", Font.BOLD, 20));
        g.drawString("COMEÇAR", larguraMenu / 2 - 50, alturaMenu / 2);
        g.setFont(new Font("Arial", Font.BOLD, 10));
        g.drawString("(pressione ENTER)", larguraMenu / 2 - 45, alturaMenu / 2 + 13);
    }
}