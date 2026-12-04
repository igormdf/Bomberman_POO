package com.bomberman.mapa;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

public class BlocoFixo extends Bloco {

    private static final BufferedImage IMAGEM = carregarImagem("/imagens/blocoFixo.png");

    public BlocoFixo(int linha, int coluna) {
        super(linha, coluna);
    }

    @Override
    public boolean isDestrutivel() {
        return false;
    }

    @Override
    public void desenhar(Graphics2D g) {
        int x = (int) getX();
        int y = (int) getY();
        if (IMAGEM != null) {
            g.drawImage(IMAGEM, x, y, getLargura(), getAltura(), null);
        } 
    }
}
