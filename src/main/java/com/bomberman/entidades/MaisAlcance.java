package com.bomberman.entidades;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;

public class MaisAlcance extends Item{
    private BufferedImage imagem;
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
            imagem = ImageIO.read(getClass().getResource("/Imagens/powerup_alcance.png"));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void ativarPowerUp(Jogador jogador) {
        jogador.setAlcanceBomba(jogador.getAlcanceBomba() + 1);
    }

}