package com.bomberman;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import com.bomberman.base.Jogo;
import com.bomberman.entidades.Bomba;
import com.bomberman.entidades.Jogador;
import com.bomberman.mapa.Mapa;

public class Bomberman extends Jogo {

        private Map<Integer, Boolean> teclasPressionadas;
        List<Bomba> bomba = new ArrayList<>();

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
        teclasPressionadas.put(KeyEvent.VK_SPACE, false);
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

        jogador.atualizar();
        if (teclasPressionadas.get(KeyEvent.VK_SPACE)) {
            tentarColocarBomba();
        }

        atualizarBombas();
    }

    private void tentarColocarBomba() {
        if (jogador.getBombasAtivadas() >= jogador.getMaxbombas()) {
            return; 
        }
        if (existeBombaEm(jogador.getLinha(), jogador.getColuna())) {
            return;
        }
        bomba.add(jogador.colocarBomba());
    }

    private boolean existeBombaEm(int linha, int coluna) {
        for (Bomba b : bomba) {
            if (b.getLinha() == linha && b.getColuna() == coluna) {
                return true;
            }
        }
        return false;
    }

    private void atualizarBombas() {
        Iterator<Bomba> it = bomba.iterator();
        while (it.hasNext()) {
            Bomba b = it.next();

            b.atualizar();

            if (b.explodiu() && !b.isExplosaoTratada()) {
                b.setExplosaoTratada(true);
                List<Point> fogo = mapa.explodir(b.getLinha(), b.getColuna(), b.getAlcance());
                b.setCelulasFogo(fogo);
                detonarBombasAtingidas(fogo);
            }

            if (b.getCelulasFogo().equals(jogador.getColuna(), jogador.getLinha())) {

            }

            if (b.terminou()) {
                it.remove();
                jogador.bombaTerminou();
            }
        }
    }

    private void detonarBombasAtingidas(List<Point> fogo) {
        for (Bomba outra : bomba) {
            if (fogo.contains(new Point(outra.getColuna(), outra.getLinha()))) {
                outra.detonar();
            }
        }
    }

    @Override
    public void desenhar(Graphics2D g) {
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, getLargura(), getAltura());
        mapa.desenhar(g);

        for (Bomba bomba : bomba) {
            bomba.desenhar(g);
        }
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
