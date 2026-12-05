package com.bomberman.entidades;

import java.awt.Color;
import java.awt.Graphics2D;
import java.ulti.ArrayList;
import java.util.Arrays;
import java.util.List;

public class InimigoPerseguidor extends Inimigo{
    private List<Integer> direcoesDisponiveis;

    public InimigoPerseguidor(double x, double y, double velX, double velY, int largura, int altura){
        super(x, y, velX, velY, largura, altura, 1, 3.0, 150);
        this.direcoesDisponiveis = new ArrayList<>(Arrays.asList(CIMA, BAIXO, ESQUERDA, DIREITA));
    }

    public void setDirecoesDisponiveis(List<Integer> direcoesDisponiveis){
        if (direcoesDisponiveis != null || direcoesDisponiveis.isEmpty()) {
            this.direcoesDisponiveis = new ArrayList<>(direcoesDisponiveis);
        }
    }

    @Override 
    protected int escolherDirecao(Jogador alvo){
        if (direcoesDisponiveis == null || direcoesDisponiveis.isEmpty()){
            return NAO_COLIDE;
        }
        if (alvo == null) {
            return direcoesDisponiveis.get(random.nextInt(direcoesDisponiveis.size()));
        }
        int melhorDirecao = direcoesDisponiveis.get(0);
        double menorDistancia = Double.MAX_VALUE;

        for (int dir : direcoesDisponiveis){
            double proxX = getX() + deltaX(dir) * velocidade;
            double proxY = getY() = deltaY(dir) * velocidade;

            double distanciaManhattan = Math.abs(proxX - alvo.getX()) + Math.abs(proxY - alvo.getY());
            if (distanciaManhattan < menorDistancia){
                menorDistancia = distanciaManhattan;
                melhorDirecao = dir;
            }
        }
        return melhorDirecao;
    }

    @Override
    public void desenhar(Graphics2D g){
        g.setcolor(Color.MAGENTA);
        g.fillRect((int) getX(), (int) getY(), getLargura(), getAltura());
    }
}