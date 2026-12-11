package com.bomberman.entidades;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import javax.imageio.ImageIO;

import com.bomberman.base.ObjetoJogo;
import com.bomberman.mapa.Bloco;


public class Bomba extends ObjetoJogo {

    private static final BufferedImage[] QUADROS = carregarQuadros("/imagens/bomba_spritesheet.png");
    private static final int ticksPavio = 120;

    private final int linha;
    private final int coluna;
    private final int alcance;

    // numera as bombas na ordem em que foram colocadas (usado para desenhar
    // as explosões sobrepostas sempre na mesma ordem)
    private static int proximaOrdem = 0;
    private final int ordem = proximaOrdem++;

    private int ticks = 0;

    public Bomba(int linha, int coluna, Jogador jogador) {
        super(coluna * Bloco.TAMANHO, linha * Bloco.TAMANHO, 0, 0, Bloco.TAMANHO, Bloco.TAMANHO);
        this.linha = linha;
        this.coluna = coluna;
        this.alcance = jogador.getAlcanceBomba();
    }

    @Override
    public void atualizar() {
        ticks++;
    }

    public boolean explodiu()  { return ticks >= ticksPavio; }


    public int framesDesdeQueExplodiu() { return Math.max(0, ticks - ticksPavio); }

    public void detonarAgora() {
        if (!explodiu()) {
            ticks = ticksPavio;
        }
    }

    private int quadroAtual() {
        return Math.min(ticks, ticksPavio - 1) * 11 / ticksPavio;
    }

    @Override
    public void desenhar(Graphics2D g) {
        if (QUADROS == null || explodiu()) return;
        g.drawImage(QUADROS[quadroAtual()], (int) getX(), (int) getY(), getLargura(), getAltura(), null);
    }

   
    static BufferedImage quadro(int indice) {
        if (QUADROS == null || indice < 0 || indice >= QUADROS.length) {
            return null;
        }
        return QUADROS[indice];
    }

    public int getLinha() { return linha; }
    public int getColuna() { return coluna; }
    public int getAlcance() { return alcance; }
    public int getOrdem() { return ordem; }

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
