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


    private boolean limiteEsquerdaBaixo, limiteDireitaCima;
    @Override
    public void inicializar(int altura, int largura) {
        super.inicializar(altura,largura);
        teclasPressionadas = new HashMap<>();

        teclasPressionadas.put(KeyEvent.VK_W, false);
        teclasPressionadas.put(KeyEvent.VK_S, false);
        teclasPressionadas.put(KeyEvent.VK_A, false);
        teclasPressionadas.put(KeyEvent.VK_D, false);
        teclasPressionadas.put(KeyEvent.VK_SPACE, false);
    }

    Mapa mapa = new Mapa();
    Jogador jogador = new Jogador(50,50, 5, 5 , 30, 40);

    @Override
    public void atualizar() {
        tratarBordas();


        if (teclasPressionadas.get(KeyEvent.VK_A) & !limiteEsquerdaBaixo) {
            jogador.setX(jogador.getX() - jogador.getVelX());
        } else if (teclasPressionadas.get(KeyEvent.VK_D) & !limiteDireitaCima) {
            jogador.setX(jogador.getX() + jogador.getVelX());
        } else if (teclasPressionadas.get(KeyEvent.VK_S) & !limiteEsquerdaBaixo) {
            jogador.setY(jogador.getY() + jogador.getVelY());
        } else if (teclasPressionadas.get(KeyEvent.VK_W) & !limiteDireitaCima) {
            jogador.setY(jogador.getY() - jogador.getVelY());
        }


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

    public void teclaPressionada(KeyEvent e) {
        teclasPressionadas.put(e.getKeyCode(), true);
    }

    @Override
    public void teclaLiberada(KeyEvent e) {
        teclasPressionadas.put(e.getKeyCode(), false);
    }

    public void tratarBordas() {
        if (jogador.getX() <= 0 | jogador.getY() >= getAltura() - (jogador.getAltura())) {
            limiteEsquerdaBaixo = true;
        } else limiteEsquerdaBaixo = false;
        if (jogador.getX() >= (getLargura() - jogador.getLargura()) | jogador.getY() <= 0) {
            limiteDireitaCima = true;
        } else limiteDireitaCima = false;
    }
}