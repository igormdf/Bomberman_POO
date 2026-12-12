package com.bomberman.base;

import javax.sound.sampled.*;

public class Sons {
    private Clip clip;

    public enum SelecionarSom {
        SEMMUSICA,
        MUSICAMENU,
        MUSICAFASE1,
        SOMBOMBA,
        SOMPOWERUP
    }

    private SelecionarSom somSelecionado;

    public Sons() {
        somSelecionado = SelecionarSom.SEMMUSICA;
    }

    public void tocarTrilha() {
        if (clip == null) return;
        clip.stop();
        clip.setFramePosition(0);
        clip.loop(Clip.LOOP_CONTINUOUSLY);
    }

    public void reproduzir() {
        if (clip == null) return;
        clip.stop();
        clip.setFramePosition(0);
        clip.start();
    }

    public void carregarSons() {
        switch (somSelecionado) {
            case MUSICAMENU -> {
                try {
                    AudioInputStream audio = AudioSystem.getAudioInputStream(getClass().getResourceAsStream("/Audios/musica_game.wav"));
                    clip = AudioSystem.getClip();
                    clip.open(audio);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            case MUSICAFASE1 -> {
                try {
                    AudioInputStream audio = AudioSystem.getAudioInputStream(getClass().getResourceAsStream("/Audios/musica_fase1.wav"));
                    clip = AudioSystem.getClip();
                    clip.open(audio);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            case SEMMUSICA -> clip = null;

            case SOMBOMBA -> {
                try {
                    AudioInputStream audio = AudioSystem.getAudioInputStream(getClass().getResourceAsStream("/Audios/som_explosao.wav"));
                    clip = AudioSystem.getClip();
                    clip.open(audio);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            case SOMPOWERUP -> {
                try {
                    AudioInputStream audio = AudioSystem.getAudioInputStream(getClass().getResourceAsStream("/Audios/power_up.wav"));
                    clip = AudioSystem.getClip();
                    clip.open(audio);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public void setSom(SelecionarSom som) {
        if (clip != null) {
            clip.stop();
        }
        this.somSelecionado = som;
        carregarSons();
    }

    public SelecionarSom tocandoOque() {
        return somSelecionado;
    }
    public void pausar() {
        if (clip != null) {
            clip.stop();
        }
    }
    public void retomar() {
        if (clip != null) {
            clip.loop(Clip.LOOP_CONTINUOUSLY);
        }
    }
}