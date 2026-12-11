package com.bomberman.entidades;

import com.bomberman.base.ObjetoJogo;
import com.bomberman.mapa.Bloco;
import com.bomberman.mapa.BlocoDestrutivel;

public abstract class Item extends ObjetoJogo {
    public static final int TAMANHO = 35;
    private int linha, coluna;

    public Item(double x, double y, int largura, int altura) {
        super(x, y, 0, 0, largura, altura);
    }

    @Override
    public void atualizar() {
    }

    public void setCelula(int linha, int coluna) {
        this.linha = linha;
        this.coluna = coluna;
    }
    public int getLinha()  {
        return linha;
    }
    public int getColuna() {
        return coluna;
    }
    public void ativarPowerUp(Jogador jogador) {
    }
    public int passarFase(int fase){
        fase = fase % 3 + 1;
        return fase;
    }
}
