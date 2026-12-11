package com.bomberman.mapa;

import com.bomberman.base.ObjetoJogo;
import com.bomberman.entidades.Item;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;

public abstract class Bloco extends ObjetoJogo {

    public static final int TAMANHO = 40;

    private final int linha;
    private final int coluna;
    private Item conteudo;

    public Bloco(int linha, int coluna) {
        super(coluna * TAMANHO, linha * TAMANHO, 0, 0, TAMANHO, TAMANHO);
        this.linha = linha;
        this.coluna = coluna;
    }

    public abstract boolean isDestrutivel();

    @Override
    public abstract void desenhar(Graphics2D g);

    @Override
    public void atualizar() {
    }

    public int getLinha() {
        return linha;
    }

    public Item getConteudo() {
        return this.conteudo;
    }
    public void setConteudo() {

    }

    public int getColuna() {
        return coluna;
    }
    
    protected static BufferedImage carregarImagem(String caminho) {
        URL url = Bloco.class.getResource(caminho);
        if (url == null) {
            return null;
        }
        try {
            return recortarTransparencia(ImageIO.read(url));
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    private static BufferedImage recortarTransparencia(BufferedImage img) {
        if (img == null || !img.getColorModel().hasAlpha()) {
            return img;
        }
        int minX = img.getWidth(), minY = img.getHeight(), maxX = -1, maxY = -1;
        for (int y = 0; y < img.getHeight(); y++) {
            for (int x = 0; x < img.getWidth(); x++) {
                int alfa = (img.getRGB(x, y) >>> 24) & 0xFF;
                if (alfa > 128) {
                    minX = Math.min(minX, x);
                    minY = Math.min(minY, y);
                    maxX = Math.max(maxX, x);
                    maxY = Math.max(maxY, y);
                }
            }
        }
        if (maxX < 0) {
            return img;
        }
        return img.getSubimage(minX, minY, maxX - minX + 1, maxY - minY + 1);
    }
}
