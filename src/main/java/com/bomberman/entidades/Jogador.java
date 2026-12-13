package com.bomberman.entidades;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.imageio.ImageIO;

import com.bomberman.base.Atualizavel;
import com.bomberman.base.Hitbox;
import com.bomberman.base.ObjetoJogo;
import com.bomberman.mapa.Bloco;
import com.bomberman.mapa.Mapa;
import com.bomberman.telas.Hud;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

public class Jogador extends ObjetoJogo implements Hitbox, Atualizavel {

    public static final int NAO_COLIDE = 0;
    public static final int CIMA = 1;
    public static final int BAIXO = 2;
    public static final int ESQUERDA = 3;
    public static final int DIREITA = 4;

    public static class FrameInfo {
        public int x, y, w, h;
    }

    private BufferedImage perfil;
    private final Map<String, BufferedImage[]> animacoes = new HashMap<>();
    private final Map<String, Integer> alturaMax = new HashMap<>();
    private String direcaoAtual = "idle";
    private int frameAtual = 0;
    private long ultimaTroca = 0;


    public static final int FRAMES_INVENCIVEL_APOS_DANO = 120;
    private static final int FRAMES_POR_PISCADA = 6;

    private int vida = 3;
    private int framesInvencivel = 0;
    private int maxbombas = 2;
    private int bombasAtivadas = 0;
    private int alcanceBomba = 1;
    private int pontos;
    private static final int MARGEM_CONTATO = 8;

    public Jogador(double x, double y, double velX, double velY, int largura, int altura) {
        super(x, y, velX, velY, largura, altura);
        carregarSprites();
    }

