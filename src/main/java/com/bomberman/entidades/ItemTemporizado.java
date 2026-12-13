package com.bomberman.entidades;


import java.awt.image.BufferedImage;

public abstract class ItemTemporizado extends Item implements PowerUpTemporizado {
    private static final int DURACAO_FRAMES = 1200;

    private boolean ativo = false;
    private int framesRestantes = 0;
    private BufferedImage imagem;

    public ItemTemporizado(double x, double y, int largura, int altura) {
        super(x, y, largura, altura);
    }

    protected abstract void aplicarEfeito(Jogador jogador);

    protected abstract void removerEfeito(Jogador jogador);

    @Override
    public final void ativarPowerUp(Jogador jogador) {
        if (!ativo) {
            aplicarEfeito(jogador);
            ativo = true;
            reiniciarTempo();
        }
    }

    @Override
    public void atualizar() {
        if (ativo && framesRestantes > 0) {
            framesRestantes--;
        }
    }

    @Override
    public boolean acabou() {
        return ativo && framesRestantes <= 0;
    }

    @Override
    public void reiniciarTempo() {
        framesRestantes = DURACAO_FRAMES;
    }

    @Override
    public final void desativarPowerUp(Jogador jogador) {
        if (ativo) {
            removerEfeito(jogador);
            ativo = false;
        }
    }

    @Override
    public BufferedImage exibirNoHud() {
        return imagem;
    }

    public int getFramesRestantes() {
        return framesRestantes;
    }
}
