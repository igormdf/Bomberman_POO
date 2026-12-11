package com.bomberman.entidades;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.*;

public class InimigoPerseguidor extends Inimigo {
    private final Map<String, BufferedImage[]> animacoes = new HashMap<>();
    private final Map<String, Integer> alturaMax = new HashMap<>();
    private String direcaoAtual = "idle";
    private int frameAtual = 0;
    private long ultimaTroca = 0;

    private List<Integer> direcoesDisponiveis;

    public InimigoPerseguidor(double x, double y, double velX, double velY, int largura, int altura) {
        super(x, y, velX, velY, largura, altura, 1, 3.0, 150);
        this.direcoesDisponiveis = new ArrayList<>(Arrays.asList(CIMA, BAIXO, ESQUERDA, DIREITA));
        carregarSpritesInimigoPerseguidor();
    }


    private void carregarSpritesInimigoPerseguidor() {
        try {
            var json = getClass().getResourceAsStream("/persistencia/moveInimigoPerseguidor.json");

            Map<String, List<Jogador.FrameInfo>> dados = new ObjectMapper()
                    .readValue(json, new TypeReference<>() {});

            BufferedImage spritesheet = ImageIO.read(
                    getClass().getResource("/imagens/fantasma.png"));

            for (String direcao : dados.keySet()) {
                List<Jogador.FrameInfo> frames = dados.get(direcao);

                BufferedImage[] imagens = new BufferedImage[frames.size()];
                int maiorAltura = 0;

                for (int i = 0; i < frames.size(); i++) {
                    var frame = frames.get(i);

                    imagens[i] = spritesheet.getSubimage(
                            frame.x, frame.y, frame.w, frame.h);

                    maiorAltura = Math.max(maiorAltura, frame.h);
                }

                animacoes.put(direcao, imagens);
                alturaMax.put(direcao, maiorAltura);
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

    private void aplicarSprite(int dir) {
        switch (dir) {
            case CIMA     -> andarCima();
            case BAIXO    -> andarBaixo();
            case ESQUERDA -> andarEsquerda();
            case DIREITA  -> andarDireita();
            default       -> parar();
        }
    }

    public void setDirecoesDisponiveis(List<Integer> direcoesDisponiveis) {
        if (direcoesDisponiveis != null && !direcoesDisponiveis.isEmpty()) {
            this.direcoesDisponiveis = new ArrayList<>(direcoesDisponiveis);
        }
    }

    @Override
    protected int escolherDirecao(Jogador alvo) {
        if (direcoesDisponiveis == null || direcoesDisponiveis.isEmpty()) {
            parar();
            return NAO_COLIDE;
        }
        if (alvo == null) {
            int dir = direcoesDisponiveis.get(random.nextInt(direcoesDisponiveis.size()));
            aplicarSprite(dir);
            return dir;
        }
        int melhorDirecao = direcoesDisponiveis.get(0);
        double menorDistancia = Double.MAX_VALUE;

        for (int dir : direcoesDisponiveis) {
            double proxX = getX() + deltaX(dir) * velocidade;
            double proxY = getY() + deltaY(dir) * velocidade;

            double distanciaManhattan = Math.abs(proxX - alvo.getX()) + Math.abs(proxY - alvo.getY());
            if (distanciaManhattan < menorDistancia) {
                menorDistancia = distanciaManhattan;
                melhorDirecao = dir;
            }
        }

        aplicarSprite(melhorDirecao);
        return melhorDirecao;
    }


    @Override
    public void desenhar(Graphics2D g) {
        BufferedImage[] frames = animacoes.get(direcaoAtual);

        if (frames == null || frames.length == 0) {
            g.setColor(Color.MAGENTA);
            g.fillRect((int) getX(), (int) getY(), getLargura(), getAltura());
            return;
        }

        BufferedImage img = frames[frameAtual % frames.length];

        double escala = (double) getAltura() / alturaMax.get(direcaoAtual);

        int largura = (int) (img.getWidth() * escala);
        int altura = (int) (img.getHeight() * escala);

        int x = (int) getX() + (getLargura() - largura) / 2;
        int y = (int) getY() + getAltura() - altura;

        g.drawImage(img, x, y, largura, altura, null);
    }

    @Override
    public void atualizar() {

    }
}