package com.bomberman;

import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;

import com.bomberman.base.Estado;
import com.bomberman.base.Jogo;
import com.bomberman.base.ObjetoJogo;
import com.bomberman.base.Sons;
import com.bomberman.entidades.Bomba;
import com.bomberman.entidades.Explosao;
import com.bomberman.entidades.ExplosaoCruzChefao;
import com.bomberman.entidades.Inimigo;
import com.bomberman.entidades.InimigoAleatorio;
import com.bomberman.entidades.InimigoChefao;
import com.bomberman.entidades.InimigoPerseguidor;
import com.bomberman.entidades.Item;
import com.bomberman.entidades.Jogador;
import com.bomberman.entidades.MaisAlcance;
import com.bomberman.entidades.MaisBombas;
import com.bomberman.entidades.MaisVelocidade;
import com.bomberman.entidades.MaisVida;
import com.bomberman.entidades.Portal;
import com.bomberman.entidades.PowerUpTemporizado;
import com.bomberman.mapa.Bloco;
import com.bomberman.mapa.BlocoDestrutivel;
import com.bomberman.mapa.CarregadorDeFase;
import com.bomberman.mapa.Fase;
import com.bomberman.mapa.Mapa;
import com.bomberman.telas.GameOver;
import com.bomberman.telas.Hud;
import com.bomberman.telas.MenuInicial;
import com.bomberman.telas.Pausa;

public class Bomberman extends Jogo {

    private Map<Integer, Boolean> teclasPressionadas;
    private Integer mousePosicao;
    List<Bomba> bomba = new ArrayList<>();
    List<Explosao> explosoes = new ArrayList<>();
    // inimigos em jogo; não tem nada aqui por enquanto (quem for cuidar dos inimigos usa essa lista)
    // mas o fogo já sabe derrotá-los
    List<Inimigo> inimigos = new ArrayList<>();
    List<Item> itens = new ArrayList<>();
    int ticks;
    boolean escAnterior;
    boolean upAnterior;
    boolean downAnterior;
    boolean enterAnterior;
    private Mapa mapa;
    private Hud hud;
    private List<Jogador> jogadores = new ArrayList<>();
    private Estado estado;
    private MenuInicial menu;
    private InimigoPerseguidor inimigoPerseguidor;
    private GameOver gameOver;
    private Pausa pausa;
    private List<Item> portais = new ArrayList<>();


    private Sons musica;
    private Sons somExplosao;
    private Sons somPowerUp;

    private int musicaAtual;

    // quanto o jogador pode estar desalinhado de um corredor e ainda
    // ser "empurrado" para dentro dele ao encostar na quina de uma pedra
    private static final int TOLERANCIA_QUINA = Bloco.TAMANHO / 2 - 4;

    // pontos que o jogador ganha ao derrotar um inimigo (qualquer tipo)
    private static final int PONTOS_POR_INIMIGO = 100;

    // ADICIONADO: power-ups com tempo (ficam ativos por um tempo e depois acabam)
    List<ItemTemporizado> powerUpsAtivos = new ArrayList<>();

    // fase atual e quantidade de fases (arquivos fase1.json, fase2.json...)
    // ADICIONADO: public static (o portal e outras classes leem/alteram a fase)
    public static int faseAtual = 1;
    private static final int TOTAL_FASES = 3;
    // TESTE: evita trocar de fase várias vezes enquanto a tecla N está segura
    private boolean teclaNJaTratada;

