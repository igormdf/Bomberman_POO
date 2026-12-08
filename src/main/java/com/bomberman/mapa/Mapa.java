package com.bomberman.mapa;

import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import javax.imageio.ImageIO;

import com.bomberman.entidades.Item;
import com.bomberman.telas.Hud;

public class Mapa {

    public static final int LINHAS = 15; 
    public static final int COLUNAS = 15;
    public static final int LARGURA = COLUNAS * Bloco.TAMANHO;
    public static final int ALTURA = LINHAS * Bloco.TAMANHO;
    private static final double CHANCE_BLOCO_DESTRUTIVEL = 0.6;

    private BufferedImage background;
    private final Bloco[][] blocos = new Bloco[LINHAS][COLUNAS];
    private final Random random = new Random();

    public Mapa() {
        mapaDesenho();
        gerarBlocos();
    }

    public void mapaDesenho() {
        try {
            background = ImageIO.read(getClass().getResource("/imagens/background15x15.png"));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    private void gerarBlocos() {
        for (int linha = 0; linha < LINHAS; linha++) {
            for (int coluna = 0; coluna < COLUNAS; coluna++) {
                boolean borda = linha == 0 || coluna == 0 || linha == LINHAS - 1 || coluna == COLUNAS - 1;
                boolean pilar = linha % 2 == 0 && coluna % 2 == 0;

                if (borda || pilar) {
                    blocos[linha][coluna] = new BlocoFixo(linha, coluna);
                } else if (!areaInicial(linha, coluna) && random.nextDouble() < CHANCE_BLOCO_DESTRUTIVEL) {
                    blocos[linha][coluna] = new BlocoDestrutivel(linha, coluna);
                }
            }
        }
    }


    private boolean areaInicial(int linha, int coluna) {
        int dl = Math.min(linha - 1, LINHAS - 2 - linha);
        int dc = Math.min(coluna - 1, COLUNAS - 2 - coluna);
        return dl + dc <= 1; 
    }

    public void desenhar(Graphics2D g) {
        g.drawImage(background, 0, Hud.espacoHud, LARGURA, ALTURA, null);
        for (Bloco[] linha : blocos) {
            for (Bloco bloco : linha) {
                if (bloco != null) {
                    bloco.desenhar(g);
                }
            }
        }
    }

    public Item destruirBloco(int linha, int coluna) {
        Bloco bloco = getBloco(linha, coluna);
        if (bloco == null || !bloco.isDestrutivel()) {
            return null;
        }
        blocos[linha][coluna] = null;
        return ((BlocoDestrutivel) bloco).destruir();
    }

    public List<Point> explodir(int linha, int coluna, int alcance) {
        List<Point> atingidas = new ArrayList<>();
        atingidas.add(new Point(coluna, linha));

        int[][] direcoes = { {-1, 0}, {1, 0}, {0, -1}, {0, 1} };
        for (int[] d : direcoes) {
            for (int passo = 1; passo <= alcance; passo++) {
                int l = linha + d[0] * passo;
                int c = coluna + d[1] * passo;
                Bloco bloco = getBloco(l, c);

                if (bloco != null && !bloco.isDestrutivel()) {
                    break;                     
                }
                atingidas.add(new Point(c, l));
                if (bloco != null) {
                    destruirBloco(l, c);         
                    break;
                }

                
            }
        }
        return atingidas;
    }

    public Bloco getBloco(int linha, int coluna) {
        if (linha < 0 || linha >= LINHAS || coluna < 0 || coluna >= COLUNAS) {
            return null;
        }
        return blocos[linha][coluna];
    }

    public BufferedImage getBackground() {
        return background;
    }


}
