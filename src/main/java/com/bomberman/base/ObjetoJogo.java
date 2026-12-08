package com.bomberman.base;

import com.bomberman.telas.Hud;

import java.awt.Graphics2D;

public abstract class ObjetoJogo implements Hitbox, Atualizavel {

    private double x, y;
    private double velX, velY;
    private int largura, altura;

    public ObjetoJogo(double x, double y, double velX, double velY, int altura, int largura) {
        this.x = x;
        this.y = y + Hud.espacoHud;
        this.velX = velX;
        this.velY = velY;
        this.largura = largura ;
        this.altura = altura;
    }

    public abstract void desenhar(Graphics2D g);

    public double getX() {
        return x;
    }

    public void setX(double x) {
        this.x = x;
    }

    public double getY() {
        return y;
    }

    public void setY(double y) {
        this.y = y;
    }

    public double getVelX() {
        return velX;
    }

    public void setVelX(double velX) {
        this.velX = velX;
    }

    public double getVelY() {
        return velY;
    }

    public void setVelY(double velY) {
        this.velY = velY;
    }

    public int getLargura() {
        return largura;
    }

    public void setLargura(int largura) {
        this.largura = largura;
    }

    public int getAltura() {
        return altura;
    }

    public void setAltura(int altura) {
        this.altura = altura;
    }

    public double getDistancia(ObjetoJogo obj) {
        double comp1 = Math.pow(obj.getX() - getX(), 2);
        double comp2 = Math.pow(obj.getY() - getY(), 2);

        // Raiz quadrada é uma operação mais custosa
        // que operações elementares
        return Math.sqrt(comp1 + comp2);
    }
}