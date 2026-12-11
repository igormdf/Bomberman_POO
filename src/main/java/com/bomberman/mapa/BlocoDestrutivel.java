package com.bomberman.mapa;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import com.bomberman.entidades.Item;

public class BlocoDestrutivel extends Bloco {

    private static BufferedImage IMAGEM = carregarImagem("/imagens/blocoDestrutivel.png");

    private Item conteudo;

    // se não for nula, este bloco usa esta imagem em vez da IMAGEM da fase
    private BufferedImage imagemPropria;

    public void setImagem(BufferedImage imagem) {
        this.imagemPropria = imagem;
    }

    public BlocoDestrutivel(int linha, int coluna) {
        this(linha, coluna, null);
    }

    public BlocoDestrutivel(int linha, int coluna, Item conteudo) {
        super(linha, coluna);
        this.conteudo = conteudo;
    }

    // chamado pelo Mapa ao carregar uma fase, para usar o bloco daquela fase
    public static void trocarImagem(String caminho) {
        IMAGEM = carregarImagem(caminho);
    }

    @Override
    public boolean isDestrutivel() {
        return true;
    }

    public Item destruir() {
        Item item = conteudo;
        conteudo = null;
        return item;
    }

    public Item getConteudo() {
        return conteudo;
    }

    public void setConteudo(Item conteudo) {
        this.conteudo = conteudo;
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
