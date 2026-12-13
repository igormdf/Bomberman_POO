package com.bomberman.telas;

import com.bomberman.mapa.Mapa;

import java.awt.*;

public class Transicao {
    private int ticks = 0;
    private boolean transicaoFinalizada;
    private boolean transicaoIniciada;
    public Transicao() {
    }
    public void desenharTransicao(Graphics2D g) {
        ticks++;
        int altura = Mapa.ALTURA;
        int topoDoMapa = 64;
        int largura = Mapa.LARGURA;
        int alturaFaixa = 40;
        int velTransicao = 3 * ticks;
        int posTransicao = largura - velTransicao;

        g.setColor(Color.BLACK);
        if (posTransicao >= largura * -2) {
            transicaoFinalizada = false;
            transicaoIniciada = true;
            for (int i = 0; i < 15; i+= 2) {
            g.fillRect(posTransicao, topoDoMapa + (40 * (i)), largura * 2, alturaFaixa);
            }
            for (int i = 1; i < 15; i+= 2) {
                g.fillRect(posTransicao + 40, topoDoMapa + (40 * (i)), largura * 2, alturaFaixa);
            }
        } else {
            transicaoFinalizada = true;
            transicaoIniciada = false;
            ticks = 0;
        }
    }
    public boolean getFinalizado() {
        return transicaoFinalizada;
    }

    public boolean getIniciado() {
        return transicaoIniciada;
    }
}
