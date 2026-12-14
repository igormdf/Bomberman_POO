package com.bomberman.telas;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.imageio.ImageIO;

import com.bomberman.persistencia.Pontuacao;


public class RankPontos {

    private static final int PRIMEIRA_LINHA_Y = 157;   // centro vertical da caixa "1 -"
    private static final int PASSO_LINHA = 36;         // distância entre os centros das caixas
    private static final int NOME_X = 182;             // logo depois do "-" da arte
    private static final int NOME_LIMITE_X = 318;      // o nome é cortado antes de chegar nos pontos
    private static final int PONTOS_DIREITA_X = 382;   // pontos alinhados pela direita
    private static final int DATA_DIREITA_X = 492;     // data alinhada pela direita, antes da borda da caixa

    private static final Color AMARELO = new Color(0xFFE500);
    private static final Color CIANO = new Color(0x7FEFFF);
    private static final Font FONTE = new Font("Arial Black", Font.BOLD | Font.ITALIC, 15);
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final Rectangle voltar = new Rectangle(208, 528, 198, 50);
    private boolean mouseNoVoltar = false;

    private final BufferedImage fundo;

    public RankPontos() {
        fundo = carregar("/imagens/ranking.png");
    }

    private BufferedImage carregar(String caminho) {
        try {
            return ImageIO.read(getClass().getResource(caminho));
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("Imagem não encontrada: " + caminho);
            return null;
        }
    }


    public void desenhar(Graphics2D g, List<Pontuacao> top10) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.drawImage(fundo, 0, 0, 600, 664, null);

        g.setFont(FONTE);
        FontMetrics medidas = g.getFontMetrics();

        for (int i = 0; i < top10.size() && i < 10; i++) {
            Pontuacao p = top10.get(i);
            int y = PRIMEIRA_LINHA_Y + i * PASSO_LINHA + medidas.getAscent() / 2 - 2;
            Color cor = i < 3 ? AMARELO : CIANO;

            String nome = cortarNome(p.nome(), medidas, NOME_LIMITE_X - NOME_X);
            desenharTexto(g, nome, NOME_X, y, cor);

            String pontos = String.valueOf(p.pontos());
            desenharTexto(g, pontos, PONTOS_DIREITA_X - medidas.stringWidth(pontos), y, cor);

            String data = p.data() == null ? "" : p.data().format(FORMATO_DATA);
            desenharTexto(g, data, DATA_DIREITA_X - medidas.stringWidth(data), y, cor);
        }

        if (mouseNoVoltar) {
            desenharDestaque(g, voltar);
        }
    }

    private String cortarNome(String nome, FontMetrics medidas, int larguraMaxima) {
        if (medidas.stringWidth(nome) <= larguraMaxima) {
            return nome;
        }
        String cortado = nome;
        while (!cortado.isEmpty() && medidas.stringWidth(cortado + "...") > larguraMaxima) {
            cortado = cortado.substring(0, cortado.length() - 1);
        }
        return cortado + "...";
    }

    private void desenharTexto(Graphics2D g, String texto, int x, int y, Color cor) {
        g.setColor(Color.BLACK);
        g.drawString(texto, x + 1, y + 1);
        g.setColor(cor);
        g.drawString(texto, x, y);
    }

    private void desenharDestaque(Graphics2D g, Rectangle area) {
        g.setColor(new Color(255, 229, 0, 45));
        g.fillRoundRect(area.x, area.y, area.width, area.height, 8, 8);
        g.setColor(AMARELO);
        g.drawRoundRect(area.x, area.y, area.width, area.height, 8, 8);
    }

    public void passarMouse(int mouseX, int mouseY) {
        mouseNoVoltar = voltar.contains(mouseX, mouseY);
    }

    public boolean clicouEmVoltar(int mouseX, int mouseY) {
        return voltar.contains(mouseX, mouseY);
    }

    public void limparDestaque() {
        mouseNoVoltar = false;
    }
}