    // lê o JSON da fase e monta mapa, jogador e inimigo; limpa bombas e fogo antigos
    private void carregarFase(int numero) {
        Fase fase = new CarregadorDeFase().carregar(numero);


        hud.resetTempo();   // ADICIONADO
        mapa = new Mapa(fase);
        if (jogadores.isEmpty()) {
            jogadores.add(new Jogador(
                    fase.jogador().coluna() * Bloco.TAMANHO,
                    fase.jogador().linha() * Bloco.TAMANHO,
                    2, 2, 40, 40));
        } else {
            jogadores.get(0).setX(fase.jogador().coluna() * Bloco.TAMANHO);
            jogadores.get(0).setY(fase.jogador().linha() * Bloco.TAMANHO + Hud.espacoHud);
        }
        for (Fase.InimigoFase i : fase.inimigos()) {
            if ("perseguidor".equals(i.tipo())) {
                inimigoPerseguidor = new InimigoPerseguidor(
                        i.coluna() * Bloco.TAMANHO, i.linha() * Bloco.TAMANHO, 5, 5, 40, 40);
            }
        }

        bomba.clear();
        explosoes.clear();
        inimigos.clear();
        itens.clear();
        portais.clear();

        for (ItemTemporizado p : powerUpsAtivos) {
            p.desativarPowerUp(jogadores.get(0));
        }
        powerUpsAtivos.clear();   // ADICIONADO

        for (Fase.InimigoFase i : fase.inimigos()) {
            double x = i.coluna() * Bloco.TAMANHO;
            double y = i.linha() * Bloco.TAMANHO;
            int larguraChefao = Bloco.TAMANHO * 3;
            int alturaChefao = Bloco.TAMANHO * 3;
            double centroX = (Mapa.COLUNAS / 2.0) * Bloco.TAMANHO;
            double centroY = (Mapa.LINHAS / 2.0) * Bloco.TAMANHO;
            double xChefao = centroX - larguraChefao / 2.0;
            double yChefao = centroY - alturaChefao / 2.0;

            Inimigo novo = switch (i.tipo()) {
                case "perseguidor" -> new InimigoPerseguidor(x, y, 5, 5, 40, 40);
                case "aleatorio" -> new InimigoAleatorio(x, y, 5, 5, 40, 40);
                case "chefao" ->
                        new InimigoChefao(xChefao, yChefao, 0, 0, larguraChefao, alturaChefao); // ajuste o tamanho
                default -> {
                    System.err.println("Tipo de inimigo desconhecido: '" + i.tipo() + "' (fase " + numero + ")");
                    yield null;
                }
            };

            if (novo != null) {
                inimigos.add(novo);
            }
        }

        gerarPowerUps();
    }


    @Override
    public void inicializar(int altura, int largura) {
        super.inicializar(altura, largura);

        carregarRecursos();   // ADICIONADO: cria hud, menu, sons etc. ANTES de carregarFase (que usa o hud)
        carregarFase(faseAtual);

        estado = Estado.MENU;

        teclasPressionadas = new HashMap<>();

        teclasPressionadas.put(KeyEvent.VK_W, false);
        teclasPressionadas.put(KeyEvent.VK_S, false);
        teclasPressionadas.put(KeyEvent.VK_A, false);
        teclasPressionadas.put(KeyEvent.VK_D, false);
        teclasPressionadas.put(KeyEvent.VK_SPACE, false);
        teclasPressionadas.put(KeyEvent.VK_ENTER, false);
        teclasPressionadas.put(KeyEvent.VK_ESCAPE, false);
        teclasPressionadas.put(KeyEvent.VK_N, false);   // TESTE: troca de fase(Atalho)
        teclasPressionadas.put(KeyEvent.VK_UP, false);
        teclasPressionadas.put(KeyEvent.VK_DOWN, false);
    }

