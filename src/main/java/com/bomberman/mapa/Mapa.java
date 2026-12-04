package com.bomberman.mapa;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.*;
import java.awt.*;
public class Mapa {
         private BufferedImage background;
         public Mapa() {
             mapaDesenho();
         }
         public void mapaDesenho() {
             try {
                 background = ImageIO.read(getClass().getResource("/imagens/background.png"));

             } catch (IOException e) {
                 e.printStackTrace();
             }
         }

         public BufferedImage getBackground() {
             return background;
         }
}
