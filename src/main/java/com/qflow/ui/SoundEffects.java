package com.qflow.ui;

import java.util.concurrent.atomic.AtomicLong;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.SourceDataLine;

/**
 * Retro 8-bit chiptune (NES pulse + triangle) sound synthesizer for QFlow.
 */
public final class SoundEffects {

    private static final float SAMPLE_RATE = 44100f;
    private static final boolean MUTED = "1".equals(System.getenv("QFLOW_MUTE"))
            || "true".equalsIgnoreCase(System.getenv("QFLOW_MUTE"));

    private static final AtomicLong SOUND_SEQ = new AtomicLong(0);
    private static volatile SourceDataLine activeLine;

    private SoundEffects() {
    }

    /**
     * Plays an upbeat 8-bit Mario-style opening fanfare asynchronously on the splash screen.
     */
    public static void playStartupChime() {
        if (MUTED) {
            return;
        }
        playAsync(() -> {
            double[] freqs = {659.25, 659.25, 659.25, 523.25, 659.25, 783.99, 392.00};
            double[] starts = {0.00, 0.14, 0.34, 0.52, 0.65, 0.85, 1.15};
            double[] durs = {0.11, 0.12, 0.12, 0.11, 0.14, 0.22, 0.26};
            double[] bassFreqs = {164.81, 130.81, 196.00, 98.00};
            double[] bassStarts = {0.00, 0.52, 0.85, 1.15};
            double[] bassDurs = {0.30, 0.26, 0.24, 0.28};

            playChiptune(freqs, starts, durs, bassFreqs, bassStarts, bassDurs, 0.22);
        });
    }

    /**
     * Plays a crisp 8-bit Coin-pickup sound (B5 -> E6) when pressing ENTER to launch.
     */
    public static void playLaunchChime() {
        if (MUTED) {
            return;
        }
        playAsync(() -> {
            double[] freqs = {987.77, 1318.51};
            double[] starts = {0.00, 0.075};
            double[] durs = {0.075, 0.34};
            playChiptune(freqs, starts, durs, null, null, null, 0.24);
        });
    }

    /**
     * Plays a subtle 8-bit RPG/Mario dialog tick when a text or choice prompt appears.
     */
    public static void playPromptTick() {
        if (MUTED) {
            return;
        }
        playAsync(() -> {
            double[] freqs = {880.00};
            double[] starts = {0.00};
            double[] durs = {0.025};
            playChiptune(freqs, starts, durs, null, null, null, 0.10);
        });
    }

    /**
     * Plays a punchy 8-bit Mario fireball/select blip whenever text or a choice is entered.
     */
    public static void playInputConfirm() {
        if (MUTED) {
            return;
        }
        playAsync(() -> {
            double[] freqs = {783.99, 1046.50};
            double[] starts = {0.00, 0.035};
            double[] durs = {0.035, 0.075};
            playChiptune(freqs, starts, durs, null, null, null, 0.18);
        });
    }

    /**
     * Plays a bright 8-bit 1-UP style arpeggio on successful login or major success.
     */
    public static void playSuccessChime() {
        if (MUTED) {
            return;
        }
        playAsync(() -> {
            double[] freqs = {659.25, 783.99, 1318.51, 1046.50, 1174.66, 1567.98};
            double[] starts = {0.00, 0.07, 0.14, 0.21, 0.28, 0.35};
            double[] durs = {0.07, 0.07, 0.07, 0.07, 0.07, 0.22};
            playChiptune(freqs, starts, durs, null, null, null, 0.22);
        });
    }

    /**
     * Plays a short 8-bit coin/chime for standard operation success.
     */
    public static void playCoinBlip() {
        if (MUTED) {
            return;
        }
        playAsync(() -> {
            double[] freqs = {987.77, 1318.51};
            double[] starts = {0.00, 0.06};
            double[] durs = {0.06, 0.18};
            playChiptune(freqs, starts, durs, null, null, null, 0.20);
        });
    }

    /**
     * Plays an 8-bit double alert tone on warnings.
     */
    public static void playWarningBlip() {
        if (MUTED) {
            return;
        }
        playAsync(() -> {
            double[] freqs = {587.33, 587.33};
            double[] starts = {0.00, 0.09};
            double[] durs = {0.06, 0.09};
            playChiptune(freqs, starts, durs, null, null, null, 0.18);
        });
    }

    /**
     * Plays a classic low 8-bit Mario bonk/wrong buzz on invalid input or error.
     */
    public static void playErrorBuzz() {
        if (MUTED) {
            return;
        }
        playAsync(() -> {
            double[] freqs = {196.00, 146.83};
            double[] starts = {0.00, 0.09};
            double[] durs = {0.09, 0.18};
            playChiptune(freqs, starts, durs, null, null, null, 0.24);
        });
    }

    /**
     * Plays a retro descending 8-bit warp/exit chime when closing the app.
     */
    public static void playGoodbyeChime() {
        if (MUTED) {
            return;
        }
        stopActiveLine();
        SOUND_SEQ.incrementAndGet();
        double[] freqs = {783.99, 659.25, 523.25, 392.00};
        double[] starts = {0.00, 0.09, 0.18, 0.27};
        double[] durs = {0.09, 0.09, 0.09, 0.32};
        playChiptune(freqs, starts, durs, null, null, null, 0.22);
    }