    @Override
    public void atualizar() {
        boolean esc = teclasPressionadas.get(KeyEvent.VK_ESCAPE);
        boolean escJaPressionado = esc && !escAnterior;
        escAnterior = esc;

        boolean up = teclasPressionadas.get(KeyEvent.VK_UP);
        boolean upJaPressionado = up && !upAnterior;
        upAnterior = up;

        boolean down = teclasPressionadas.get(KeyEvent.VK_DOWN);
        boolean downJaPressionado = down && !downAnterior;
        downAnterior = down;

        boolean enter = teclasPressionadas.get(KeyEvent.VK_ENTER);
        boolean enterJaPressionado = enter && !enterAnterior;
        enterAnterior = enter;

        switch (estado) {
            case EMJOGO -> {
                ticks++;
                switch (faseAtual) {
                    case 1 -> {
                        if (musica.tocandoOque() != Sons.SelecionarSom.MUSICAFASE1) {
                            musica.setSom(Sons.SelecionarSom.MUSICAFASE1);
                            musica.tocarTrilha();
                        } else musica.retomar();
                        if (jogadores.get(0).getPontos() >= 100 && portais.isEmpty()) {
                            gerarPortal();
                        }
                    }
                    case 2 -> {
                        if (musica.tocandoOque() != Sons.SelecionarSom.MUSICAFASE2) {
                            musica.setSom(Sons.SelecionarSom.MUSICAFASE2);
                            musica.tocarTrilha();
                        } else musica.retomar();
                        if (jogadores.get(0).getPontos() >= 250) {
                            gerarPortal();
                        } portais.clear();
                    }
                    case 3 -> {
                        if (musica.tocandoOque() != Sons.SelecionarSom.MUSICABOSS) {
                            musica.setSom(Sons.SelecionarSom.MUSICABOSS);
                            musica.tocarTrilha();
                        } else musica.retomar();
                    }
                }

                boolean n = teclasPressionadas.get(KeyEvent.VK_N);
                if (n && !teclaNJaTratada) {
                    faseAtual = faseAtual % TOTAL_FASES + 1;

                    carregarFase(faseAtual);
                }
                teclaNJaTratada = n;

                movimentarJogador();
                jogadores.get(0).atualizar();

                atualizarInimigos();   // ADICIONADO (no lugar do loop simples de inimigo.atualizar())

                if (teclasPressionadas.get(KeyEvent.VK_SPACE)) {
                    tentarColocarBomba();
                }
                atualizarPowerUps();   // ADICIONADO
                atualizarExplosoes();
                atualizarBombas();
                verificarDanoDasExplosoes();
                // ADICIONADO: depois do fogo, para um inimigo que morreu neste frame não machucar
                verificarContatoComInimigos();
                coletarItem();

                if (escJaPressionado) {
                    estado = Estado.PAUSA;
                }
                if (hud.tempoEsgotado()) {
                    jogadores.get(0).setVida(0);
                }
                if (jogadores.get(0).getVida() <= 0) {
                    estado = Estado.GAMEOVER;
                    jogadores.remove(jogadores.get(0));
                }
            }

            case MENU -> {
                if (musica.tocandoOque() != Sons.SelecionarSom.MUSICAMENU) {
                    musica.setSom(Sons.SelecionarSom.MUSICAMENU);
                    musica.tocarTrilha();
                }

            }
            case PAUSA -> {
                musica.pausar();
                if (escJaPressionado) {
                    estado = Estado.EMJOGO;
                }
            }
            case GAMEOVER -> {
                if (musica.tocandoOque() != Sons.SelecionarSom.MUSICAGAMEOVER) {
                    musica.setSom(Sons.SelecionarSom.MUSICAGAMEOVER);
                    musica.tocarTrilha();
                }
                if (teclasPressionadas.get(KeyEvent.VK_ENTER)) {
                    hud.resetTempo();
                    estado = Estado.MENU;
                }
            }
        }
    }


    @Override
    public void desenhar(Graphics2D g) {

        switch (estado) {
            case EMJOGO -> {
                mapa.desenhar(g);
                desenharItens(g);
                jogadores.get(0).desenhar(g);

                for (Explosao explosao : explosoes) {
                    explosao.desenhar(g);
                }
                for (Bomba bomba : bomba) {
                    bomba.desenhar(g);
                }

                for (Inimigo inimigo : inimigos) {
                    inimigo.desenhar(g);
                }
                jogadores.get(0).desenhar(g);



                hud.deseharEstatisticas(g, ticks, jogadores.get(0));
                hud.exibirPowerups(powerUpsAtivos, g);
            }
            case MENU -> menu.desenharInicial(g);

            case GAMEOVER -> {
                gameOver.desenhar(g);

            }

            case PAUSA -> {
                mapa.desenhar(g);
                desenharItens(g);

                for (Explosao explosao : explosoes) {
                    explosao.desenhar(g);
                }
                for (Bomba bomba : bomba) {
                    bomba.desenhar(g);
                }
                jogadores.get(0).desenhar(g);
                // ADICIONADO: inimigos continuam visíveis (parados) na pausa
                for (Inimigo inimigo : inimigos) {
                    inimigo.desenhar(g);
                }
                hud.deseharEstatisticas(g, ticks, jogadores.get(0));

                pausa.desenharPausa(g);
            }
        }
    }

    public void desenharItens(Graphics2D g) {
        for (Item i : itens) {
            Bloco b = mapa.getBloco(i.getLinha(),i.getColuna());
            if (!(b instanceof BlocoDestrutivel)) {
                i.desenhar(g);
            }
        }
        for (Item p : portais) {
            Bloco b = mapa.getBloco(p.getLinha(),p.getColuna());
            if (!(b instanceof BlocoDestrutivel)) {
                p.desenhar(g);
            }
        }
    }