    private void carregarSprites() {
        try (var arquivoJson = getClass().getResourceAsStream("/persistencia/move.json")) {

            Map<String, List<FrameInfo>> animacoesJson = new ObjectMapper()
                    .readValue(arquivoJson, new TypeReference<>() {});

            BufferedImage spritesheet = ImageIO.read(
                    getClass().getResource("/imagens/spritesMovimentacao.png"));

            perfil = spritesheet.getSubimage( 129, 99, 114, 175 );

            for (var animacao : animacoesJson.entrySet()) {
                List<FrameInfo> listaFrames = animacao.getValue();
                BufferedImage[] imagensFrames = new BufferedImage[listaFrames.size()];
                int maiorAltura = 0;

                for (int i = 0; i < listaFrames.size(); i++) {
                    FrameInfo frame = listaFrames.get(i);

                    imagensFrames[i] = spritesheet.getSubimage(
                            frame.x, frame.y, frame.w, frame.h);

                    maiorAltura = Math.max(maiorAltura, frame.h);
                }

                animacoes.put(animacao.getKey(), imagensFrames);
                alturaMax.put(animacao.getKey(), maiorAltura);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void andarEsquerda() { mudarDirecao("esquerda"); }
    public void andarDireita()  { mudarDirecao("direita"); }
    public void andarCima()     { mudarDirecao("cima"); }
    public void andarBaixo()    { mudarDirecao("baixo"); }
    public void parar()         { mudarDirecao("idle"); }

    private void mudarDirecao(String nova) {
        if (!nova.equals(direcaoAtual)) {
            direcaoAtual = nova;
            frameAtual = 0;
            ultimaTroca = System.currentTimeMillis();
        }
    }

    @Override
    public void desenhar(Graphics2D g) {
        if (isInvencivel() && (framesInvencivel / FRAMES_POR_PISCADA) % 2 == 1) {
            return;
        }

        BufferedImage[] frames = animacoes.get(direcaoAtual);

        if (frames != null && frames.length > 0) {
            BufferedImage img = frames[frameAtual % frames.length];

        
            double escala = (double) getAltura() / alturaMax.get(direcaoAtual);
            int w = (int) Math.round(img.getWidth() * escala);
            int h = (int) Math.round(img.getHeight() * escala);

            int dx = (int) getX() + (getLargura() - w) / 2;  
            int dy = (int) getY() + getAltura() - h;         
            g.drawImage(img, dx, dy, w, h, null);
        } else {
            g.setColor(Color.BLACK);
            g.fillRect((int) getX(), (int) getY(), getLargura(), getAltura());
        }
    }

    @Override
    public void atualizar() {
        if (framesInvencivel > 0) {
            framesInvencivel--;
        }

        long agora = System.currentTimeMillis();

        if (!direcaoAtual.equals("idle") && agora - ultimaTroca > 120) {
            BufferedImage[] frames = animacoes.get(direcaoAtual);
            if (frames != null && frames.length > 0) {
                frameAtual = (frameAtual + 1) % frames.length;
            }
            ultimaTroca = agora;
        }
    }

     public boolean colidir(double xAfrente, double yAfrente, Mapa mapa) {
        Bloco b = null;
        for (int l = 0; l < Mapa.LINHAS; l++) {
            for (int c = 0; c < Mapa.COLUNAS; c++) {
                b = mapa.getBloco(l, c);
                if (b != null
                        && xAfrente < b.getX() + b.getLargura()
                        && xAfrente + getLargura() > b.getX()
                        && yAfrente < b.getY() + b.getAltura()
                        && yAfrente + getAltura() > b.getY() ) {
                    return true;
                }
            }
        }
        return false;
    }
    public int getLinha() {
        return (int) ((getY() - Hud.espacoHud) + getAltura() / 2.0) / Bloco.TAMANHO;
    }

    public int getColuna() {
        return (int) (getX() + getLargura() / 2.0) / Bloco.TAMANHO;
    }

    public Bomba colocarBomba() {
        bombasAtivadas++;
        return new Bomba(getLinha(), getColuna(), this);
    }


    public void bombaTerminou() {
        if (bombasAtivadas > 0) {
            bombasAtivadas--;
        }
    }
  
    public boolean levarDano() {
        if (isInvencivel() || vida <= 0) {
            return false;
        }
        vida--;
        framesInvencivel = FRAMES_INVENCIVEL_APOS_DANO;
        return true;
    }

    public boolean isInvencivel() { return framesInvencivel > 0; }

    public void ganharPontos(int quantidade) {
        pontos += quantidade;
    }

    public int getVida() { return vida; }
    public void setVida(int vida) { this.vida = vida; }

    public int getMaxbombas() { return maxbombas; }
    public void setMaxbombas(int maxbombas) { this.maxbombas = maxbombas; }

    public int getBombasAtivadas() { return bombasAtivadas; }
    public void setBombasAtivadas(int bombasAtivadas) { this.bombasAtivadas = bombasAtivadas; }

    public int getAlcanceBomba() { return alcanceBomba; }
    public void setAlcanceBomba(int alcanceBomba) { this.alcanceBomba = alcanceBomba; }

    public int getPontos() { return pontos; }
    public void setPontos(int pontos) { this.pontos = pontos; }

    @Override
    public double getDistancia(ObjetoJogo obj) { return super.getDistancia(obj); }

    @Override
    public void setVelY(double velY) { super.setVelY(velY); }

    @Override
    public double getVelY() { return super.getVelY(); }

    @Override
    public void setVelX(double velX) { super.setVelX(velX); }

    @Override
    public double getVelX() { return super.getVelX(); }

    @Override
    public void setY(double y) { super.setY(y); }

    @Override
    public double getY() { return super.getY(); }

    @Override
    public void setX(double x) { super.setX(x); }

    @Override
    public double getX() { return super.getX(); }

    public BufferedImage getPerfil() {
            return perfil;
    }


    public boolean encosta(Hitbox outro) {
        double esquerda = getX() + MARGEM_CONTATO;
        double topo = getY() + MARGEM_CONTATO;
        double direita = getX() + getLargura() - MARGEM_CONTATO;
        double base = getY() + getAltura() - MARGEM_CONTATO;

        return outro != null
                && esquerda < outro.getX() + outro.getLargura()
                && direita > outro.getX()
                && topo < outro.getY() + outro.getAltura()
                && base > outro.getY();
    }

    public boolean coleta(double xAfrente, double yAfrente, Item i) {
        if (i != null
                && xAfrente < i.getX() + i.getLargura()
                && xAfrente + getLargura() > i.getX()
                && yAfrente < i.getY() + i.getAltura()
                && yAfrente + getAltura() > i.getY() ) {
            return true;
        }

        return false;
    }
}