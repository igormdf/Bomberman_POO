package com.bomberman.entidades;

import com.bomberman.base.ObjetoJogo;

public abstract class Item extends ObjetoJogo {

    public Item(double x, double y, int largura, int altura) {
        super(x, y, 0, 0, largura, altura);
    }

    @Override
    public void atualizar() {
    }
}
