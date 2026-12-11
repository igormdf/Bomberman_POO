package com.bomberman.entidades;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;

public class MaisVelocidade extends Item{
    private BufferedImage imagem;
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
            imagem = ImageIO.read(getClass().getResource("/Imagens/powerup_velocidade.png"));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void ativarPowerUp(Jogador jogador) {
        jogador.setVelX(jogador.getVelX() + 1);
        jogador.setVelY(jogador.getVelY() + 1);
    }

}