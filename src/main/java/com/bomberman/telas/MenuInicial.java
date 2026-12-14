package com.bomberman.telas;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.List;

import javax.imageio.ImageIO;

import com.bomberman.persistencia.Pontuacao;

public class MenuInicial {

    public static final int COMECAR = 1;
    public static final int SAIR = 2;
    public static final int INSTRUCOES = 3;
    public static final int RANKING = 4;

    private static final int[] OPCOES = {COMECAR, INSTRUCOES, RANKING, SAIR};
    private static final String[] NOMES = {"COMEÇAR", "INSTRUÇÕES", "RANKING", "SAIR"};

    private static final String[] TELAS = {
            "/imagens/instrucaoObjetivo.png",
            "/imagens/instrucaoControles.png",
            "/imagens/instrucaoPowerUp.png"
    };

    private static final Color AMARELO = new Color(0xFFE500);
    private static final Color CIANO = new Color(0x7FEFFF);
    private static final Font FONTE = new Font("Arial Black", Font.BOLD | Font.ITALIC, 15);

    private final Rectangle[] botoes = new Rectangle[OPCOES.length];
    private final Rectangle[][] abas = {
            {new Rectangle(77, 120, 141, 35), new Rectangle(230, 120, 140, 35), new Rectangle(385, 120, 140, 35)},
            {new Rectangle(83, 130, 139, 33), new Rectangle(232, 130, 140, 33), new Rectangle(380, 130, 138, 33)},
            {new Rectangle(72, 138, 146, 34), new Rectangle(228, 138, 144, 34), new Rectangle(378, 138, 152, 34)}
    };
    private final Rectangle[] voltar = {
            new Rectangle(230, 585, 140, 37),
            new Rectangle(235, 587, 130, 35),
            new Rectangle(233, 598, 134, 37)
    };
    private Rectangle destaque;

    private final BufferedImage fundo;
    private final BufferedImage[] telas = new BufferedImage[TELAS.length];

    private int opcaoSelecionada = COMECAR;
    private boolean emInstrucoes = false;
    private int abaAtual = 0;

    private final RankPontos telaRanking = new RankPontos();
    private boolean emRanking = false;
    private List<Pontuacao> top10 = List.of();  

    public MenuInicial() {
        for (int i = 0; i < botoes.length; i++) {
            botoes[i] = new Rectangle(224, 510 + i * 25, 152, 23);
        }
        fundo = carregar("/imagens/MenuInicial.png");
        for (int i = 0; i < TELAS.length; i++) {
            telas[i] = carregar(TELAS[i]);
        }
    }

    private BufferedImage carregar(String caminho) {
        try {
            return ImageIO.read(getClass().getResource(caminho));
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("Imagem não encontrada: " + caminho);
            return null;
        }
    }

    public void desenharInicial(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (emInstrucoes) {
            g.drawImage(telas[abaAtual], 0, 0, 600, 664, null);
            if (destaque != null) {
                desenharDestaque(g, destaque);
            }
            return;
        }

        if (emRanking) {
            telaRanking.desenhar(g, top10);
            return;
        }

        g.drawImage(fundo, 0, 0, 600, 664, null);
        for (int i = 0; i < botoes.length; i++) {
            desenharBotao(g, botoes[i], NOMES[i], opcaoSelecionada == OPCOES[i]);
        }
    }

    private void desenharBotao(Graphics2D g, Rectangle botao, String texto, boolean selecionado) {
        if (selecionado) {
            desenharDestaque(g, botao);
        }

        g.setFont(FONTE);
        FontMetrics medidas = g.getFontMetrics();
        int x = botao.x + (botao.width - medidas.stringWidth(texto)) / 2;
        int y = botao.y + (botao.height + medidas.getAscent()) / 2 - 2;

        g.setColor(Color.BLACK);
        g.drawString(texto, x + 1, y + 1);
        g.setColor(selecionado ? AMARELO : CIANO);
        g.drawString(texto, x, y);
    }

    private void desenharDestaque(Graphics2D g, Rectangle area) {
        g.setColor(new Color(255, 229, 0, 45));
        g.fillRoundRect(area.x, area.y, area.width, area.height, 8, 8);
        g.setColor(AMARELO);
        g.drawRoundRect(area.x, area.y, area.width, area.height, 8, 8);
    }

    public int opcaoEm(int mouseX, int mouseY) {
        for (int i = 0; i < botoes.length; i++) {
            if (botoes[i].contains(mouseX, mouseY)) {
                return OPCOES[i];
            }
        }
        return 0;
    }

    public int getOpcaoSelecionada() {
        return opcaoSelecionada;
    }

    public void setOpcaoSelecionada(int opcao) {
        opcaoSelecionada = opcao;
    }

    public boolean estaEmInstrucoes() {
        return emInstrucoes;
    }

    public void abrirInstrucoes() {
        emInstrucoes = true;
        abaAtual = 0;
        destaque = null;
    }

    public void fecharInstrucoes() {
        emInstrucoes = false;
    }

    public void proximaAba() {
        abaAtual = (abaAtual + 1) % TELAS.length;
        destaque = null;
    }

    public void abaAnterior() {
        abaAtual = (abaAtual + TELAS.length - 1) % TELAS.length;
        destaque = null;
    }

    public void passarMouseNasInstrucoes(int mouseX, int mouseY) {
        destaque = null;
        for (Rectangle aba : abas[abaAtual]) {
            if (aba.contains(mouseX, mouseY)) {
                destaque = aba;
            }
        }
        if (voltar[abaAtual].contains(mouseX, mouseY)) {
            destaque = voltar[abaAtual];
        }
    }

    public void clicarNasInstrucoes(int mouseX, int mouseY) {
        for (int i = 0; i < TELAS.length; i++) {
            if (abas[abaAtual][i].contains(mouseX, mouseY)) {
                abaAtual = i;
                destaque = null;
            }
        }
        if (voltar[abaAtual].contains(mouseX, mouseY)) {
            fecharInstrucoes();
        }
    }


    public boolean estaNoRanking() {
        return emRanking;
    }


    public void abrirRanking(List<Pontuacao> top10) {
        this.top10 = top10;
        emRanking = true;
        telaRanking.limparDestaque();
    }

    public void fecharRanking() {
        emRanking = false;
    }

    public void passarMouseNoRanking(int mouseX, int mouseY) {
        telaRanking.passarMouse(mouseX, mouseY);
    }

    public void clicarNoRanking(int mouseX, int mouseY) {
        if (telaRanking.clicouEmVoltar(mouseX, mouseY)) {
            fecharRanking();
        }
    }
}