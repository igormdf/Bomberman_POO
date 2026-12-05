package com.bomberman;

import com.bomberman.base.Jogo;
import com.bomberman.entidades.Jogador;
import com.bomberman.mapa.Mapa;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.util.HashMap;
import java.util.Map;

public class Bomberman extends Jogo {

    private Map<Integer, Boolean> teclasPressionadas;

    Mapa mapa = new Mapa();
    Jogador jogador = new Jogador(40, 40, 5, 5, 40, 40);

    @Override
    public void inicializar(int altura, int largura) {
        super.inicializar(altura, largura);
        teclasPressionadas = new HashMap<>();

        teclasPressionadas.put(KeyEvent.VK_W, false);
        teclasPressionadas.put(KeyEvent.VK_S, false);
        teclasPressionadas.put(KeyEvent.VK_A, false);
        teclasPressionadas.put(KeyEvent.VK_D, false);
    }

    @Override
    public void atualizar() {
        boolean esquerda = teclasPressionadas.get(KeyEvent.VK_A);
        boolean direita  = teclasPressionadas.get(KeyEvent.VK_D);
        boolean baixo    = teclasPressionadas.get(KeyEvent.VK_S);
        boolean cima     = teclasPressionadas.get(KeyEvent.VK_W);

        if (esquerda && jogador.getX() > 0) {
            jogador.setX(jogador.getX() - jogador.getVelX());
            jogador.andarEsquerda();
        } else if (direita && jogador.getX() < getLargura() - jogador.getLargura()) {
            jogador.setX(jogador.getX() + jogador.getVelX());
            jogador.andarDireita();
        } else if (baixo && jogador.getY() < getAltura() - jogador.getAltura()) {
            jogador.setY(jogador.getY() + jogador.getVelY());
            jogador.andarBaixo();
        } else if (cima && jogador.getY() > 0) {
            jogador.setY(jogador.getY() - jogador.getVelY());
            jogador.andarCima();
        } else {
            jogador.parar();
        }

        jogador.atualizar(); // troca os frames da animação
    }

    @Override
    public void desenhar(Graphics2D g) {
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, getLargura(), getAltura());
        mapa.desenhar(g);
        jogador.desenhar(g);
    }

    @Override
    public void teclaPressionada(KeyEvent e) {
        teclasPressionadas.put(e.getKeyCode(), true);
    }

    @Override
    public void teclaLiberada(KeyEvent e) {
        teclasPressionadas.put(e.getKeyCode(), false);
    }
}
