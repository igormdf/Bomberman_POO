package com.bomberman.entidades;

import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.bomberman.base.ObjetoJogo;
import com.bomberman.mapa.Bloco;
import com.bomberman.mapa.Mapa;
import com.bomberman.telas.Hud;


public class Explosao extends ObjetoJogo {

    public static final int duracaoFrames = 36;

    private static final int primeiroQuadro = 11;
    private static final int totalQuadros = 6;

    private static final int[][] direcoes = { {-1, 0}, {1, 0}, {0, -1}, {0, 1} };

    private final int linha;
    private final int coluna;
    private final int ordem;
    private final List<Point> celulasAtingidas;
    private int framesRestantes;
    public static final int framesComDano = 6;

    public static final int PONTOS_POR_BLOCO = 10;
    private int blocosDestruidos;

    public Explosao(Bomba bomba, Mapa mapa, List<Bomba> bombas) {
        super(bomba.getColuna() * Bloco.TAMANHO, bomba.getLinha() * Bloco.TAMANHO,
                0, 0, Bloco.TAMANHO, Bloco.TAMANHO);
        this.linha = bomba.getLinha();
        this.coluna = bomba.getColuna();
        this.ordem = bomba.getOrdem();
        this.framesRestantes = duracaoFrames - bomba.framesDesdeQueExplodiu();
        //Collections.unmodifiableList(lista) devolve uma versão só de leitura da lista
        this.celulasAtingidas = Collections.unmodifiableList(
                calcularCelulas(linha, coluna, bomba.getAlcance(), mapa, bombas));
    }

    private List<Point> calcularCelulas(int linha, int coluna, int alcance,
                                               Mapa mapa, List<Bomba> bombas) {
        List<Point> atingidas = new ArrayList<>();
        atingidas.add(new Point(coluna, linha));
        detonarBombasEm(linha, coluna, bombas);

        for (int[] d : direcoes) {
            for (int passo = 1; passo <= alcance; passo++) {
                int l = linha + d[0] * passo;
                int c = coluna + d[1] * passo;
                Bloco bloco = mapa.getBloco(l, c);

                if (bloco != null && !bloco.isDestrutivel()) {
                    break;                              
                }
                atingidas.add(new Point(c, l));
                if (bloco != null) {
                    mapa.removerBloco(l, c);
                    blocosDestruidos++; 
                    break;
                }
                detonarBombasEm(l, c, bombas);        
            }
        }
        return atingidas;
    }

    private static void detonarBombasEm(int linha, int coluna, List<Bomba> bombas) {
        for (Bomba b : bombas) {
            if (b.getLinha() == linha && b.getColuna() == coluna) {
                b.detonarAgora();
            }
        }
    }

    @Override
    public void atualizar() {
        if (framesRestantes > 0) {
            framesRestantes--;
        }
    }

    public boolean terminou() {
        return framesRestantes <= 0;
    }

    @Override
    public void desenhar(Graphics2D g) {
        if (terminou()) return;

        BufferedImage quadro = quadroAtual();
        for (Point c : celulasAtingidas) {
            int x = c.x * Bloco.TAMANHO;
            int y = c.y * Bloco.TAMANHO + Hud.espacoHud;
            if (quadro != null) {
                g.drawImage(quadro, x, y, Bloco.TAMANHO, Bloco.TAMANHO, null);
            } 
        }
    }


    private BufferedImage quadroAtual() {
        int decorrido = duracaoFrames - framesRestantes;
        return Bomba.quadro(primeiroQuadro + decorrido * totalQuadros / duracaoFrames);
    }

    public int getLinha() { return linha; }
    public int getColuna() { return coluna; }
    public int getOrdem() { return ordem; }
    public int getFramesRestantes() { return framesRestantes; }
    public List<Point> getCelulasAtingidas() { return celulasAtingidas; }
    public int getBlocosDestruidos() { return blocosDestruidos; }

    /** Diz se o fogo desta explosão está na célula (linha, coluna). */
    public boolean atinge(int linha, int coluna) {
        return celulasAtingidas.contains(new Point(coluna, linha));
    }

    /**
     * Diz se o fogo desta explosão pega o alvo (jogador, inimigo...).
      O alvo está no fogo quando a célula do cnetro dele está pegando fogo.
     
     * A conta "pixel -> célula" é a mesma de Jogador.getLinha()/getColuna()
     * (que decide onde a bomba cai): se mudar lá, tem que mudar aqui também.
     */
    public boolean atinge(ObjetoJogo alvo) {
        if (!causaDano()) return false;

        int colunaAlvo = (int) (alvo.getX() + alvo.getLargura() / 2.0) / Bloco.TAMANHO;
        int linhaAlvo = (int) ((alvo.getY() - Hud.espacoHud) + alvo.getAltura() / 2.0) / Bloco.TAMANHO;
        return atinge(linhaAlvo, colunaAlvo);
    }

    public boolean causaDano() {
    int decorrido = duracaoFrames - framesRestantes;
    return decorrido < framesComDano;
}
}
