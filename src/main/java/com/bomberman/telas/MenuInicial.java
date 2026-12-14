package com.bomberman.telas;

import com.bomberman.mapa.Mapa;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;

public class MenuInicial {

    private int opcaoSelecionada = 1;
    private int opcaoConfirmada;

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