    // ADICIONADO: agora trata o Portal (passa de fase) e os power-ups temporizados
    public void coletarItem() {
        boolean fasePassada = false;
        Iterator<Item> it = itens.iterator();
        while (it.hasNext()) {
            Item item = it.next();
            Bloco b = mapa.getBloco(item.getLinha(), item.getColuna());
            boolean coberto = b instanceof BlocoDestrutivel;

            if (!coberto && jogadores.get(0).coleta(jogadores.get(0).getX(), jogadores.get(0).getY(), item) && !(item instanceof Portal)) {
                item.ativarPowerUp(jogadores.get(0));
                somPowerUp.setSom(Sons.SelecionarSom.SOMPOWERUP);
                somPowerUp.reproduzir();
                if (item instanceof ItemTemporizado p) {
                    for (PowerUpTemporizado ativo : powerUpsAtivos) {
                        if (ativo.getClass() == item.getClass()) {
                            ativo.reiniciarTempo();
                        }
                    }
                    powerUpsAtivos.add(p);
                }
                it.remove();
            }

            Iterator<Item> itPort = portais.iterator();

            while (itPort.hasNext()) {
                Item portal = itPort.next();
                Bloco b2Portal = mapa.getBloco(portal.getLinha(), portal.getColuna());
                boolean coberto2Portal = b2Portal instanceof BlocoDestrutivel;

                if(!coberto2Portal && jogadores.get(0).coleta(jogadores.get(0).getX(), jogadores.get(0).getY(), portal)) {
                    faseAtual = item.passarFase(faseAtual);
                    fasePassada = true;
                    it.remove();
                }
            }
        }
        if (fasePassada) {
            carregarFase(faseAtual);
        }
    }

    private void tentarColocarBomba() {
        if (jogadores.get(0).getBombasAtivadas() >= jogadores.get(0).getMaxbombas()) {
            return;
        }
        if (existeBombaEm(jogadores.get(0).getLinha(), jogadores.get(0).getColuna())) {
            return;
        }
        bomba.add(jogadores.get(0).colocarBomba());
    }

    // ADICIONADO: conta o tempo dos power-ups temporizados e desativa os que acabaram
    private void atualizarPowerUps() {
        Iterator<ItemTemporizado> it = powerUpsAtivos.iterator();
        while (it.hasNext()) {
            PowerUpTemporizado p = it.next();
            p.atualizar();
            if (p.acabou()) {
                p.desativarPowerUp(jogadores.get(0));
                it.remove();
            }
        }
    }

    // também conta o centro de uma explosão ainda visível: enquanto o fogo
    // da bomba está na tela, não dá para colocar outra bomba no mesmo lugar
    private boolean existeBombaEm(int linha, int coluna) {
        for (Bomba b : bomba) {
            if (b.getLinha() == linha && b.getColuna() == coluna) {
                return true;
            }
        }
        for (Explosao e : explosoes) {
            if (e.getLinha() == linha && e.getColuna() == coluna) {
                return true;
            }
        }
        return false;
    }

    // conta o tempo de cada explosão e remove as que já sumiram; só então
    // o jogador recebe a bomba de volta para usar de novo
    private void atualizarExplosoes() {
        Iterator<Explosao> it = explosoes.iterator();
        while (it.hasNext()) {
            Explosao e = it.next();
            e.atualizar();
            if (e.terminou()) {
                it.remove();
                jogadores.get(0).bombaTerminou();
            }
        }
    }

    // queima o pavio das bombas; a que explode sai da lista e vira uma Explosao
    // (que destrói blocos e detona as bombas atingidas, em cadeia)
    private void atualizarBombas() {
        Iterator<Bomba> it = bomba.iterator();
        while (it.hasNext()) {
            Bomba b = it.next();

            b.atualizar();

            if (b.explodiu()) {
                somExplosao.setSom(Sons.SelecionarSom.SOMBOMBA);
                somExplosao.reproduzir();
                adicionarExplosao(new Explosao(b, mapa, bomba));

                it.remove();
            }
        }
    }

