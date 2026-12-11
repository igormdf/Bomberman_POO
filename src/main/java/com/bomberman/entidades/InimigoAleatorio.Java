package com.bomberman.entidades;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.*;

public class InimigoAleatorio extends Inimigo {
    private List<Integer> direcoesDisponiveis;
    private final Map<String, BufferedImage[]> animacoes = new HashMap<>();
    private final Map<String, Integer> alturaMax = new HashMap<>();
    private String direcaoAtual = "idle";
    private int frameAtual = 0;
    private long ultimaTroca = 0;

    public InimigoAleatorio(double x, double y, double velX, double velY, int largura, int altura) {
        super(x, y, velX, velY, largura, altura, 1, 6.0, 100);
        this.direcoesDisponiveis = new ArrayList<>(Arrays.asList(CIMA,BAIXO,ESQUERDA, DIREITA));
        carregarSpritesInimigoPerseguidor();
    }

    public void setDirecoesDisponiveis(List<Integer> direcoesDisponiveis){
        if (direcoesDisponiveis != null && !direcoesDisponiveis.isEmpty()){
            this.direcoesDisponiveis = new ArrayList<>(direcoesDisponiveis);
        }
    }

    private void carregarSpritesInimigoPerseguidor() {
        try {
            var json = getClass().getResourceAsStream("/persistencia/moveInimigoAleatorio.json");

            Map<String, List<Jogador.FrameInfo>> dados = new ObjectMapper()
                    .readValue(json, new TypeReference<>() {});

            BufferedImage spritesheet = ImageIO.read(
                    getClass().getResource("/imagens/inimigoAleatorio.png"));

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

    @Override
    protected int escolherDirecao(Jogador alvo) {
        if (direcoesDisponiveis == null || direcoesDisponiveis.isEmpty()) {
            parar();
            return NAO_COLIDE;
        }
        int indice = random.nextInt(direcoesDisponiveis.size());
        int dir = direcoesDisponiveis.get(indice);
        aplicarSprite(dir);
        return dir;
    }

    @Override
    public void desenhar(Graphics2D g) {
        System.out.println("aleatorio em " + getX() + "," + getY() + " dir=" + direcaoAtual
                + " frames=" + animacoes.get(direcaoAtual));
        BufferedImage[] frames = animacoes.get(direcaoAtual);

        if (frames == null || frames.length == 0) {
            g.setColor(Color.MAGENTA);
            g.fillRect((int) getX(), (int) getY(), getLargura(), getAltura());
            return;
        }

        // Avança o frame da animação a cada 150 milissegundos
        long agora = System.currentTimeMillis();
        if (agora - ultimaTroca >= 150) {
            frameAtual = (frameAtual + 1) % frames.length;
            ultimaTroca = agora;
        }

        BufferedImage img = frames[frameAtual];

        double escala = (double) getAltura() / alturaMax.get(direcaoAtual);

        int largura = (int) (img.getWidth() * escala);
        int altura = (int) (img.getHeight() * escala);

        int x = (int) getX() + (getLargura() - largura) / 2;
        int y = (int) getY() + getAltura() - altura;

        g.drawImage(img, x, y, largura, altura, null);
    }
}