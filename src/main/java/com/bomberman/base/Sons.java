package com.bomberman.base;

import java.io.BufferedInputStream;
import java.io.InputStream;
import java.util.EnumMap;
import java.util.Map;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;


public class Sons {
    private Clip clip;

    private static final Map<SelecionarSom, Clip> clipsCarregados = new EnumMap<>(SelecionarSom.class);

    public enum SelecionarSom {
        SEMMUSICA,
        MUSICAMENU,
        MUSICAFASE1,
        MUSICAFASE2,
        MUSICABOSS,
        MUSICAVITORIA,
        MUSICAGAMEOVER,
        SOMBOMBA,
        SOMPOWERUP
    }
    float volume = 0.2f;
    float dB = (float) (20.0 * Math.log10(Math.max(volume, 0.0001f)));

    private SelecionarSom somSelecionado;

    public Sons() {
        somSelecionado = SelecionarSom.SEMMUSICA;
    }


    public static void preCarregar() {
        Sons carregador = new Sons();
        for (SelecionarSom som : SelecionarSom.values()) {
            if (som != SelecionarSom.SEMMUSICA) {
                clipsCarregados.computeIfAbsent(som, carregador::abrirClip);
            }
        }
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
        if (somSelecionado == SelecionarSom.SEMMUSICA) {
            clip = null;
            return;
        }
        clip = clipsCarregados.computeIfAbsent(somSelecionado, this::abrirClip);
    }

    private String caminhoDo(SelecionarSom som) {
        return switch (som) {
            case MUSICAMENU     -> "/Audios/musica_game.wav";
            case MUSICAFASE1    -> "/Audios/musica_fase1.wav";
            case MUSICAFASE2    -> "/Audios/musicaFase2.wav";
            case MUSICABOSS     -> "/Audios/musicaBoss.wav";
            case MUSICAGAMEOVER -> "/Audios/musicaGameOver.wav";
            case SOMBOMBA       -> "/Audios/som_explosao.wav";
            case SOMPOWERUP     -> "/Audios/power_up.wav";
            case MUSICAVITORIA  -> "/Audios/musicaVitoria.wav";
            case SEMMUSICA      -> null;
        };
    }

    private Clip abrirClip(SelecionarSom som) {
        try {
            InputStream localAudio = getClass().getResourceAsStream(caminhoDo(som));
            AudioInputStream audio = AudioSystem.getAudioInputStream(new BufferedInputStream(localAudio));
            Clip novo = AudioSystem.getClip();
            novo.open(audio);

            FloatControl gain = (FloatControl) novo.getControl(FloatControl.Type.MASTER_GAIN);
            gain.setValue(Math.max(gain.getMinimum(), Math.min(gain.getMaximum(), dB)));
            return novo;
        } catch (Exception e) {
            e.printStackTrace();
            return null; 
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
