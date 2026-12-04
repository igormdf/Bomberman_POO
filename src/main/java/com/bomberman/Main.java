package com.bomberman;

import com.bomberman.base.Janela;

public class Main {
    public static void main(String[] args) {
        Janela janela = new Janela(new Bomberman(), "Meu Jogo", 800, 600);
        janela.exibir();
        System.out.println("Jogo iniciado!");
    }
}


//teste little dom 