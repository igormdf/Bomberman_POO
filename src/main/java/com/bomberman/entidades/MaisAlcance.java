package com.bomberman.entidades;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;

import javax.imageio.ImageIO;


public class MaisAlcance extends ItemTemporizado {
    private BufferedImage imagem;
    private final int alcance = 1;    

    public MaisAlcance(double x, double y, int largura, int altura) {
        super(x, y, Item.TAMANHO, Item.TAMANHO);
        carregarSprite();
    }

    @Override
    public void desenhar(Graphics2D g) {
        g.drawImage(imagem, (int)getX(), (int)getY(), getLargura(), getAltura(), null);
    }

    public void carregarSprite() {
        try {
            imagem = ImageIO.read(getClass().getResource("/imagens/powerup_alcance.png"));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    protected void aplicarEfeito(Jogador jogador) {
        jogador.setAlcanceBomba(jogador.getAlcanceBomba() + alcance);
    }

    @Override
    protected void removerEfeito(Jogador jogador) {
        jogador.setAlcanceBomba(jogador.getAlcanceBomba() - alcance);
    }

    public BufferedImage exibirNoHud() {
        return imagem;
    }
}
