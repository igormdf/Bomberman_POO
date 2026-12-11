package com.bomberman.entidades;


public interface PowerUpTemporizado {

    void atualizar();

    boolean acabou();

    void reiniciarTempo();
    
    void desativarPowerUp(Jogador jogador);
}
