package com.bomberman.mapa;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import com.bomberman.entidades.Item;

public class BlocoDestrutivel extends Bloco {

    private static final BufferedImage IMAGEM = carregarImagem("/imagens/blocoDestrutivel.png");

    private Item conteudo;

    public BlocoDestrutivel(int linha, int coluna) {
        this(linha, coluna, null);
    }

    public BlocoDestrutivel(int linha, int coluna, Item conteudo) {
        super(linha, coluna);
        this.conteudo = conteudo;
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
        if (IMAGEM != null) {
            g.drawImage(IMAGEM, x, y, getLargura(), getAltura(), null);
        } 
    }
}