    private static void playAsync(Runnable task) {
        long myId = SOUND_SEQ.incrementAndGet();
        stopActiveLine();
        Thread thread = new Thread(() -> {
            if (SOUND_SEQ.get() == myId) {
                task.run();
            }
        }, "qflow-chiptune");
        thread.setDaemon(true);
        thread.start();
    }

    private static void stopActiveLine() {
        SourceDataLine line = activeLine;
        if (line != null) {
            try {
                line.stop();
                line.flush();
                line.close();
            } catch (Throwable ignored) {
            }
            activeLine = null;
        }
    }

    private static void playChiptune(
            double[] leadFreqs, double[] leadStarts, double[] leadDurs,
            double[] bassFreqs, double[] bassStarts, double[] bassDurs,
            double masterVolume) {
        long myId = SOUND_SEQ.get();
        try {
            double totalSec = 0;
            for (int i = 0; i < leadFreqs.length; i++) {
                totalSec = Math.max(totalSec, leadStarts[i] + leadDurs[i]);
            }
            if (bassFreqs != null) {
                for (int i = 0; i < bassFreqs.length; i++) {
                    totalSec = Math.max(totalSec, bassStarts[i] + bassDurs[i]);
                }
            }

            int totalSamples = (int) Math.ceil(totalSec * SAMPLE_RATE);
            double[] mix = new double[totalSamples];

            for (int n = 0; n < leadFreqs.length; n++) {
                int startSample = (int) (leadStarts[n] * SAMPLE_RATE);
                int noteSamples = (int) (leadDurs[n] * SAMPLE_RATE);
                int edgeSamples = Math.max(1, (int) (0.003 * SAMPLE_RATE));
                double freq = leadFreqs[n];

                for (int i = 0; i < noteSamples && (startSample + i) < totalSamples; i++) {
                    double t = i / SAMPLE_RATE;
                    double env = 1.0;
                    if (i < edgeSamples) {
                        env = (double) i / edgeSamples;
                    } else if (i > noteSamples - edgeSamples) {
                        env = (double) (noteSamples - i) / edgeSamples;
                    }
                    env *= Math.exp(-2.2 * (double) i / noteSamples);

                    double pulse = pulseWave(freq, t, 0.25);
                    mix[startSample + i] += pulse * env * 0.55;
                }
            }

            if (bassFreqs != null) {
                for (int n = 0; n < bassFreqs.length; n++) {
                    int startSample = (int) (bassStarts[n] * SAMPLE_RATE);
                    int noteSamples = (int) (bassDurs[n] * SAMPLE_RATE);
                    int edgeSamples = Math.max(1, (int) (0.004 * SAMPLE_RATE));
                    double freq = bassFreqs[n];

                    for (int i = 0; i < noteSamples && (startSample + i) < totalSamples; i++) {
                        double t = i / SAMPLE_RATE;
                        double env = 1.0;
                        if (i < edgeSamples) {
                            env = (double) i / edgeSamples;
                        } else if (i > noteSamples - edgeSamples) {
                            env = (double) (noteSamples - i) / edgeSamples;
                        }
                        env *= Math.exp(-1.8 * (double) i / noteSamples);

                        double tri = triangleWave(freq, t);
                        mix[startSample + i] += tri * env * 0.50;
                    }
                }
            }

            byte[] pcm = new byte[totalSamples * 2];
            for (int i = 0; i < totalSamples; i++) {
                double sample = Math.max(-1.0, Math.min(1.0, mix[i] * masterVolume));
                short val = (short) Math.round(sample * Short.MAX_VALUE);
                pcm[i * 2] = (byte) (val & 0xFF);
                pcm[i * 2 + 1] = (byte) ((val >> 8) & 0xFF);
            }

            AudioFormat format = new AudioFormat(SAMPLE_RATE, 16, 1, true, false);
            DataLine.Info info = new DataLine.Info(SourceDataLine.class, format);
            if (!AudioSystem.isLineSupported(info) || SOUND_SEQ.get() != myId) {
                return;
            }

            try (SourceDataLine line = (SourceDataLine) AudioSystem.getLine(info)) {
                activeLine = line;
                line.open(format);
                line.start();
                int chunk = 4096;
                for (int offset = 0; offset < pcm.length; offset += chunk) {
                    if (SOUND_SEQ.get() != myId) {
                        return;
                    }
                    int len = Math.min(chunk, pcm.length - offset);
                    line.write(pcm, offset, len);
                }
                if (SOUND_SEQ.get() == myId) {
                    line.drain();
                }
            } finally {
                activeLine = null;
            }
        } catch (Throwable ignored) {
            // Silently ignore if audio device is unavailable
        }
    }

    private static double pulseWave(double freq, double t, double duty) {
        double phase = (t * freq) % 1.0;
        return (phase < duty) ? 1.0 : -1.0;
    }

    private static double triangleWave(double freq, double t) {
        double phase = (t * freq) % 1.0;
        return 4.0 * Math.abs(phase - 0.5) - 1.0;
    }
}
