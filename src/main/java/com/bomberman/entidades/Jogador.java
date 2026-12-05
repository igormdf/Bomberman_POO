package com.bomberman.entidades;

import java.awt.Color;
import java.awt.Graphics2D;

import com.bomberman.base.Atualizavel;
import com.bomberman.base.Hitbox;
import com.bomberman.base.ObjetoJogo;
import com.bomberman.mapa.Bloco;

public class Jogador extends ObjetoJogo implements Hitbox, Atualizavel {

    public static final int NAO_COLIDE = 0;
    public static final int CIMA = 1;
    public static final int BAIXO = 2;
    public static final int ESQUERDA = 3;
    public static final int DIREITA = 4;


    private int vida = 1;
    private int maxbombas = 1;
    private int bombasAtivadas = 0;
    private double alcanceBomba = 1; 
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

    public boolean colide(ObjetoJogo obj) {

        return getY() + getAltura() > obj.getY() &&
                getY() < obj.getY() + obj.getAltura() &&
                getX() < obj.getX() + obj.getLargura() &&
                getX() + getLargura() > obj.getX();
    }
    public int getLinha() {
        return (int) (getY() + getAltura() / 2.0) / Bloco.TAMANHO;
    }

    public int getColuna() {
        return (int) (getX() + getLargura() / 2.0) / Bloco.TAMANHO;
    }

    public Bomba colocarBomba() {
        bombasAtivadas++; 
        return new Bomba(getLinha(), getColuna(), (int) alcanceBomba);
    }


    public void bombaTerminou() {
        if (bombasAtivadas > 0) {
            bombasAtivadas--;
        }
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
