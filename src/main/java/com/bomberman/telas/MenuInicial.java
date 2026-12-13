package com.bomberman.telas;

import com.bomberman.mapa.Mapa;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;

public class MenuInicial {

    private int opcaoSelecionada = 1;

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

    final int alturaMenu = Hud.espacoHud + Mapa.ALTURA;
    final int larguraMenu = Mapa.LARGURA;
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.drawImage(imagem,0,0, larguraMenu,alturaMenu, null);
        //Titulo do menu inicial
        g.setStroke(new BasicStroke(5));
        g.setColor(new Color(0x19BFC7));
        g.fillRect(larguraMenu / 2 - 210, 50, 435, 80);
        g.setColor(Color.BLACK);

        g.drawRect(larguraMenu / 2 - 210, 50, 435, 80);
        g.setFont(new Font("Titulo", Font.ITALIC, 50));
        g.drawString("BOMBERMAN", larguraMenu / 2 - 155, 113);
        g.drawString("BOMBERMAN", larguraMenu / 2 - 155, 107);
        g.drawString("BOMBERMAN", larguraMenu / 2 - 158, 110);
        g.drawString("BOMBERMAN", larguraMenu / 2 - 153, 110);
        g.setColor(new Color(0xF30505));
        g.drawString("BOMBERMAN", larguraMenu / 2 - 155, 110);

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

        g.setStroke(new BasicStroke(2));
        switch (opcaoSelecionada) {
            case 1 -> {
        g.setColor(new Color(0xA3258BD5, true));
        g.fillRect(larguraMenu / 2 - 110, alturaMenu / 2 - 70, 220, 50);
        g.setColor(Color.YELLOW);
        g.drawRect(larguraMenu / 2 - 110, alturaMenu / 2 - 70, 220, 50);

            }
            case 2 -> {
                g.setColor(new Color(0xA3258BD5, true));
                g.fillRect(larguraMenu / 2 - 60, alturaMenu / 2 + 40, 110, 50);
                g.setColor(Color.YELLOW);
                g.drawRect(larguraMenu / 2 - 60, alturaMenu / 2 + 40, 110, 50);
            }
        }
        g.setColor(Color.YELLOW);
        g.setFont(new Font("Arial", Font.BOLD, 40));
        g.drawString("COMEÇAR", larguraMenu / 2 - 100, alturaMenu / 2 - 30);
        g.drawString("SAIR", larguraMenu / 2 - 50, alturaMenu / 2 + 80);

    }

    public void setOpcaoSelecionada(int opcaoSelecionada) {
        this.opcaoSelecionada = opcaoSelecionada;
    }
    public int getOpcaoSelecionada() {
        return opcaoSelecionada;
    }
}