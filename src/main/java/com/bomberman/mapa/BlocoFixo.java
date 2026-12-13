package com.bomberman.mapa;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

public class BlocoFixo extends Bloco {

    private static BufferedImage IMAGEM = carregarImagem("/imagens/blocoFixo.png");

    // se não for nula, este bloco usa esta imagem em vez da imagem da fase
    private BufferedImage imagemPropria;

    public BlocoFixo(int linha, int coluna) {
        super(linha, coluna);
    }

    public void setImagem(BufferedImage imagem) {
        this.imagemPropria = imagem;
    }

    // chamado pelo Mapa ao carregar uma fase, para usar o bloco daquela fase
    public static void trocarImagem(String caminho) {
        IMAGEM = carregarImagem(caminho);
    }

    @Override
    public boolean isDestrutivel() {
        return false;
    }

    @Override
    public void desenhar(Graphics2D g) {
        int x = (int) getX();
        int y = (int) getY();
        BufferedImage img = imagemPropria != null ? imagemPropria : IMAGEM;
        if (img != null) {
            g.drawImage(img, x, y, getLargura(), getAltura(), null);
        }
    }
}