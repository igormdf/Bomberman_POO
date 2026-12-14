package com.bomberman.base;

import javax.sound.sampled.*;
import java.io.BufferedInputStream;
import java.io.InputStream;

public class Sons {
    private Clip clip;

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
                if (clip != null) {
                    clip.close();
                }
                try {
                    InputStream localAudio = getClass().getResourceAsStream("/Audios/musica_game.wav");
                    AudioInputStream audio = AudioSystem.getAudioInputStream(new BufferedInputStream(localAudio));                    clip = AudioSystem.getClip();
                    clip.open(audio);

                    FloatControl gain = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
                    gain.setValue(Math.max(gain.getMinimum(), Math.min(gain.getMaximum(), dB)));

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            case MUSICAFASE1 -> {
                if (clip != null) {
                    clip.close();
                }
                try {
                    InputStream localAudio = getClass().getResourceAsStream("/Audios/musica_fase1.wav");
                    AudioInputStream audio = AudioSystem.getAudioInputStream(new BufferedInputStream(localAudio));
                    clip = AudioSystem.getClip();
                    clip.open(audio);

                    FloatControl gain = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);

                    gain.setValue(Math.max(gain.getMinimum(), Math.min(gain.getMaximum(), dB)));

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            case MUSICAFASE2 -> {
                if (clip != null) {
                    clip.close();
                }
                try {
                    InputStream localAudio = getClass().getResourceAsStream("/Audios/musicaFase2.wav");
                    AudioInputStream audio = AudioSystem.getAudioInputStream(new BufferedInputStream(localAudio));
                    clip = AudioSystem.getClip();
                    clip.open(audio);

                    FloatControl gain = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);

                    gain.setValue(Math.max(gain.getMinimum(), Math.min(gain.getMaximum(), dB)));

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            case MUSICABOSS -> {
                if (clip != null) {
                    clip.close();
            }
                try {
                    InputStream localAudio = getClass().getResourceAsStream("/Audios/musicaBoss.wav");
                    AudioInputStream audio = AudioSystem.getAudioInputStream(new BufferedInputStream(localAudio));
                    clip = AudioSystem.getClip();
                    clip.open(audio);

                    FloatControl gain = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);

                    gain.setValue(Math.max(gain.getMinimum(), Math.min(gain.getMaximum(), dB)));

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            case MUSICAVITORIA -> {
                if (clip != null) {
                    clip.close();
                }
                try {
                    InputStream localAudio = getClass().getResourceAsStream("/Audios/musicaVitoria.wav");
                    AudioInputStream audio = AudioSystem.getAudioInputStream(new BufferedInputStream(localAudio));
                    clip = AudioSystem.getClip();
                    clip.open(audio);

                    FloatControl gain = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);

                    gain.setValue(Math.max(gain.getMinimum(), Math.min(gain.getMaximum(), dB)));

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            case MUSICAGAMEOVER -> {
                if (clip != null) {
                    clip.close();
                }
                try {
                    InputStream localAudio = getClass().getResourceAsStream("/Audios/musicaGameOver.wav");
                    AudioInputStream audio = AudioSystem.getAudioInputStream(new BufferedInputStream(localAudio));
                    clip = AudioSystem.getClip();
                    clip.open(audio);

                    FloatControl gain = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);

                    gain.setValue(Math.max(gain.getMinimum(), Math.min(gain.getMaximum(), dB)));

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            case SEMMUSICA -> clip = null;

            case SOMBOMBA -> {
                if (clip != null) {
                    clip.close();
                }
                try {
                    InputStream localAudio = getClass().getResourceAsStream("/Audios/som_explosao.wav");
                    AudioInputStream audio = AudioSystem.getAudioInputStream(new BufferedInputStream(localAudio));
                    clip = AudioSystem.getClip();
                    clip.open(audio);

                    FloatControl gain = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);

                    gain.setValue(Math.max(gain.getMinimum(), Math.min(gain.getMaximum(), dB)));

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            case SOMPOWERUP -> {
                if (clip != null) {
                    clip.close();
                }
                try {
                    InputStream localAudio = getClass().getResourceAsStream("/Audios/power_up.wav");
                    AudioInputStream audio = AudioSystem.getAudioInputStream(new BufferedInputStream(localAudio));
                    clip = AudioSystem.getClip();
                    clip.open(audio);

                    FloatControl gain = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);

                    gain.setValue(Math.max(gain.getMinimum(), Math.min(gain.getMaximum(), dB)));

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