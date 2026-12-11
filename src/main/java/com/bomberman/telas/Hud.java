package com.bomberman.telas;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import com.bomberman.entidades.Jogador;
import com.bomberman.mapa.Mapa;

public class Hud {

    int segundos = 59;
    int minutos = 4;
    public static final int espacoHud = 64;
    private BufferedImage perfil;

    public Hud() {

    }
    public void deseharEstatisticas(Graphics2D g, int ticks, Jogador jogador) {

        perfil = jogador.getPerfil();
        int jogadorPontos = jogador.getPontos();
        int jogadorVida = jogador.getVida();

        if (ticks % 60 == 0 && segundos > 0) {
            segundos--;
            if (segundos % 60 == 0 && minutos > 0) {
                minutos--;
                segundos = 59;
            }
        }
        //Fundo do Hud
        g.setColor(new Color(0x0D1A23));
        g.fillRect(0, 0, Mapa.LARGURA, Hud.espacoHud);

        //Fonte
        g.setFont(new Font("Arial", Font.BOLD, 15));

        //Desenhando cronometro e contador de pontos
        g.setColor(Color.YELLOW);
        g.drawString("Pontuação: " + jogadorPontos,10, 20);
        g.drawString(String.format("Tempo: %02d:%02d", minutos, segundos), 130, 20);

        //Desenhando contador de vidas e perfil do jogador
        g.drawString("Vidas: " + jogadorVida + "X", 90, 50);
        g.drawString("Perfil: ", 10, 50);

        //Desenhando a imagem do perfil do jogador
        g.drawImage(perfil, 60, 25, 20, 30, null);
        g.setColor(Color.WHITE);
        g.drawRect(59,24,22,32);

        //Contorno do Hud
        g.setStroke(new BasicStroke(3));
        g.setColor(Color.YELLOW);
        g.drawRect(0,1, Mapa.LARGURA - 2,Hud.espacoHud - 2);

         //Contorno do mapa
        g.setColor(Color.BLACK);
        g.setStroke(new BasicStroke(10));
        g.drawRect(0, Hud.espacoHud + 3, Mapa.LARGURA - 5, Mapa.ALTURA - 5);
    }
    public boolean tempoEsgotado() {
        if (minutos <= 0 && segundos <= 0) {
            return true;
        } return false;
    }
    public void resetTempo() {
        segundos = 59;
        minutos = 4;
    }
}