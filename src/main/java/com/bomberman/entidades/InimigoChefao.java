package com.bomberman.entidades;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class InimigoChefao extends Inimigo {

    private final Map<String, BufferedImage[]> animacoes = new HashMap<>();
    private final Map<String, Integer> alturaMax = new HashMap<>();
    private String estadoAnimacao = "idle";
    private int frameAtual = 0;
    private int contadorFrames = 0;

    private boolean invencivel = false;
    private int tempoInvencibilidade = 0;
    private int contadorAtaqueCruz = 0;
    private boolean ataqueCruzPendente = false;
    private int alcanceCruzEmBlocos = 3;

    private final int vidaMaxima;
    private static final int DURACAO_INVENCIBILIDADE = 60;
    private static final int INTERVALO_ATAQUE_CRUZ = 180;
    private static final int VELOCIDADE_ANIMACAO = 8;

    public InimigoChefao(double x, double y, double velX, double velY, int largura, int altura) {
        super(x, y, velX, velY, largura, altura, 8, 0.0, 1500);
        this.vidaMaxima = getVida();
        this.direcaoAtual = NAO_COLIDE;
        carregarSpritesChefao();
    }

    private void carregarSpritesChefao() {
        try {
            var jsonStream = getClass().getResourceAsStream("/persistencia/moveInimigoChefao.json");
            var imgUrl = getClass().getResource("/imagens/chefao.png");

            if (jsonStream == null || imgUrl == null) {
                return;
            }

            Map<String, List<Jogador.FrameInfo>> dados = new ObjectMapper()
                    .readValue(jsonStream, new TypeReference<>() {});

            BufferedImage spritesheet = ImageIO.read(imgUrl);

            for (String estado : dados.keySet()) {
                List<Jogador.FrameInfo> frames = dados.get(estado);
                BufferedImage[] imagens = new BufferedImage[frames.size()];
                int maiorAltura = 0;

                for (int i = 0; i < frames.size(); i++) {
                    var frame = frames.get(i);
                    imagens[i] = spritesheet.getSubimage(frame.x, frame.y, frame.w, frame.h);
                    maiorAltura = Math.max(maiorAltura, frame.h);
                }

                animacoes.put(estado, imagens);
                alturaMax.put(estado, maiorAltura);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public int getAlcanceCruzEmBlocos() {
        return alcanceCruzEmBlocos;
    }

    public void setAlcanceCruzEmBlocos(int alcanceCruzEmBlocos) {
        if (alcanceCruzEmBlocos > 0) {
            this.alcanceCruzEmBlocos = alcanceCruzEmBlocos;
        }
    }

    public boolean isInvencivel() {
        return invencivel;
    }

    public boolean isAtaqueCruzPendente() {
        return ataqueCruzPendente;
    }

    public void consumirAtaqueCruz() {
        this.ataqueCruzPendente = false;
        this.estadoAnimacao = "idle";
        this.frameAtual = 0;
    }

    public void receberDano() {
        if (invencivel || vida <= 0) {
            return;
        }
        this.vida = Math.max(0, this.vida - 1);
        this.invencivel = true;
        this.tempoInvencibilidade = DURACAO_INVENCIBILIDADE;
    }

    public List<Point> calcularPontosCruz(int tamanhoBloco) {
        List<Point> pontos = new ArrayList<>();
        if (tamanhoBloco <= 0) {
            return pontos;
        }

        int centroX = (int) (getX() + getLargura() / 2.0);
        int centroY = (int) (getY() + getAltura() / 2.0);

        pontos.add(new Point(centroX, centroY));

        for (int passo = 1; passo <= alcanceCruzEmBlocos; passo++) {
            int deslocamento = passo * tamanhoBloco;
            pontos.add(new Point(centroX, centroY - deslocamento));
            pontos.add(new Point(centroX, centroY + deslocamento));
            pontos.add(new Point(centroX - deslocamento, centroY));
            pontos.add(new Point(centroX + deslocamento, centroY));
        }

        return pontos;
    }

    @Override
    protected int escolherDirecao(Jogador alvo) {
        return NAO_COLIDE;
    }

    @Override
    public void atualizar() {
        if (vida <= 0) {
            return;
        }

        if (invencivel) {
            tempoInvencibilidade--;
            if (tempoInvencibilidade <= 0) {
                invencivel = false;
                tempoInvencibilidade = 0;
            }
        }

        contadorAtaqueCruz++;
        if (contadorAtaqueCruz >= INTERVALO_ATAQUE_CRUZ - 30) {
            estadoAnimacao = "preparando";
        }

        if (contadorAtaqueCruz >= INTERVALO_ATAQUE_CRUZ) {
            contadorAtaqueCruz = 0;
            ataqueCruzPendente = true;
            estadoAnimacao = "atacando";
            frameAtual = 0;
        }

        contadorFrames++;
        if (contadorFrames >= VELOCIDADE_ANIMACAO) {
            contadorFrames = 0;
            frameAtual++;
        }

        this.direcaoAtual = NAO_COLIDE;
        super.atualizar();
    }

    @Override
    public void desenhar(Graphics2D g) {
        if (vida <= 0) {
            return;
        }

        BufferedImage[] frames = animacoes.get(estadoAnimacao);
        if (frames == null || frames.length == 0) {
            frames = animacoes.get("idle");
        }

        if (frames == null || frames.length == 0) {
            g.setColor(invencivel && (tempoInvencibilidade / 4) % 2 == 0 ? Color.WHITE : Color.RED);
            g.fillRect((int) getX(), (int) getY(), getLargura(), getAltura());
            desenharBarraVida(g);
            return;
        }

        if (invencivel && (tempoInvencibilidade / 4) % 2 == 0) {
            desenharBarraVida(g);
            return;
        }

        BufferedImage img = frames[frameAtual % frames.length];
        Integer maxH = alturaMax.get(estadoAnimacao);
        if (maxH == null || maxH <= 0) {
            maxH = img.getHeight();
        }

        double escala = (double) getAltura() / maxH;
        int larguraImg = (int) (img.getWidth() * escala);
        int alturaImg = (int) (img.getHeight() * escala);

        int drawX = (int) getX() + (getLargura() - larguraImg) / 2;
        int drawY = (int) getY() + getAltura() - alturaImg;

        g.drawImage(img, drawX, drawY, larguraImg, alturaImg, null);
        desenharBarraVida(g);
    }

    private void desenharBarraVida(Graphics2D g) {
        int larguraBarra = (int) (((double) vida / vidaMaxima) * getLargura());
        g.setColor(Color.DARK_GRAY);
        g.fillRect((int) getX(), (int) getY() - 10, getLargura(), 6);
        g.setColor(Color.GREEN);
        g.fillRect((int) getX(), (int) getY() - 10, Math.max(0, larguraBarra), 6);
    }
}