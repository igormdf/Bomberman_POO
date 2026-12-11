package com.bomberman.mapa;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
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
    private boolean centroLivre;

    private BufferedImage background;
    private final Bloco[][] blocos = new Bloco[LINHAS][COLUNAS];
    private final Random random = new Random();

    // mapa padrão (sem JSON): fundo e blocos originais
    public Mapa() {
        mapaDesenho();
        gerarBlocos();
    }

    // mapa de uma fase: fundo e sprites dos blocos vêm do JSON,
    // os blocos continuam sendo gerados na hora por gerarBlocos()
    public Mapa(Fase fase) {
        this.centroLivre = Boolean.TRUE.equals(fase.centroLivre());
        carregarBackground(fase.imagemFundo());
        BlocoFixo.trocarImagem(fase.blocoFixo());
        BlocoDestrutivel.trocarImagem(fase.blocoDestrutivel());
        gerarBlocos();
    }

    public void mapaDesenho() {
        carregarBackground("/imagens/background15x15.png");
    }

    private void carregarBackground(String caminho) {
        try {
            background = ImageIO.read(getClass().getResource(caminho));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void gerarBlocos() {
        double chanceCaixa = centroLivre ? 0.15 : CHANCE_BLOCO_DESTRUTIVEL;

        for (int linha = 0; linha < LINHAS; linha++) {
            for (int coluna = 0; coluna < COLUNAS; coluna++) {
                boolean borda = linha == 0 || coluna == 0 || linha == LINHAS - 1 || coluna == COLUNAS - 1;

                boolean centro = centroLivre && Math.abs(linha - 7) <= 1 && Math.abs(coluna - 7) <= 1;
                boolean pilar = linha % 2 == 0 && coluna % 2 == 0 && !centro;

                if (borda || pilar) {
                    blocos[linha][coluna] = new BlocoFixo(linha, coluna);
                } else if (!centro && !areaInicial(linha, coluna) && random.nextDouble() < chanceCaixa) {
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

    public Item removerBloco(int linha, int coluna) {
        Bloco bloco = getBloco(linha, coluna);
        if (bloco == null || !bloco.isDestrutivel()) {
            return null;
        }
        blocos[linha][coluna] = null;
        return ((BlocoDestrutivel) bloco).destruir();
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