    // ADICIONADO: move os inimigos (atualizar(mapa, jogador)) e faz o chefão atacar em cruz
    private void atualizarInimigos() {
        for (Inimigo inimigo : inimigos) {
            if (inimigo instanceof InimigoChefao chefao) {
                chefao.atualizar();
                if (chefao.isAtaqueCruzPendente()) {
                    adicionarExplosao(new ExplosaoCruzChefao(chefao, mapa, bomba));
                    somExplosao.setSom(Sons.SelecionarSom.SOMBOMBA);
                    somExplosao.reproduzir();
                    chefao.consumirAtaqueCruz();
                }
            } else {

                double xAntes = inimigo.getX();
                double yAntes = inimigo.getY();

                inimigo.atualizar(mapa, jogadores.get(0));

                // ADICIONADO: a bomba também é obstáculo para o inimigo. Se ele entrou numa
                // bomba, volta para onde estava e passa a andar no sentido contrário
                if (bombaBloqueia(xAntes, yAntes, inimigo)) {
                    inimigo.setX(xAntes);
                    inimigo.setY(yAntes);
                    inimigo.setDirecaoAtual(direcaoOposta(inimigo.getDirecaoAtual()));
                }
            }
        }
    }

    // alguma bomba (ainda não explodida) impede o inimigo de ir de
    // (xAntes, yAntes) até onde ele está agora Reaproveita Bomba.bloqueia(), o mesmo
    // teste do jogador: se a bomba nasceu em cima do inimigo, ele consegue sair dela,
    // mas não consegue voltar; bomba que já explodiu não bloqueia.
    private boolean bombaBloqueia(double xAntes, double yAntes, Inimigo inimigo) {
        for (Bomba b : bomba) {
            if (b.bloqueia(xAntes, yAntes, inimigo.getX(), inimigo.getY(),
                    inimigo.getLargura(), inimigo.getAltura())) {
                return true;
            }
        }
        return false;
    }

    // direção contrária (CIMA <-> BAIXO, ESQUERDA <-> DIREITA),
    // usando as constantes públicas de Inimigo
    private static int direcaoOposta(int direcao) {
        return switch (direcao) {
            case Inimigo.CIMA -> Inimigo.BAIXO;
            case Inimigo.BAIXO -> Inimigo.CIMA;
            case Inimigo.ESQUERDA -> Inimigo.DIREITA;
            case Inimigo.DIREITA -> Inimigo.ESQUERDA;
            default -> Inimigo.NAO_COLIDE;
        };
    }

    // confere quem está no fogo das explosões visíveis:
    // - jogador: perde 1 vida (o Jogador ignora o dano enquanto estiver invencível)
    // - inimigo: sai do jogo e o jogador ganha PONTOS_POR_INIMIGO
    // ADICIONADO: o chefão usa receberDano() (invencibilidade e piscar) em vez de morrer num golpe só
    private void verificarDanoDasExplosoes() {
        if (explosoes.isEmpty()) {
            return;
        }
        if (estaNoFogo(jogadores.get(0))) {
            jogadores.get(0).levarDano();
        }
        Iterator<Inimigo> it = inimigos.iterator();
        while (it.hasNext()) {
            Inimigo inimigo = it.next();
            if (inimigo instanceof InimigoChefao chefao) {
                if (estaNoFogoDoJogador(chefao)) {
                    chefao.receberDano();
                    if (chefao.getVida() <= 0) {
                        it.remove();
                        jogadores.get(0).ganharPontos(chefao.getPontos());
                    }
                }
            } else if (estaNoFogo(inimigo)) {
                it.remove();    // saiu da lista = derrotado uma vez só
                jogadores.get(0).ganharPontos(inimigo.getPontos());
            }
        }
    }


    private void verificarContatoComInimigos() {
        Jogador jogador = jogadores.get(0);
        for (Inimigo inimigo : inimigos) {
            if (jogador.encosta(inimigo)) {
                jogador.levarDano();
                break;
            }
        }
    }

    // ADICIONADO: fogo que vem das bombas do jogador (a cruz do próprio chefão não o machuca)
    private boolean estaNoFogoDoJogador(ObjetoJogo alvo) {
        for (Explosao explosao : explosoes) {
            if (explosao instanceof ExplosaoCruzChefao) {
                continue;
            }
            if (explosao.atinge(alvo)) {
                return true;
            }
        }
        return false;
    }

    private boolean estaNoFogo(ObjetoJogo alvo) {
        for (Explosao explosao : explosoes) {
            if (explosao.atinge(alvo)) {
                return true;
            }
        }
        return false;
    }

    // mantém as explosões na ordem em que as bombas foram colocadas, para o
    // fogo sobreposto de duas bombas ser desenhado sempre do mesmo jeito
    private void adicionarExplosao(Explosao nova) {
        int i = explosoes.size();
        while (i > 0 && explosoes.get(i - 1).getOrdem() > nova.getOrdem()) {
            i--;
        }
        explosoes.add(i, nova);
    }

