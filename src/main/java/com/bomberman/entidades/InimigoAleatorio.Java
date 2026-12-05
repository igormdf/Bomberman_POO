package com.bomberman.entidades;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class InimigoAleatorio extends Inimigo {
    private List<Integer> direcoesDisponiveis;

    public InimigoAleatorio(double x, double y, double velX, double velY, int largura, int altura) {
        super(x, y, velX, velY, largura, altura, 1, 6.0, 100);
        this.direcoesDisponiveis = new ArrayList<>(Arrays.asList(CIMA,BAIXO,ESQUERDA, DIREITA));
    }

    public void setDirecoesDisponiveis(List<Integer> direcoesDisponiveis){
        if (direcoesDisponiveis != null && !direcoesDisponiveis.isEmpty()){
            this.direcoesDisponiveis = new ArrayList<>(direcoesDisponiveis);
        }
    }

    @Override
    protected int escolherDirecao(Jogador alvo) {
        if (direcoesDisponiveis == null || direcoesDisponiveis.isEmpty()){
            return NAO_COLIDE;
        }
        int indice = random.nextInt(direcoesDisponiveis.size());
        return direcoesDisponiveis.get(indice);
    }

    @Override
    public void desenhar(Graphics2D g){
        g.setColor(Color.ORANGE);
        g.fillRect((int) getX(), (int) getY(), getLargura(), getAltura());
    }
}