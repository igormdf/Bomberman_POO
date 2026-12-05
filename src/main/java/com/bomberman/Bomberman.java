package com.bomberman;

import com.bomberman.base.Jogo;
import com.bomberman.entidades.Jogador;
import com.bomberman.mapa.Bloco;
import com.bomberman.mapa.Mapa;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Bomberman extends Jogo {

        private Map<Integer, Boolean> teclasPressionadas;

    private boolean limiteBaixo, limiteCima, limiteEsquerda, limiteDireita;
    @Override
    public void inicializar(int altura, int largura) {
        super.inicializar(altura,largura);
        teclasPressionadas = new HashMap<>();

        teclasPressionadas.put(KeyEvent.VK_W, false);
        teclasPressionadas.put(KeyEvent.VK_S, false);
        teclasPressionadas.put(KeyEvent.VK_A, false);
        teclasPressionadas.put(KeyEvent.VK_D, false);
    }

    Mapa mapa = new Mapa();
    Jogador jogador = new Jogador(45,45, 5, 5 , 25, 25);

    @Override
    public void atualizar() {
        tratarBordas();
        movimentarJogador();

    }

    @Override
    public void desenhar(Graphics2D g) {
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, getLargura(), getAltura());
        mapa.desenhar(g);
        jogador.desenhar(g);
    }

    public void teclaPressionada(KeyEvent e) {
        teclasPressionadas.put(e.getKeyCode(), true);
    }

    @Override
    public void teclaLiberada(KeyEvent e) {
        teclasPressionadas.put(e.getKeyCode(), false);
    }

    public void tratarBordas() {
        if (jogador.getX() <= 0) {
            limiteEsquerda = true;
        } else limiteEsquerda = false;
        if (jogador.getX() > getLargura() - jogador.getLargura()) {
            limiteDireita = true;
        } else limiteDireita = false;
        if (jogador.getY() <= 0) {
            limiteCima = true;
        } else limiteCima = false;
        if (jogador.getY() >= getAltura() - jogador.getAltura() - 4 ) {
            limiteBaixo = true;
        } else limiteBaixo = false;
    }

    public void movimentarJogador() {
        double x = jogador.getX();
        double y = jogador.getY();
        double vx = jogador.getVelX();
        double vy = jogador.getVelY();

        // eixo X
        if (teclasPressionadas.get(KeyEvent.VK_A) && !limiteEsquerda
                && !teclasPressionadas.get(KeyEvent.VK_D)
                && !jogador.colidir(x - vx, y, mapa)) {
            jogador.setX(x - vx);
            jogador.setDirecao(Jogador.ESQUERDA);
        } else if (teclasPressionadas.get(KeyEvent.VK_D) && !limiteDireita
                && !teclasPressionadas.get(KeyEvent.VK_A)
                && !jogador.colidir(x + vx, y, mapa)) {
            jogador.setX(x + vx);
            jogador.setDirecao(Jogador.DIREITA);
        }

        // eixo Y (com o X já atualizado)
        x = jogador.getX();
        if (teclasPressionadas.get(KeyEvent.VK_W) && !limiteCima
                && !teclasPressionadas.get(KeyEvent.VK_S)
                && !jogador.colidir(x, y - vy, mapa)) {
            jogador.setY(y - vy);
            jogador.setDirecao(Jogador.CIMA);
        } else if (teclasPressionadas.get(KeyEvent.VK_S) && !limiteBaixo
                && !teclasPressionadas.get(KeyEvent.VK_W)
                && !jogador.colidir(x, y + vy, mapa)) {
            jogador.setY(y + vy);
            jogador.setDirecao(Jogador.BAIXO);
        }
    }
    }