    @Override
    public void teclaPressionada(KeyEvent e) {
        teclasPressionadas.put(e.getKeyCode(), true);
    }

    @Override
    public void teclaLiberada(KeyEvent e) {
        teclasPressionadas.put(e.getKeyCode(), false);
    }

    private void movimentarJogador() {
        boolean esquerda = teclasPressionadas.get(KeyEvent.VK_A);
        boolean direita = teclasPressionadas.get(KeyEvent.VK_D);
        boolean cima = teclasPressionadas.get(KeyEvent.VK_W);
        boolean baixo = teclasPressionadas.get(KeyEvent.VK_S);

        // -1, 0 ou 1 em cada eixo (teclas opostas se anulam)
        int dirX = (direita ? 1 : 0) - (esquerda ? 1 : 0);
        int dirY = (baixo ? 1 : 0) - (cima ? 1 : 0);

        // anda em um eixo por vez, como no Bomberman: horizontal tem prioridade
        if (dirX != 0) {
            moverHorizontal(dirX);
            if (dirX < 0) jogadores.get(0).andarEsquerda();
            else jogadores.get(0).andarDireita();
        } else if (dirY != 0) {
            moverVertical(dirY);
            if (dirY < 0) jogadores.get(0).andarCima();
            else jogadores.get(0).andarBaixo();
        } else {
            jogadores.get(0).parar();
        }
    }

    private void moverHorizontal(int dir) {
        double x = jogadores.get(0).getX();
        double y = jogadores.get(0).getY();
        double novoX = x + dir * jogadores.get(0).getVelX();

        if (!bloqueadoJogador(novoX, y)) {
            jogadores.get(0).setX(novoX);
            return;
        }

        // bateu numa pedra: se estiver quase alinhado com um corredor,
        // desliza na vertical em direção a ele para conseguir entrar
        double yAlinhado = alinharComGrade(y, Hud.espacoHud);
        if (yAlinhado != y && Math.abs(yAlinhado - y) <= TOLERANCIA_QUINA
                && !bloqueadoJogador(novoX, yAlinhado)) {
            double passo = Math.signum(yAlinhado - y) * Math.min(Math.abs(yAlinhado - y), jogadores.get(0).getVelY());
            if (!bloqueadoJogador(x, y + passo)) {
                jogadores.get(0).setY(y + passo);
            }
        }
    }

    private void moverVertical(int dir) {
        double x = jogadores.get(0).getX();
        double y = jogadores.get(0).getY();
        double novoY = y + dir * jogadores.get(0).getVelY();

        if (!bloqueadoJogador(x, novoY)) {
            jogadores.get(0).setY(novoY);
            return;
        }
        // bateu numa pedra: se estiver quase alinhado com um corredor,
        // desliza na horizontal em direção a ele para conseguir entrar
        double xAlinhado = alinharComGrade(x, 0);
        if (xAlinhado != x && Math.abs(xAlinhado - x) <= TOLERANCIA_QUINA
                && !bloqueadoJogador(xAlinhado, novoY)) {
            double passo = Math.signum(xAlinhado - x) * Math.min(Math.abs(xAlinhado - x), jogadores.get(0).getVelX());
            if (!bloqueadoJogador(x + passo, y)) {
                jogadores.get(0).setX(x + passo);
            }
        }
    }

    private static double alinharComGrade(double posicao, double espaco) {
        return espaco + Math.round((posicao - espaco) / Bloco.TAMANHO) * (double) Bloco.TAMANHO;
    }

    // o jogador pode ir para (x, y)? Não pode se lá tiver um bloco do mapa ou uma
    // bomba ainda não explodida. A bomba que está embaixo dele (acabou de colocar)
    // deixa ele sair; só depois que ele sai completamente ela vira obstáculo.
    private boolean bloqueadoJogador(double x, double y) {
        if (jogadores.get(0).colidir(x, y, mapa)) {
            return true;
        }
        for (Bomba b : bomba) {
            if (b.bloqueia(jogadores.get(0).getX(), jogadores.get(0).getY(), x, y,
                    jogadores.get(0).getLargura(), jogadores.get(0).getAltura())) {
                return true;
            }
        }
        return false;
    }

