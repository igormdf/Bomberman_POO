package com.bomberman.persistencia;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;


public class Ranking {

    public static final int MAX = 10;

    private final List<Pontuacao> pontuacoes = new ArrayList<>();

    public Ranking() {
    }

    public Ranking(List<Pontuacao> lista) {
        for (Pontuacao p : lista) {
            if (p != null) {
                pontuacoes.add(p);
            }
        }
        pontuacoes.sort(Comparator.comparingInt(Pontuacao::pontos).reversed());
        while (pontuacoes.size() > MAX) {
            pontuacoes.remove(pontuacoes.size() - 1);
        }
    }


    public boolean entraNoTop(int pontos) {
        if (pontos <= 0) {
            return false;
        }
        if (pontuacoes.size() < MAX) {
            return true;
        }
        return pontos > pontuacoes.get(pontuacoes.size() - 1).pontos();
    }


    public int posicaoDe(int pontos) {
        int i = 0;
        while (i < pontuacoes.size() && pontuacoes.get(i).pontos() >= pontos) {
            i++;
        }
        return i + 1;
    }


    public boolean adicionar(Pontuacao nova) {
        if (nova == null || !entraNoTop(nova.pontos())) {
            return false;
        }
        pontuacoes.add(posicaoDe(nova.pontos()) - 1, nova);
        if (pontuacoes.size() > MAX) {
            pontuacoes.remove(pontuacoes.size() - 1);
        }
        return true;
    }

    public List<Pontuacao> getTop10() {
        return List.copyOf(pontuacoes);
    }
}
