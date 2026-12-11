package com.bomberman.entidades;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.List;
import java.util.Random;

import com.bomberman.base.Atualizavel;
import com.bomberman.base.Hitbox;
import com.bomberman.base.ObjetoJogo;
import com.bomberman.mapa.Bloco;
import com.bomberman.mapa.Mapa;
import com.bomberman.telas.Hud;

public abstract class Inimigo extends ObjetoJogo implements Hitbox, Atualizavel {
    public static final int NAO_COLIDE = 0;
    public static final int CIMA = 1;
    public static final int BAIXO = 2;
    public static final int ESQUERDA = 3;
    public static final int DIREITA = 4;

    protected int vida;
    protected double velocidade;
    protected int pontos;
    protected int direcaoAtual;
    protected final Random random = new Random();

    public Inimigo(double x, double y, double velX, double velY, int largura, int altura, int vida, double velocidade, int pontos) {
        super(x, y, 0, 0, largura, altura);
        this.vida = vida;
        this.velocidade = velocidade;
        this.pontos = pontos;
        this.direcaoAtual = DIREITA;
    }

    protected abstract int escolherDirecao(Jogador alvo);

    @Override
    public void atualizar() {
        // Atualizacao com contexto do mapa e alvo e feita via atualizar(Mapa, Jogador)
    }

    public void atualizar(Mapa mapa, Jogador alvo) {
        if (direcaoAtual == NAO_COLIDE) {
            direcaoAtual = escolherDirecao(alvo);
        }

        double novoX = getX() + deltaX(direcaoAtual) * velocidade;
        double novoY = getY() + deltaY(direcaoAtual) * velocidade;

        if (podeMoverPara(novoX, novoY, mapa)) {
            setX(novoX);
            setY(novoY);
        } else {
            int direcaoAnterior = direcaoAtual;
            direcaoAtual = escolherDirecao(alvo);
            if (direcaoAtual == direcaoAnterior) {
                direcaoAtual = NAO_COLIDE;
            }
        }
    }
    private boolean podeMoverPara(double x, double y, Mapa mapa) {
        int minX = 0;
        int maxX = Mapa.COLUNAS * Bloco.TAMANHO;
        int minY = Hud.espacoHud;
        int maxY = Hud.espacoHud + Mapa.LINHAS * Bloco.TAMANHO;

        if (x < minX || y < minY || x + getLargura() > maxX || y + getAltura() > maxY) {
            return false;
        }

        // Testa os 4 cantos da caixa do inimigo na grade do mapa
        double[][] cantos = {
                {x, y},
                {x + getLargura() - 1, y},
                {x, y + getAltura() - 1},
                {x + getLargura() - 1, y + getAltura() - 1}
        };

        for (double[] canto : cantos) {
            int col = (int) (canto[0] / Bloco.TAMANHO);
            int lin = (int) ((canto[1] - Hud.espacoHud) / Bloco.TAMANHO);
            if (lin < 0 || lin >= Mapa.LINHAS || col < 0 || col >= Mapa.COLUNAS) {
                return false;
            }
            Bloco bloco = mapa.getBloco(lin, col);
            if (bloco != null) {
                return false;
            }
        }
        return true;
    }

    @Override
    public void desenhar(Graphics2D g) {
        g.setColor(Color.RED);
        g.fillRect((int) getX(), (int) getY(), getLargura(), getAltura());
    }

    public void definirNovaDirecao(Jogador alvo, List<Integer> direcoesLivres) {
        if (direcoesLivres == null || direcoesLivres.isEmpty()) {
            this.direcaoAtual = NAO_COLIDE;
            return;
        }
        this.direcaoAtual = escolherDirecao(alvo);
    }

    protected int deltaX(int direcao) {
        return switch (direcao) {
            case ESQUERDA -> -1;
            case DIREITA -> 1;
            default -> 0;
        };
    }

    protected int deltaY(int direcao) {
        return switch (direcao) {
            case CIMA -> -1;
            case BAIXO -> 1;
            default -> 0;
        };
    }

    public int getVida() {
        return vida;
    }

    public void setVida(int vida) {
        this.vida = vida;
    }

    public double getVelocidade() {
        return velocidade;
    }

    public int getPontos() {
        return pontos;
    }

    public int getDirecaoAtual() {
        return direcaoAtual;
    }

    public void setDirecaoAtual(int direcaoAtual) {
        this.direcaoAtual = direcaoAtual;
    }
}