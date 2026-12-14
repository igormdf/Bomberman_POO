package com.bomberman.entidades;

import com.bomberman.mapa.Bloco;
import com.bomberman.mapa.Mapa;
import com.bomberman.telas.Hud;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.*;
import java.util.function.ToIntFunction;

public class InimigoPerseguidor extends Inimigo {
    private static final int[] DIRECOES = {CIMA, BAIXO, ESQUERDA, DIREITA};

    private final Map<String, BufferedImage[]> animacoes = new HashMap<>();
    private final Map<String, Integer> alturaMax = new HashMap<>();
    private String animacaoAtual = "idle";
    private int frameAtual = 0;
    private long ultimaTroca = 0;

    private final List<Bomba> bombas;
    private Mapa mapa;
    // célula para onde o fantasma está indo (quando chega nela, é a célula atual)
    private int linhaDestino;
    private int colunaDestino;

    // nó do A*: célula, custo até ela, direção usada para chegar e nó anterior
    private record No(int linha, int coluna, int custo, int direcao, No pai) {}

    public InimigoPerseguidor(double x, double y, double velX, double velY, int largura, int altura, List<Bomba> bombas) {
        super(x, y, velX, velY, largura, altura, 1, 1.5, 150);
        this.bombas = bombas;
        this.linhaDestino = (int) (y / Bloco.TAMANHO);
        this.colunaDestino = (int) (x / Bloco.TAMANHO);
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


    public void andarEsquerda() { mudarAnimacao("esquerda"); }
    public void andarDireita()  { mudarAnimacao("direita"); }
    public void andarCima()     { mudarAnimacao("cima"); }
    public void andarBaixo()    { mudarAnimacao("baixo"); }
    public void parar()         { mudarAnimacao("idle"); }

    private void mudarAnimacao(String nova) {
        if (!nova.equals(animacaoAtual)) {
            animacaoAtual = nova;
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

    // Anda de centro em centro de célula e só escolhe o próximo passo ao chegar
    // no centro de uma. Assim ele nunca fica empurrando um bloco: o caminho já
    // vem planejado só por células livres.
    @Override
    public void atualizar(Mapa mapa, Jogador alvo) {
        this.mapa = mapa;
        if (chegouNoDestino()) {
            direcaoAtual = escolherDirecao(alvo);
            linhaDestino += deltaY(direcaoAtual);
            colunaDestino += deltaX(direcaoAtual);
        } else if (temBomba(linhaDestino, colunaDestino) && !voltar()) {
            return; // espremido entre duas bombas: espera uma explodir
        }
        andarAteDestino();
    }

    // apareceu uma bomba na célula para onde ia: dá meia-volta até a célula de onde
    // saiu e lá planeja outro caminho. Devolve false se atrás também há bomba.
    private boolean voltar() {
        int linhaOrigem = linhaDestino - deltaY(direcaoAtual);
        int colunaOrigem = colunaDestino - deltaX(direcaoAtual);
        if (temBomba(linhaOrigem, colunaOrigem)) {
            return false;
        }
        linhaDestino = linhaOrigem;
        colunaDestino = colunaOrigem;
        direcaoAtual = oposta(direcaoAtual);
        aplicarSprite(direcaoAtual);
        return true;
    }

    private boolean chegouNoDestino() {
        return getX() == colunaDestino * Bloco.TAMANHO
                && getY() == linhaDestino * Bloco.TAMANHO + Hud.espacoHud;
    }

    private void andarAteDestino() {
        double faltaX = colunaDestino * Bloco.TAMANHO - getX();
        double faltaY = linhaDestino * Bloco.TAMANHO + Hud.espacoHud - getY();
        setX(getX() + passo(faltaX));
        setY(getY() + passo(faltaY));
    }

    // anda no máximo a velocidade, sem passar do ponto onde deve parar
    private double passo(double falta) {
        return Math.signum(falta) * Math.min(Math.abs(falta), velocidade);
    }

    private int oposta(int direcao) {
        return switch (direcao) {
            case CIMA     -> BAIXO;
            case BAIXO    -> CIMA;
            case ESQUERDA -> DIREITA;
            default       -> ESQUERDA;
        };
    }

    @Override
    protected int escolherDirecao(Jogador alvo) {
        int direcao = alvo == null ? NAO_COLIDE : primeiroPassoAte(alvo.getLinha(), alvo.getColuna());
        if (direcao == NAO_COLIDE) {
            direcao = direcaoAleatoriaLivre();
        }
        aplicarSprite(direcao);
        return direcao;
    }

    // A*: devolve a primeira direção do menor caminho até o alvo, com blocos e
    // bombas como parede. Se o alvo está isolado, vai até a célula alcançável
    // mais perto dele; se já está nela, devolve NAO_COLIDE.
    private int primeiroPassoAte(int linhaAlvo, int colunaAlvo) {
        ToIntFunction<No> distancia = n -> Math.abs(n.linha() - linhaAlvo) + Math.abs(n.coluna() - colunaAlvo);
        PriorityQueue<No> fila = new PriorityQueue<>(
                Comparator.comparingInt((No n) -> n.custo() + distancia.applyAsInt(n)));
        boolean[][] visitada = new boolean[Mapa.LINHAS][Mapa.COLUNAS];

        No inicio = new No(linhaDestino, colunaDestino, 0, NAO_COLIDE, null);
        No maisPerto = inicio;
        fila.add(inicio);

        while (!fila.isEmpty()) {
            No no = fila.poll();
            if (visitada[no.linha()][no.coluna()]) {
                continue;
            }
            visitada[no.linha()][no.coluna()] = true;

            if (distancia.applyAsInt(no) < distancia.applyAsInt(maisPerto)) {
                maisPerto = no;
            }
            if (distancia.applyAsInt(no) == 0) {
                break;
            }
            for (int dir : direcoesLivres(no.linha(), no.coluna())) {
                fila.add(new No(no.linha() + deltaY(dir), no.coluna() + deltaX(dir), no.custo() + 1, dir, no));
            }
        }

        // volta pelo caminho até o primeiro passo depois do início
        No passo = maisPerto;
        while (passo.pai() != null && passo.pai() != inicio) {
            passo = passo.pai();
        }
        return passo.direcao();
    }

    private int direcaoAleatoriaLivre() {
        List<Integer> livres = direcoesLivres(linhaDestino, colunaDestino);
        return livres.isEmpty() ? NAO_COLIDE : livres.get(random.nextInt(livres.size()));
    }

    private List<Integer> direcoesLivres(int linha, int coluna) {
        List<Integer> livres = new ArrayList<>();
        for (int dir : DIRECOES) {
            if (celulaLivre(linha + deltaY(dir), coluna + deltaX(dir))) {
                livres.add(dir);
            }
        }
        return livres;
    }

    private boolean celulaLivre(int linha, int coluna) {
        return linha >= 0 && linha < Mapa.LINHAS && coluna >= 0 && coluna < Mapa.COLUNAS
                && mapa.getBloco(linha, coluna) == null
                && !temBomba(linha, coluna);
    }

    private boolean temBomba(int linha, int coluna) {
        return bombas.stream().anyMatch(b -> b.ocupa(linha, coluna));
    }


    @Override
    public void desenhar(Graphics2D g) {
        BufferedImage[] frames = animacoes.get(animacaoAtual);

        if (frames == null || frames.length == 0) {
            g.setColor(Color.MAGENTA);
            g.fillRect((int) getX(), (int) getY(), getLargura(), getAltura());
            return;
        }

        BufferedImage img = frames[frameAtual % frames.length];

        double escala = (double) getAltura() / alturaMax.get(animacaoAtual);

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