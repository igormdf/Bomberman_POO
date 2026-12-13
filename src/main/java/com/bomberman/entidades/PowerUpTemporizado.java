package com.bomberman.entidades;


import java.awt.image.BufferedImage;

public interface PowerUpTemporizado {

    void atualizar();

    boolean acabou();

    void reiniciarTempo();
    
    void desativarPowerUp(Jogador jogador);

    BufferedImage exibirNoHud();
}
