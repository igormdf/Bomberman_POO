package com.bomberman.entidades;

import com.bomberman.Bomberman;
import com.bomberman.mapa.Bloco;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;

public class Portal extends Item{
    private BufferedImage imagem;

    public Portal(double x, double y, int largura, int altura) {
        super(x, y, largura, altura);
        carregarSprite();
    }

    @Override
    public void desenhar(Graphics2D g) {
        g.drawImage(imagem, (int)getX(), (int)getY(), Bloco.TAMANHO, Bloco.TAMANHO, null);
    }

    public void carregarSprite() {
        try {
            imagem = ImageIO.read(getClass().getResource("/Imagens/portal.png"));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}