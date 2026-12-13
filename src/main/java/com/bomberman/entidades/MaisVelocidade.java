package com.bomberman.entidades;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;

import javax.imageio.ImageIO;


public class MaisVelocidade extends ItemTemporizado {
    private BufferedImage imagem;
    private final double velocidadeExtra = 1;

    public MaisVelocidade(double x, double y, int largura, int altura) {
        super(x, y, Item.TAMANHO, Item.TAMANHO);
        carregarSprite();
    }

    @Override
    public void desenhar(Graphics2D g) {
        g.drawImage(imagem, (int)getX(), (int)getY(), getLargura(), getAltura(), null);
    }

    public void carregarSprite() {
        try {
            imagem = ImageIO.read(getClass().getResource("/imagens/powerup_velocidade.png"));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    protected void aplicarEfeito(Jogador jogador) {
        jogador.setVelX(jogador.getVelX() + velocidadeExtra);
        jogador.setVelY(jogador.getVelY() + velocidadeExtra);
    }

    @Override
    protected void removerEfeito(Jogador jogador) {
        jogador.setVelX(jogador.getVelX() - velocidadeExtra);
        jogador.setVelY(jogador.getVelY() - velocidadeExtra);
    }
    public BufferedImage exibirNoHud() {
        return imagem;
    }
}
