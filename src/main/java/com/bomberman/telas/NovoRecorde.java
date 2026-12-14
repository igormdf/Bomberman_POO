package com.bomberman.telas;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;

import com.bomberman.mapa.Mapa;


public class NovoRecorde {

    public static final int MAX_LETRAS = 12;

    private static final int FRAMES_PISCAR = 30;

    private final StringBuilder nome = new StringBuilder();
    private int pontos;
    private int posicao;
    private int frames;

    public void iniciar(int pontos, int posicao) {
        this.pontos = pontos;
        this.posicao = posicao;
        nome.setLength(0);
        frames = 0;
    }

    public void atualizar() {
        frames++;
    }

    public void digitar(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_BACK_SPACE) {
            if (nome.length() > 0) {
                nome.deleteCharAt(nome.length() - 1);
            }
            return;
        }
        char c = e.getKeyChar();
        boolean valido = c != KeyEvent.CHAR_UNDEFINED && (Character.isLetterOrDigit(c) || c == ' ');
        if (valido && nome.length() < MAX_LETRAS && !(c == ' ' && nome.length() == 0)) {
            nome.append(c);
        }
    }

    public String getNome() {
        return nome.toString();
    }

    public void desenhar(Graphics2D g) {
        int largura = Mapa.LARGURA;
        int altura = Mapa.ALTURA + Hud.espacoHud;
        int centroX = largura / 2;

        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g.setPaint(new GradientPaint(0, altura / 2 - 160, Color.BLACK, 0, altura, new Color(0x5A4500)));
        g.fillRect(0, 0, largura, altura);

        g.setFont(new Font("Arial", Font.BOLD, 50));
        desenharTexto(g, "NOVO RECORDE!", centroX, altura / 2 - 140, new Color(0xFFE500), Color.BLACK);

        g.setFont(new Font("Arial", Font.BOLD, 22));
        desenharTexto(g, "Pontos: " + pontos + "  -  " + posicao + "º lugar",
                centroX, altura / 2 - 80, Color.WHITE, Color.BLACK);

        g.setFont(new Font("Arial", Font.BOLD, 20));
        desenharTexto(g, "Digite seu nome:", centroX, altura / 2 - 20, Color.WHITE, Color.BLACK);

        int caixaLargura = 360;
        int caixaAltura = 56;
        int caixaX = centroX - caixaLargura / 2;
        int caixaY = altura / 2;
        g.setColor(new Color(0, 0, 0, 170));
        g.fillRect(caixaX, caixaY, caixaLargura, caixaAltura);
        g.setColor(new Color(0xFFE500));
        g.setStroke(new BasicStroke(3));
        g.drawRect(caixaX, caixaY, caixaLargura, caixaAltura);

        boolean cursorAceso = (frames / FRAMES_PISCAR) % 2 == 0;
        String texto = nome + (cursorAceso && nome.length() < MAX_LETRAS ? "_" : " ");
        g.setFont(new Font("Monospaced", Font.BOLD, 30));
        desenharTexto(g, texto, centroX, caixaY + 38, Color.WHITE, Color.BLACK);

        g.setFont(new Font("Arial", Font.BOLD, 15));
        desenharTexto(g, "(Pressione ENTER para confirmar)",
                centroX, caixaY + caixaAltura + 50, Color.GREEN, Color.BLACK);
    }

    private void desenharTexto(Graphics2D g, String texto, int centroX, int y, Color cor, Color corContorno) {
        FontMetrics fm = g.getFontMetrics();
        int x = centroX - fm.stringWidth(texto) / 2;

        g.setColor(corContorno);
        for (int i = -2; i <= 2; i++) {
            for (int j = -2; j <= 2; j++) {
                g.drawString(texto, x + i, y + j);
            }
        }
        g.setColor(cor);
        g.drawString(texto, x, y);
    }
}
