package com.bomberman.entidades;

import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

import javax.imageio.ImageIO;

import com.bomberman.base.ObjetoJogo;
import com.bomberman.mapa.Bloco;
import com.bomberman.telas.Hud;

public class Bomba extends ObjetoJogo {

    private static final BufferedImage[] QUADROS = carregarQuadros("/imagens/bomba_spritesheet.png");
    private static final int ticksPavio = 180;     
    private static final int ticksExplosao = 36;  

    private final int linha;
    private final int coluna;
    private final int alcance;

    private int ticks = 0;
    private boolean explosaoTratada = false;
    private List<Point> celulasFogo = new ArrayList<>();

    public Bomba(int linha, int coluna, int alcance) {
        super(coluna * Bloco.TAMANHO, linha * Bloco.TAMANHO, 0, 0, Bloco.TAMANHO, Bloco.TAMANHO);
        this.linha = linha;
        this.coluna = coluna;
        this.alcance = alcance;
    }

    @Override
    public void atualizar() {
        ticks++;
    }

    public boolean explodiu()  { return ticks >= ticksPavio; }
    public boolean terminou()  { return ticks >= ticksPavio + ticksExplosao; }

    public void detonar() {
        if (!explodiu()) {
            ticks = ticksPavio;
        }
    }

    private int quadroAtual() {
        if (!explodiu()) {
            return ticks * 11 / ticksPavio;                 
        }
        int t = Math.min(ticks - ticksPavio, ticksExplosao - 1);
        return 11 + t * 6 / ticksExplosao;           
    }

    @Override
    public void desenhar(Graphics2D g) {
        if (QUADROS == null || terminou()) return;
        BufferedImage quadro = QUADROS[quadroAtual()];

        if (!explodiu() || celulasFogo.isEmpty()) {
            g.drawImage(quadro, (int) getX(), (int) getY(), getLargura(), getAltura(), null);
            return;
        }
        for (Point c : celulasFogo) {
            g.drawImage(quadro, c.x * Bloco.TAMANHO, (c.y * Bloco.TAMANHO) + Hud.espacoHud, Bloco.TAMANHO, Bloco.TAMANHO, null);
        }
    }

    public int getLinha() { return linha; }
    public int getColuna() { return coluna; }
    public int getAlcance() { return alcance; }

    public boolean isExplosaoTratada() { return explosaoTratada; }
    public void setExplosaoTratada(boolean explosaoTratada) { this.explosaoTratada = explosaoTratada; }

    public List<Point> getCelulasFogo() { return celulasFogo; }
    public void setCelulasFogo(List<Point> celulasFogo) { this.celulasFogo = celulasFogo; }

    private static BufferedImage[] carregarQuadros(String caminho) {
        try {
            BufferedImage folha = ImageIO.read(Bomba.class.getResource(caminho));
            int tamanho = folha.getHeight();
            BufferedImage[] q = new BufferedImage[folha.getWidth() / tamanho];
            for (int i = 0; i < q.length; i++) {
                q[i] = folha.getSubimage(i * tamanho, 0, tamanho, tamanho);
            }
            return q;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
