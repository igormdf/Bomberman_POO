package com.bomberman.entidades;

import com.bomberman.base.ObjetoJogo;
import com.bomberman.mapa.Bloco;
import com.bomberman.mapa.Mapa;
import com.bomberman.telas.Hud;
import com.bomberman.entidades.InimigoChefao;

import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ExplosaoCruzChefao extends Explosao {

    private final List<Point> celulasCruz;

    public ExplosaoCruzChefao(InimigoChefao chefao, Mapa mapa, List<Bomba> bombas) {
        super(new BombaTemporaria(chefao), mapa, bombas);
        this.celulasCruz = calcularCelulasCruz(chefao, mapa, bombas);
    }


    private static class BombaTemporaria extends Bomba {
        BombaTemporaria(InimigoChefao chefao) {
            super(
                    linhaDoCentro(chefao),
                    colunaDoCentro(chefao),
                    chefao.getAlcanceCruzEmBlocos()
            );
            detonarAgora();
        }
    }

    private static int colunaDoCentro(InimigoChefao chefao) {
        return (int) ((chefao.getX() + chefao.getLargura() / 2.0) / Bloco.TAMANHO);
    }

    private static int linhaDoCentro(InimigoChefao chefao) {
        double centroYPixels = chefao.getY() + chefao.getAltura() / 2.0;
        // Se o chefão estiver posicionado com Hud.espacoHud no Y, desconta o HUD para achar a linha da matriz
        double yRelativoAoMapa = centroYPixels >= Hud.espacoHud ? centroYPixels - Hud.espacoHud : centroYPixels;
        return (int) (yRelativoAoMapa / Bloco.TAMANHO);
    }

    private static List<Point> calcularCelulasCruz(InimigoChefao chefao, Mapa mapa, List<Bomba> bombas) {
        List<Point> celulas = new ArrayList<>();
        int colunaCentro = colunaDoCentro(chefao);
        int linhaCentro = linhaDoCentro(chefao);
        int alcance = chefao.getAlcanceCruzEmBlocos();

        int[][] dirs = { {-1, 0}, {1, 0}, {0, -1}, {0, 1} };

        celulas.add(new Point(colunaCentro, linhaCentro));
        detonarBombas(linhaCentro, colunaCentro, bombas);

        for (int[] d : dirs) {
            for (int passo = 1; passo <= alcance; passo++) {
                int l = linhaCentro + d[0] * passo;
                int c = colunaCentro + d[1] * passo;
                Bloco bloco = mapa.getBloco(l, c);

                if (bloco != null && !bloco.isDestrutivel()) {
                    break;
                }
                celulas.add(new Point(c, l));
                if (bloco != null) {
                    mapa.removerBloco(l, c);
                    break;
                }
                detonarBombas(l, c, bombas);
            }
        }
        return Collections.unmodifiableList(celulas);
    }

    private static void detonarBombas(int linha, int coluna, List<Bomba> bombas) {
        for (Bomba b : bombas) {
            if (b.getLinha() == linha && b.getColuna() == coluna) {
                b.detonarAgora();
            }
        }
    }

    @Override
    public boolean atinge(int linha, int coluna) {
        return celulasCruz.contains(new Point(coluna, linha));
    }

    @Override
    public boolean atinge(ObjetoJogo alvo) {
        if (alvo instanceof Inimigo) {
            return false;
        }
        return super.atinge(alvo);
    }

    @Override
    public void desenhar(Graphics2D g) {
        if (terminou()) {
            return;
        }
        int decorrido = duracaoFrames - getFramesRestantes();
        BufferedImage quadro = Bomba.quadro(11 + decorrido * 6 / duracaoFrames);
        for (Point c : celulasCruz) {
            int x = c.x * Bloco.TAMANHO;
            int y = c.y * Bloco.TAMANHO + Hud.espacoHud;
            if (quadro != null) {
                g.drawImage(quadro, x, y, Bloco.TAMANHO, Bloco.TAMANHO, null);
            }
        }
    }
}