package com.bomberman.entidades;

import java.awt.Color; 
import java.awt.Graphics2D;
import java.util.ArrayList; 
import java.util.List; 
import java.util.Random;

import com.bomberman.base.Atualizavel;
import com.bomberman.base.Hitbox;
import com.bomberman.base.ObjetoJogo;

public abstract class Inimigo extends ObjetoJogo implements Hitbox, Atualizavel {
    public static final int NAO_COLIDE = 0;
    public static final int CIMA = 1; 
    public static final int BAIXO = 2;
    public static final int ESQUERDA = 3; 
    public static final int DIREITA = 4;

    protected int vida;
    protected double velocidade;
    protected int pontos; 
    protected int direcaoAtual;
    protected final Random random = new Random ();

    public Inimigo(double x, double y, double velX, double velY, int largura, int altura, int vida, double velocidade, int pontos){
        super(x, y, 0, 0, largura, altura);
        this.vida = vida;
        this.velocidade = velocidade;
        this.pontos = pontos;
        this.direcaoAtual = DIREITA;
    }

    protected abstract int escolherDirecao(Jogador alvo);

    @Override 
    public void atualizar() {
        if (direcaoAtual == NAO_COLIDE) {
            direcaoAtual = escolherDirecao(null);
        }
        double novoX = getX() + deltaX(direcaoAtual) * velocidade;
        double novoY = getY() + deltaY(direcaoAtual) * velocidade; 
        setX(novoX);
        setY(novoY);
    }
    
    @Override
    public void desenhar(Graphics2D g) {
        g.setColor(Color.RED);
        g.fillRect((int) getX(), (int) getY(), getLargura(), getAltura());
    }

    public void definirNovaDirecao(Jogador alvo, List<Integer> direcoesLivres){
        if (direcoesLivres == null || direcoesLivres.isEmpty()){
            this.direcaoAtual = NAO_COLIDE;
            return;
        }
        this.direcaoAtual = escolherDirecao(alvo);
    }

    protected int deltaX(int direcao){
        return switch (direcao) {
            case ESQUERDA -> -1;
            case DIREITA -> 1;
            default -> 0;
        };
    }

    protected int deltaY(int direcao){
        return switch (direcao) {
            case CIMA -> -1;
            case BAIXO -> 1;
            default -> 0;
        };
    }

    public int getVida(){
        return vida;
    }
    public void setVida(int vida){
        this.vida = vida;
    }
    public double getVelocidade() {
        return velocidade;
    }
    public int getPontos() {
        return pontos;
    }
    public int getDirecaoAtual(){
        return direcaoAtual;
    }
    public void setDirecaoAtual(int direcaoAtual) {
        this.direcaoAtual = direcaoAtual;
    }
}