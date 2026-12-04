package com.bomberman.entidades;

import java.awt.Color;
import java.awt.Graphics2D;

import com.bomberman.base.Atualizavel;
import com.bomberman.base.Hitbox;
import com.bomberman.base.ObjetoJogo;

public class Jogador extends ObjetoJogo implements Hitbox, Atualizavel {

        public static final int NAO_COLIDE = 0;
    public static final int CIMA = 1;
    public static final int BAIXO = 2;
    public static final int ESQUERDA = 3;
    public static final int DIREITA = 4;


    private int vida;
    private int maxbombas;
    private int bombasAtivadas;
    private double alcanceBomba;
    private int pontos;

    public Jogador(double x, double y, double velX, double velY, int largura, int altura) {
        super(x, y, velX, velY, largura, altura);
    }

    @Override
    public void desenhar(Graphics2D g) {
        g.setColor(Color.BLACK);
        g.fillRect((int)getX(), (int)getY(), getAltura(), getLargura());
        
    }

    @Override
    public void atualizar() {
        
    }

        public int colide(ObjetoJogo obj) {
        boolean colide = this.getY() + getAltura() > obj.getY() &&
                this.getY() < obj.getY() + obj.getAltura() &&
                this.getX() < obj.getX() + obj.getLargura() &&
                this.getX() + getLargura() > obj.getX();

        if (colide) {
            var overlapLeft = this.getX() + getLargura() - obj.getX();
            var overlapRight = obj.getX() + obj.getLargura() - this.getX();
            var overlapTop = this.getY() + getAltura() - obj.getY();
            var overlapBottom = obj.getY() + obj.getAltura() - this.getY();

            var minOverlap = Math.min(
                    Math.min(
                            overlapBottom,
                            overlapLeft),
                    Math.min(
                            overlapRight,
                            overlapTop
                    ));

            if (minOverlap == overlapTop && this.getVelY() > 0) {
                // colide por cima
                return CIMA;
            } else if (minOverlap == overlapBottom && this.getVelY() < 0) {
                // colide por baixo
                return BAIXO;
            } else if (minOverlap == overlapLeft && this.getVelX() > 0) {
                // colide pela esquerda
                return ESQUERDA;
            } else if (minOverlap == overlapRight && this.getVelX() < 0) {
                // colide pela direita
                return DIREITA;
            }
        }

        return NAO_COLIDE;
    }

    public int getVida() {
        return vida;
    }

    public void setVida(int vida) {
        this.vida = vida;
    }

    public int getMaxbombas() {
        return maxbombas;
    }

    public void setMaxbombas(int maxbombas) {
        this.maxbombas = maxbombas;
    }

    public int getBombasAtivadas() {
        return bombasAtivadas;
    }

    public void setBombasAtivadas(int bombasAtivadas) {
        this.bombasAtivadas = bombasAtivadas;
    }

    public double getAlcanceBomba() {
        return alcanceBomba;
    }

    public void setAlcanceBomba(double alcanceBomba) {
        this.alcanceBomba = alcanceBomba;
    }

    public int getPontos() {
        return pontos;
    }

    public void setPontos(int pontos) {
        this.pontos = pontos;
    }

    @Override
    public double getDistancia(ObjetoJogo obj) {
        return super.getDistancia(obj);
    }

    @Override
    public void setVelY(double velY) {
        super.setVelY(velY);
    }

    @Override
    public double getVelY() {
        return super.getVelY();
    }

    @Override
    public void setVelX(double velX) {
        super.setVelX(velX);
    }

    @Override
    public double getVelX() {
        return super.getVelX();
    }

    @Override
    public void setY(double y) {
        super.setY(y);
    }

    @Override
    public double getY() {
        return super.getY();
    }

    @Override
    public void setX(double x) {
        super.setX(x);
    }

    @Override
    public double getX() {
        return super.getX();
    }

   
    

   
    
}
