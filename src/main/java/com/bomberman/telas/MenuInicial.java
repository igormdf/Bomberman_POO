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

        int largura = 600;
        int altura = 664;
        int centroX = largura / 2;

        Color ciano = new Color(0x19BFC7);
        Color vermelho = new Color(0xF30505);
        Color amarelo = new Color(0xFFE500);
        Color azul = new Color(0x087BFF);

        g.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        // FUNDO
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, largura, altura);

        // CONTORNO AZUL
        g.setColor(azul);
        g.setStroke(new BasicStroke(4));
        g.drawRect(5, 5, 590, 654);


        // TÍTULO BOMBERMAN
        g.setColor(ciano);
        g.fillRect(35, 105, 530, 105);

        g.setColor(Color.BLACK);
        g.setStroke(new BasicStroke(6));
        g.drawRect(40, 110, 520, 95);

        g.setFont(new Font("Arial Black", Font.BOLD | Font.ITALIC, 52));

        desenharTexto(g, "BOMBERMAN", centroX, 178, vermelho);


        // PAINEL DO MENU
        int painelX = 95;
        int painelY = 310;
        int painelLargura = 410;
        int painelAltura = 270;

        g.setColor(ciano);
        g.fillRect(painelX, painelY, painelLargura, painelAltura);

        g.setColor(Color.BLACK);
        g.setStroke(new BasicStroke(6));
        g.drawRect(painelX + 5, painelY + 5, painelLargura - 10, painelAltura - 10);


        // BOTÃO COMEÇAR
        int botaoX = 150;
        int botaoY = 355;
        int botaoLargura = 300;
        int botaoAltura = 65;

        if (opcaoSelecionada == 1) {

            g.setColor(amarelo);
            g.fillRect(botaoX, botaoY, botaoLargura, botaoAltura);

            g.setColor(Color.BLACK);
            g.setStroke(new BasicStroke(5));
            g.drawRect(botaoX, botaoY, botaoLargura, botaoAltura);

            // SETA ESQUERDA
            g.setStroke(new BasicStroke(2));
            g.setColor(amarelo);
            g.fillPolygon(
                    new int[]{130, 150, 130},
                    new int[]{370, 387, 405},
                    3
            );
            g.setColor(Color.BLACK);
            g.drawPolygon(
                    new int[]{130, 150, 130},
                    new int[]{370, 387, 405},
                    3);

            // SETA DIREITA
            g.setColor(Color.YELLOW);
            g.fillPolygon(
                    new int[]{470, 450, 470},
                    new int[]{370, 387, 405},
                    3
            );
            g.setColor(Color.BLACK);
            g.drawPolygon(
                    new int[]{470, 450, 470},
                    new int[]{370, 387, 405},
                    3
            );

        }

        // TEXTO COMEÇAR
        g.setFont(new Font("Arial Black", Font.BOLD | Font.ITALIC, 35));
        desenharTexto(g, "COMEÇAR", centroX, 400, amarelo);


        // BOTÃO SAIR
        if (opcaoSelecionada == 2) {
            g.setColor(amarelo);
            g.setStroke(new BasicStroke(5));
            g.fillRect(235, 475, 130, 65);
            g.setColor(Color.BLACK);
            g.drawRect(235, 475, 130, 65);
        }

        g.setFont(new Font("Arial Black", Font.BOLD | Font.ITALIC, 40));
        desenharTexto(g, "SAIR", centroX, 520, amarelo);
    }
    // TEXTO CENTRALIZADO COM CONTORNO
    private void desenharTexto(
            Graphics2D g, String texto,
            int centroX, int y, Color cor) {

        FontMetrics fm = g.getFontMetrics();
        int x = centroX - fm.stringWidth(texto) / 2;

        g.setColor(Color.BLACK);

        for (int i = -2; i <= 2; i++) {
            for (int j = -2; j <= 2; j++) {
                g.drawString(texto, x + i, y + j);
            }
        }

        g.setColor(cor);
        g.drawString(texto, x, y);
    }

    public void setOpcaoSelecionada(int opcaoSelecionada) {
        this.opcaoSelecionada = opcaoSelecionada;
    }
    public int getOpcaoSelecionada() {
        return opcaoSelecionada;
    }
}