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

public class InimigoPerseguidor extends Inimigo {
    private final Map<String, BufferedImage[]> animacoes = new HashMap<>();
    private final Map<String, Integer> alturaMax = new HashMap<>();
    private String estadoAnimacao = "idle";
    private int frameAtual = 0;
    private int contadorFrames = 0;

    private List<Integer> direcoesDisponiveis;
    private List<int[]> caminhoAtual = new ArrayList<>();
    private int ticksRecalculo = 0;

    private static final int INTERVALO_RECALCULO = 10;
    private static final int VELOCIDADE_ANIMACAO = 8;

    private record NoAStar(int linha, int coluna, int g, int h, NoAStar pai) implements Comparable<NoAStar> {
        int f() {
            return g + h;
        }

        @Override
        public int compareTo(NoAStar outro) {
            int cmp = Integer.compare(this.f(), outro.f());
            return cmp != 0 ? cmp : Integer.compare(this.h, outro.h);
        }
    }

    public InimigoPerseguidor(double x, double y, double velX, double velY, int largura, int altura) {
        super(x, y, velX, velY, largura, altura, 1, 1.5, 150);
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

    public void andarEsquerda() { mudarAnimacao("esquerda"); }
    public void andarDireita()  { mudarAnimacao("direita"); }
    public void andarCima()     { mudarAnimacao("cima"); }
    public void andarBaixo()    { mudarAnimacao("baixo"); }
    public void parar()         { mudarAnimacao("idle"); }

    private void mudarAnimacao(String nova) {
        if (!nova.equals(estadoAnimacao)) {
            estadoAnimacao = nova;
            frameAtual = 0;
            contadorFrames = 0;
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

    private int[] celulaAlvoAtual = null;

    @Override
    public void atualizar(Mapa mapa, Jogador alvo) {
        if (mapa == null || alvo == null) {
            parar();
            return;
        }

        if (getY() < Hud.espacoHud) {
            setY(getY() + Hud.espacoHud);
        }

        int linhaAtual = getLinhaCentro();
        int colAtual = getColunaCentro();
        int linhaJogador = getLinhaAlvo(alvo);
        int colJogador = getColunaAlvo(alvo);

        ticksRecalculo++;
        boolean precisaNovoPasso = (celulaAlvoAtual == null)
                || !ehCelulaCaminhavel(mapa, celulaAlvoAtual[0], celulaAlvoAtual[1]);

        if (precisaNovoPasso && ticksRecalculo >= 3) {
            ticksRecalculo = 0;
            caminhoAtual = calcularCaminhoAStar(mapa, linhaAtual, colAtual, linhaJogador, colJogador);
            if (!caminhoAtual.isEmpty()) {
                celulaAlvoAtual = caminhoAtual.remove(0);
            } else {
                celulaAlvoAtual = escolherCelulaVizinhaLivre(mapa, linhaAtual, colAtual, linhaJogador, colJogador);
            }
        }

        if (celulaAlvoAtual == null) {
            parar();
            atualizarFrameAnimacao();
            return;
        }

        boolean chegou = moverParaCentroCelula(celulaAlvoAtual[0], celulaAlvoAtual[1]);
        if (chegou) {
            celulaAlvoAtual = null;
            ticksRecalculo = INTERVALO_RECALCULO; // permite escolher o próximo passo já no próximo frame
        }

        atualizarFrameAnimacao();
    }

    private int[] escolherCelulaVizinhaLivre(Mapa mapa, int linAtual, int colAtual, int linAlvo, int colAlvo) {
        int[][] dirs = { {-1, 0, CIMA}, {1, 0, BAIXO}, {0, -1, ESQUERDA}, {0, 1, DIREITA} };
        int[] melhor = null;
        int menorDist = Integer.MAX_VALUE;

        for (int[] d : dirs) {
            if (direcoesDisponiveis != null && !direcoesDisponiveis.contains(d[2])) {
                continue;
            }
            int nl = linAtual + d[0];
            int nc = colAtual + d[1];
            if (ehCelulaCaminhavel(mapa, nl, nc)) {
                int dist = distanciaManhattan(nl, nc, linAlvo, colAlvo);
                if (dist < menorDist) {
                    menorDist = dist;
                    melhor = new int[]{nl, nc};
                }
            }
        }
        return melhor;
    }

    private boolean moverParaCentroCelula(int linhaDestino, int colDestino) {
        double alvoX = colDestino * Bloco.TAMANHO + (Bloco.TAMANHO - getLargura()) / 2.0;
        double alvoY = Hud.espacoHud + linhaDestino * Bloco.TAMANHO + (Bloco.TAMANHO - getAltura()) / 2.0;

        double dx = alvoX - getX();
        double dy = alvoY - getY();

        double margem = Math.max(0.5, velocidade * 0.5);
        if (Math.abs(dx) <= margem && Math.abs(dy) <= margem) {
            setX(alvoX);
            setY(alvoY);
            return true;
        }

        // Move em um eixo por vez para não gerar zig-zag/oscilação na quina
        if (Math.abs(dx) > margem) {
            double passoX = Math.signum(dx) * Math.min(Math.abs(dx), velocidade);
            setX(getX() + passoX);
            this.direcaoAtual = passoX < 0 ? ESQUERDA : DIREITA;
        } else {
            double passoY = Math.signum(dy) * Math.min(Math.abs(dy), velocidade);
            setY(getY() + passoY);
            this.direcaoAtual = passoY < 0 ? CIMA : BAIXO;
        }

        aplicarSprite(this.direcaoAtual);
        return false;
    }

    private void moverParaDirecaoLivreFallback(Mapa mapa, int linAtual, int colAtual, int linAlvo, int colAlvo) {
        int[][] dirs = {
                {-1, 0, CIMA},
                {1, 0, BAIXO},
                {0, -1, ESQUERDA},
                {0, 1, DIREITA}
        };

        int melhorDir = NAO_COLIDE;
        int melhorProxLin = linAtual;
        int melhorProxCol = colAtual;
        int menorDistancia = Integer.MAX_VALUE;
        List<int[]> alternativasLivres = new ArrayList<>();

        for (int[] d : dirs) {
            int dirConst = d[2];
            if (direcoesDisponiveis != null && !direcoesDisponiveis.contains(dirConst)) {
                continue;
            }
            int nl = linAtual + d[0];
            int nc = colAtual + d[1];
            if (ehCelulaCaminhavel(mapa, nl, nc)) {
                alternativasLivres.add(new int[]{nl, nc, dirConst});
                int dist = distanciaManhattan(nl, nc, linAlvo, colAlvo);
                if (dist < menorDistancia) {
                    menorDistancia = dist;
                    melhorDir = dirConst;
                    melhorProxLin = nl;
                    melhorProxCol = nc;
                }
            }
        }

        if (melhorDir != NAO_COLIDE) {
            moverParaCentroCelula(melhorProxLin, melhorProxCol);
            return;
        }

        if (!alternativasLivres.isEmpty()) {
            int[] escolha = alternativasLivres.get(random.nextInt(alternativasLivres.size()));
            moverParaCentroCelula(escolha[0], escolha[1]);
        } else {
            parar();
        }
    }

    private List<int[]> calcularCaminhoAStar(Mapa mapa, int linIni, int colIni, int linFim, int colFim) {
        if (!dentroDosLimites(linIni, colIni) || !dentroDosLimites(linFim, colFim)) {
            return new ArrayList<>();
        }
        if (linIni == linFim && colIni == colFim) {
            return new ArrayList<>();
        }

        PriorityQueue<NoAStar> aberta = new PriorityQueue<>();
        boolean[][] fechada = new boolean[Mapa.LINHAS][Mapa.COLUNAS];
        int[][] melhorG = new int[Mapa.LINHAS][Mapa.COLUNAS];
        for (int[] row : melhorG) {
            Arrays.fill(row, Integer.MAX_VALUE);
        }

        int hInicial = distanciaManhattan(linIni, colIni, linFim, colFim);
        NoAStar noInicial = new NoAStar(linIni, colIni, 0, hInicial, null);
        melhorG[linIni][colIni] = 0;
        aberta.add(noInicial);

        NoAStar melhorAlternativa = null;

        int[][] dirs = {
                {-1, 0, CIMA},
                {1, 0, BAIXO},
                {0, -1, ESQUERDA},
                {0, 1, DIREITA}
        };

        while (!aberta.isEmpty()) {
            NoAStar atual = aberta.poll();

            if (fechada[atual.linha][atual.coluna]) {
                continue;
            }
            fechada[atual.linha][atual.coluna] = true;

            if (atual.pai != null) {
                if (melhorAlternativa == null
                        || atual.h < melhorAlternativa.h
                        || (atual.h == melhorAlternativa.h && atual.g < melhorAlternativa.g)) {
                    melhorAlternativa = atual;
                }
            }

            if (atual.linha == linFim && atual.coluna == colFim) {
                return reconstruirCaminho(atual);
            }

            for (int[] d : dirs) {
                int dirConst = d[2];
                if (direcoesDisponiveis != null && !direcoesDisponiveis.contains(dirConst)) {
                    continue;
                }

                int nl = atual.linha + d[0];
                int nc = atual.coluna + d[1];

                if (!ehCelulaCaminhavel(mapa, nl, nc) || fechada[nl][nc]) {
                    continue;
                }

                int novoG = atual.g + 1;
                if (novoG < melhorG[nl][nc]) {
                    melhorG[nl][nc] = novoG;
                    int h = distanciaManhattan(nl, nc, linFim, colFim);
                    aberta.add(new NoAStar(nl, nc, novoG, h, atual));
                }
            }
        }

        // Se o caminho direto até o alvo estiver bloqueado por blocos, segue até o ponto livre alcançável mais próximo
        if (melhorAlternativa != null) {
            return reconstruirCaminho(melhorAlternativa);
        }
        return new ArrayList<>();
    }

    private List<int[]> reconstruirCaminho(NoAStar destino) {
        LinkedList<int[]> caminho = new LinkedList<>();
        for (NoAStar n = destino; n != null; n = n.pai) {
            caminho.addFirst(new int[]{n.linha, n.coluna});
        }
        if (!caminho.isEmpty()) {
            caminho.removeFirst();
        }
        return new ArrayList<>(caminho);
    }

    private boolean ehCelulaCaminhavel(Mapa mapa, int linha, int coluna) {
        if (!dentroDosLimites(linha, coluna)) {
            return false;
        }
        return mapa.getBloco(linha, coluna) == null;
    }

    private boolean dentroDosLimites(int linha, int coluna) {
        return linha >= 0 && linha < Mapa.LINHAS && coluna >= 0 && coluna < Mapa.COLUNAS;
    }

    private int distanciaManhattan(int l1, int c1, int l2, int c2) {
        return Math.abs(l1 - l2) + Math.abs(c1 - c2);
    }

    private int limitar(int valor, int min, int max) {
        return Math.max(min, Math.min(max, valor));
    }

    private int getColunaCentro() {
        return limitar((int) ((getX() + getLargura() / 2.0) / Bloco.TAMANHO), 0, Mapa.COLUNAS - 1);
    }

    private int getLinhaCentro() {
        double yRelativo = (getY() - Hud.espacoHud) + getAltura() / 2.0;
        return limitar((int) (yRelativo / Bloco.TAMANHO), 0, Mapa.LINHAS - 1);
    }

    private int getColunaAlvo(Jogador alvo) {
        return limitar((int) ((alvo.getX() + alvo.getLargura() / 2.0) / Bloco.TAMANHO), 0, Mapa.COLUNAS - 1);
    }

    private int getLinhaAlvo(Jogador alvo) {
        double yRelativo = (alvo.getY() - Hud.espacoHud) + alvo.getAltura() / 2.0;
        return limitar((int) (yRelativo / Bloco.TAMANHO), 0, Mapa.LINHAS - 1);
    }

    private void atualizarFrameAnimacao() {
        contadorFrames++;
        if (contadorFrames >= VELOCIDADE_ANIMACAO) {
            contadorFrames = 0;
            frameAtual++;
        }
    }

    @Override
    protected int escolherDirecao(Jogador alvo) {
        return this.direcaoAtual;
    }

    @Override
    public void desenhar(Graphics2D g) {
        BufferedImage[] frames = animacoes.get(estadoAnimacao);

        if (frames == null || frames.length == 0) {
            g.setColor(Color.MAGENTA);
            g.fillRect((int) getX(), (int) getY(), getLargura(), getAltura());
            return;
        }

        BufferedImage img = frames[frameAtual % frames.length];
        Integer maxH = alturaMax.get(estadoAnimacao);
        if (maxH == null || maxH <= 0) {
            maxH = img.getHeight();
        }

        double escala = (double) getAltura() / maxH;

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