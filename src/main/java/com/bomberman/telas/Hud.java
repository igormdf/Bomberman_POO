package com.bomberman.telas;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import com.bomberman.entidades.ItemTemporizado;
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
        int jogadorBombas = jogador.getMaxbombas() - jogador.getBombasAtivadas();

        if (ticks % 60 == 0 && segundos > 0) {
            segundos--;
            if (segundos % 60 == 0 && minutos > 0) {
                minutos--;
                segundos = 59;
            }
        }
        //Fundo do Hud
        g.setColor(new Color(0x000102));
        g.fillRect(0, 0, Mapa.LARGURA, Hud.espacoHud);

        //Fonte
        g.setFont(new Font("Arial", Font.BOLD, 15));

        //Desenhando cronometro e contador de pontos
        g.setColor(Color.YELLOW);
        g.drawString("Pontuação: " + jogadorPontos,10, 20);
        g.drawString(String.format("Tempo: %02d:%02d", minutos, segundos), 145, 20);

        //Desenhando contador de vidas e perfil do jogador
        g.drawString("Vidas: " + jogadorVida + "X", 90, 50);
        g.drawString("Bombas disp. : "+  jogadorBombas, 165, 50);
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
        g.setStroke(new BasicStroke(2));
    }

    private List<ItemTemporizado> verificacaoPowerUptela(List<ItemTemporizado> powerUps) {
        List<ItemTemporizado> naTela = new ArrayList<>();
        for (ItemTemporizado ativo : powerUps) {
            boolean existeClassPowerUp = false;
            for (int i = 0; i < naTela.size(); i++) {
                ItemTemporizado jaNaTela = naTela.get(i);
                if (ativo.getClass() == jaNaTela.getClass()) {
                    existeClassPowerUp = true;
                    break;
                }
            }
            if (!existeClassPowerUp) {
                naTela.add(ativo);
            }
        }
        return naTela;
    }

    public void exibirPowerups(List<ItemTemporizado> powerUps, Graphics2D g) {
        
        int espaçamento = 50;
        int tamanhoIcone = 32;
        int x = 300;   // onde começa a área de power-ups no HUD
        int y = 8; // o tempo restante fica embaixo do ícone (HUD tem 64 px)
                

        Font fonteAnterior = g.getFont();
        Color corAnterior = g.getColor();
        g.setFont(new Font("Arial", Font.BOLD, 12));

        Iterator<ItemTemporizado> it = verificacaoPowerUptela(powerUps).iterator();
        while (it.hasNext()) {
            ItemTemporizado item = it.next();
            if (x + tamanhoIcone > Mapa.LARGURA - 10) break; // não sai do HUD

            // ícone (ou quadrado cinza se não tiver imagem)
            BufferedImage icone = item.exibirNoHud();
            if (icone != null) {
                g.drawImage(icone, x, y, tamanhoIcone, tamanhoIcone, null);
            }
            g.setColor(Color.WHITE);
            g.drawRect(x - 1, y - 1, tamanhoIcone + 1, tamanhoIcone + 1);

            // tempo restante centralizado embaixo do ícone
            String tempo = item.getFramesRestantes() / 60 + "s";
            int larguraTexto = g.getFontMetrics().stringWidth(tempo);
            g.setColor(Color.YELLOW);
            g.drawString(tempo, x + (tamanhoIcone - larguraTexto) / 2, y + tamanhoIcone + 14);

            x += espaçamento;
        }
    

        g.setFont(fonteAnterior);
        g.setColor(corAnterior);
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