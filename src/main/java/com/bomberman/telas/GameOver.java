package com.bomberman.telas;

import com.bomberman.mapa.Mapa;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.font.FontRenderContext;
import java.awt.geom.AffineTransform;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

public class GameOver {

    private final BufferedImage imagem;
    private final Shape titulo, subtitulo1, subtitulo2, instrucao;

    public GameOver() {
        int largura = Mapa.LARGURA;
        int altura = Mapa.ALTURA + Hud.espacoHud;

        imagem = carregarImagem("/imagens/GameOver.JPEG");
        Font fonteTitulo = carregarFonte("/fontes/ChakraPetch-Bold.ttf");
        Font fonteTexto = carregarFonte("/fontes/Rajdhani-Bold.ttf");

        FontRenderContext frc = new FontRenderContext(null, true, true);
        double cx = largura / 2.0;

        // cada texto ocupa uma fração da largura da tela e fica numa altura fixa
        Font fTitulo = ajustarLargura(fonteTitulo, "GAME OVER", largura * 0.74, frc);
        Font fSubtitulo = ajustarLargura(fonteTexto, "LABORATÓRIO COMPROMETIDO", largura * 0.585, frc);
        Font fInstrucao = ajustarLargura(fonteTexto, "PRESSIONE [ENTER] PARA JOGAR NOVAMENTE", largura * 0.55, frc);

        titulo = criarForma("GAME OVER", fTitulo, cx, altura * 0.188, frc);
        subtitulo1 = criarForma("LABORATÓRIO COMPROMETIDO", fSubtitulo, cx, altura * 0.253, frc);
        subtitulo2 = criarForma("FIM DE JOGO", fSubtitulo, cx, altura * 0.289, frc);
        instrucao = criarForma("PRESSIONE [ENTER] PARA JOGAR NOVAMENTE", fInstrucao, cx, altura * 0.961, frc);
    }

    public void desenhar(Graphics2D g) {
        int largura = Mapa.LARGURA;
        int altura = Mapa.ALTURA + Hud.espacoHud;

        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (imagem != null) {
            g.drawImage(imagem, 0, 0, largura, altura, null);
        } else {
            g.setColor(Color.BLACK);
            g.fillRect(0, 0, largura, altura);
        }

        desenharTitulo(g);
        desenharTexto(g, subtitulo1, new Color(255, 165, 95), new Color(240, 95, 55));
        desenharTexto(g, subtitulo2, new Color(255, 165, 95), new Color(240, 95, 55));
        desenharTexto(g, instrucao, new Color(255, 150, 110), new Color(255, 150, 110));
    }

    private void desenharTitulo(Graphics2D g) {
        Rectangle2D b = titulo.getBounds2D();

        // brilho vermelho em volta
        g.setColor(new Color(255, 45, 25, 16));
        for (int i = 12; i >= 1; i--) {
            g.setStroke(new BasicStroke(i * 2.5f + 7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(titulo);
        }

        // contorno escuro
        g.setStroke(new BasicStroke(10f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(new Color(55, 0, 8));
        g.draw(titulo);

        // degradê
        g.setPaint(new GradientPaint(0, (float) b.getY(), new Color(255, 135, 95),
                0, (float) (b.getY() + b.getHeight()), new Color(195, 15, 28)));
        g.fill(titulo);

        // luz na borda
        g.setStroke(new BasicStroke(2f));
        g.setColor(new Color(255, 200, 170, 190));
        g.draw(titulo);
    }

    private void desenharTexto(Graphics2D g, Shape forma, Color topo, Color base) {
        Rectangle2D b = forma.getBounds2D();

        g.setStroke(new BasicStroke(5.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(new Color(45, 5, 5));
        g.draw(forma);

        g.setPaint(new GradientPaint(0, (float) b.getY(), topo, 0, (float) (b.getY() + b.getHeight()), base));
        g.fill(forma);
    }

    private BufferedImage carregarImagem(String caminho) {
        try (InputStream is = getClass().getResourceAsStream(caminho)) {
            return ImageIO.read(is);
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("Imagem não encontrada em " + caminho);
            return null;
        }
    }

    private Font carregarFonte(String caminho) {
        try (InputStream is = getClass().getResourceAsStream(caminho)) {
            return Font.createFont(Font.TRUETYPE_FONT, is);
        } catch (FontFormatException | IOException e) {
            throw new IllegalStateException("Fonte não encontrada em " + caminho, e);
        }
    }

    // Define o tamanho da fonte para o texto ocupar exatamente a largura certa
    private Font ajustarLargura(Font base, String texto, double larguraAlvo, FontRenderContext frc) {
        double larguraRef = base.deriveFont(100f).createGlyphVector(frc, texto).getVisualBounds().getWidth();
        return base.deriveFont((float) (100f * larguraAlvo / larguraRef));
    }

    // Transforma o texto em forma vetorial, centralizada em cx, com a base em baselineY
    private Shape criarForma(String texto, Font fonte, double cx, double baselineY, FontRenderContext frc) {
        Shape contorno = fonte.createGlyphVector(frc, texto).getOutline();
        Rectangle2D b = contorno.getBounds2D();
        return AffineTransform.getTranslateInstance(cx - (b.getX() + b.getWidth() / 2), baselineY)
                .createTransformedShape(contorno);
    }
}