    private void gerarPowerUps() {
        final double PROB_POWERUP = 0.15;
        final int SOBRA = Bloco.TAMANHO -  Item.TAMANHO;
        Random random = new Random();
        Random randomTipo = new Random();
        Bloco b;
        for (int l = 0; l < Mapa.LINHAS; l++) {
            for (int c = 0; c < Mapa.COLUNAS; c++) {
                b = mapa.getBloco(l, c);

                if (b instanceof BlocoDestrutivel
                        && b != null
                        && random.nextDouble() < PROB_POWERUP) {
                    switch (randomTipo.nextInt(4)) {
                        case 0 -> {
                            Item  item = new MaisAlcance(b.getX() + SOBRA / 2,
                                    (b.getY() + SOBRA / 2) - Hud.espacoHud,
                                    Item.TAMANHO, Item.TAMANHO);
                            item.setCelula(l,c);
                            itens.add(item);
                        }
                        case 1 -> {
                            Item  item = new MaisBombas(b.getX() + SOBRA / 2,
                                    (b.getY() + SOBRA / 2) - Hud.espacoHud,
                                    Item.TAMANHO, Item.TAMANHO);
                            item.setCelula(l,c);
                            itens.add(item);
                        }
                        case 2 -> {
                            Item  item = new MaisVelocidade(b.getX() + SOBRA / 2,
                                    (b.getY() + SOBRA / 2) - Hud.espacoHud,
                                    Item.TAMANHO, Item.TAMANHO);
                            item.setCelula(l,c);
                            itens.add(item);
                        }
                        case 3 -> {
                            Item  item = new MaisVida(b.getX() + SOBRA / 2,
                                    (b.getY() + SOBRA / 2) - Hud.espacoHud,
                                    Item.TAMANHO, Item.TAMANHO);
                            item.setCelula(l,c);
                            itens.add(item);
                        }
                    }
                }
            }
        }
    }

    // ADICIONADO: esconde o portal sob uma caixa destrutível que não tenha power-up
    public void gerarPortal() {
        List<int[]> possiveisLocais = new ArrayList<>();
        Random random = new Random();
        for (int l = 0; l < Mapa.LINHAS; l++) {
            for (int c = 0; c < Mapa.COLUNAS; c++) {
                if (mapa.getBloco(l, c) instanceof BlocoDestrutivel && !temPowerUp(l, c)) {
                    possiveisLocais.add(new int[]{l, c});
                }
            }
        }
        if (possiveisLocais.isEmpty()) return;

        int[] aleatorioSelecionado = possiveisLocais.get(random.nextInt(possiveisLocais.size()));
        Bloco b = mapa.getBloco(aleatorioSelecionado[0], aleatorioSelecionado[1]);

        Item portal = new Portal(b.getX(), b.getY() - Hud.espacoHud, 40, 40);
        portal.setCelula(aleatorioSelecionado[0], aleatorioSelecionado[1]);
        portais.add(portal);
        System.out.println("Portal gerado na linha: " + aleatorioSelecionado[0] + " coluna: " + aleatorioSelecionado[1]);
    }

    // ADICIONADO
    public boolean temPowerUp(int linha, int coluna) {
        for (Item i : itens) {
            if (i.getLinha() == linha && i.getColuna() == coluna) {
                return true;
            }
        }
        return false;
    }

    // ADICIONADO: cria hud, telas e sons (antes ficava dentro de inicializar, depois de carregarFase)
    public void carregarRecursos() {
        hud = new Hud();
        pausa = new Pausa();
        menu = new MenuInicial();
        gameOver = new GameOver();
        musica = new Sons();
        somExplosao = new Sons();
        somPowerUp = new Sons();
    }

    @Override
    public void mouseMovido(MouseEvent e) {
        super.mouseMovido(e);
        if (estado == Estado.MENU) {
            int mousePos = e.getY();
            if (mousePos < getAltura() / 2) {
                menu.setOpcaoSelecionada(1);
            } else menu.setOpcaoSelecionada(2);
        }
    }
    @Override
    public void mousePressionado(MouseEvent e) {
        super.mousePressionado(e);
        if (estado == Estado.MENU) {
            if (menu.getOpcaoSelecionada() == 1) {
                estado = Estado.EMJOGO;
                faseAtual = 1;
                carregarFase(faseAtual);
            }
            if (menu.getOpcaoSelecionada() == 2) {
                System.exit(0);
            }
        }
    }
}